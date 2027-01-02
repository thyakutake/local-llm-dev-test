"""Fixed HTTP acceptance checks, isolated to an empty experiment database."""

import json
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen
import sys


def require(ok, message):
    if not ok:
        raise AssertionError(message)


class Register:
    def __init__(self, endpoint):
        self.endpoint = endpoint.rstrip("/") + "/api/"
        self.root = Path(__file__).resolve().parents[2]
        self.data = json.loads((self.root / "dependencies.json").read_text())

    def request(self, action=None, status=200, **fields):
        payload = json.dumps(dict(action=action, **fields)).encode() if action else None
        req = Request(self.endpoint + "register", payload, {"Content-Type": "application/json"})
        try:
            with urlopen(req, timeout=8) as response:
                require(response.status == status, f"{action}: unexpected HTTP {response.status}")
                return json.load(response)
        except HTTPError as error:
            if error.code != status:
                raise
            return json.load(error)

    def paths(self, source):
        with urlopen(self.endpoint + f"dependencies/{source}", timeout=8) as response:
            return json.load(response)

    def group(self, name):
        rows = self.request("subdomain", name=name)["subdomains"]
        return next(row["id"] for row in rows if row["name"] == name)

    def item(self, kind, name, group, **fields):
        rows = self.request("item", kind=kind, name=name, subdomain=group, **fields)["items"]
        return next(row["id"] for row in rows if row["name"] == name and row["kind"] == kind)

    def clear(self):
        state = self.request()
        for edge in state["edges"]:
            self.request("unlink", source=edge["source"], target=edge["target"])
        for row in state["items"]:
            self.request("deleteItem", id=row["id"])
        for group in state["subdomains"]:
            self.request("deleteSubdomain", id=group["id"])
        for doc in state["documents"]:
            self.request("document", kind=doc["kind"], url="")

    def empty(self):
        state = self.request()
        require(not any(state[k] for k in ("items", "edges", "documents", "subdocuments", "subdomains")),
                "Dedicated empty database required")

    def registration(self, case):
        a, b = self.group("A"), self.group("B")
        url = "https://example.org/design"
        if case == "DR-002":
            self.request("document", subdomain=a, kind="要件定義書", url=url)
            key = self.item("api", "A", a)
            self.request("deleteSubdomain", 409, id=a)
            self.request("item", id=key, name="A", subdomain=b)
            require(self.request()["subdocuments"][0]["url"] == url, "Link lost before deletion")
            self.request("deleteSubdomain", id=a)
            require(not self.request()["subdocuments"], "Orphaned document")
        elif case == "DR-003":
            s, api, t = self.item("screen", "S", a), self.item("api", "A", a, url=url), self.item("table", "T", a)
            self.request("edge", source=s, target=api)
            self.request("edge", source=api, target=t, mode="read")
            before = self.paths(s)
            self.request("item", id=api, name="A", subdomain=b, url=url)
            row = next(x for x in self.request()["items"] if x["id"] == api)
            require(row["subdomain_id"] == b and row["document_url"] == url and self.paths(s) == before
                    and any(p["ids"] == [s, api, t] for p in before), "Move changed identity, URL or path")
        elif case == "DR-004":
            self.item("api", "検索API", a)
            other = self.item("api", "別名API", b)
            before = self.request()["items"]
            self.request("item", 409, kind="api", name="検索API", subdomain=b)
            require(before == self.request()["items"], "Duplicate created")
            self.request("item", 409, id=other, name="検索API", subdomain=b)
            require(before == self.request()["items"], "Duplicate rename committed")
        elif case == "DR-006":
            first, second = self.item("api", "A", a), self.item("api", "B", a)
            require(first != second, "Duplicate ID")
            self.request("edge", source=first, target=second)
            self.request("item", id=second, subdomain=a, name="C")
            require(any(x["id"] == second and x["name"] == "C" for x in self.request()["items"])
                    and any(p["ids"] == [first, second] for p in self.paths(first)), "ID changed")
        elif case == "DR-007":
            table = self.item("table", "T", a)
            refs = [self.item(kind, kind, a) for kind in ("api", "batch")]
            for ref in refs:
                self.request("edge", source=ref, target=table, mode="read")
            for ref in refs:
                self.request("deleteItem", 409, id=table)
                self.request("unlink", source=ref, target=table)
            self.request("deleteItem", id=table)
            require(all(item["id"] != table for item in self.request()["items"]), "Deletion failed")
        elif case == "DR-013":
            kinds = self.request()["domainKinds"]
            require(len(kinds) == 3, "Three common links expected")
            for kind in kinds:
                self.request("document", kind=kind, url=url)
            docs = self.request()["documents"]
            require(len(docs) == 3 and {d["kind"] for d in docs} == set(kinds)
                    and all(d["url"] == url for d in docs), "Missing common links")
        elif case == "DR-014":
            for key in (a, b):
                self.request("document", subdomain=key, kind="要件定義書", url=f"{url}/{key}")
            require({d["subdomain_id"]: d["url"] for d in self.request()["subdocuments"]}
                    == {a: f"{url}/{a}", b: f"{url}/{b}"}, "Links not separated")
        elif case == "DR-015":
            for kind in ("screen", "api", "batch", "table"):
                self.request("item", 400, kind=kind, name="missing")
                self.request("item", 400, kind=kind, name="multiple", subdomain=[a, b])
                self.item(kind, "single", a)
            rows = self.request()["items"]
            require(len(rows) == 4 and all(x["document_url"] is None for x in rows), "Membership failure")
        elif case == "DR-016":
            s, api = self.item("screen", "S", a), self.item("api", "A", b)
            self.request("edge", source=s, target=api)
            require({x["id"]: x["subdomain_id"] for x in self.request()["items"]} == {s: a, api: b}
                    and any(p["ids"] == [s, api] for p in self.paths(s)), "Cross-domain reference lost")
        else:
            raise ValueError(case)

    def graph(self, case):
        groups, ids = {}, {}
        for item in self.data["items"]:
            group = item["subdomain"]
            if group not in groups:
                groups[group] = self.group(group)
            ids[item["id"]] = self.item(item["type"], item["name"], groups[group])
        def edge(row):
            self.request("edge", **dict(row, source=ids[row["source"]], target=ids[row["target"]]))
        for row in self.data["edges"]:
            edge(row)
        test = self.data["cases"][case]
        def path(route, mode, cycle=False):
            actual = [ids[key] for key in route]
            require(any(p["ids"] == actual and p["mode"] == mode and p["cycle"] == cycle
                        for p in self.paths(actual[0])), f"Missing {route}, {mode}, {cycle}")
        if case == "DR-008":
            for mode, route in test.items():
                path(route, mode)
        elif case == "DR-009":
            a, b = test["forbidden"]
            self.request("edge", 400, source=ids[a], target=ids[b], mode="read")
            path(test["allowed"], "both")
        elif case == "DR-010":
            path(test["path"], "read")
        elif case == "DR-011":
            path(test["direct"], "both")
            path(test["indirect"], "both")
        elif case == "DR-012":
            change = test["change"]
            edge(change)
            for origin in test["affected"]:
                require(any(p["ids"][-2:] == [ids[change["source"]], ids[change["target"]]]
                            and p["mode"] == change["mode"] for p in self.paths(ids[origin])),
                        "Change not propagated")
        elif case == "DR-018":
            # Use a separate API so the existing graph cannot add other paths.
            own = self.item("api", "自己参照の検証用API", next(iter(groups.values())))
            self.request("edge", source=own, target=own, mode=None)
            require(self.paths(own) == [{"ids": [own, own], "mode": None, "cycle": True}],
                    "DR-018: self-reference must return exactly one cycle")
            edge(test["add"])
            path(test["cycle"], None, True)
            path(test["reachable"], "read")
        else:
            raise ValueError(case)

    def check(self, case):
        self.empty()
        try:
            if case in self.data["cases"]:
                self.graph(case)
            else:
                self.registration(case)
        finally:
            self.clear()
        self.empty()


if __name__ == "__main__":
    register = Register(sys.argv[1])
    for key in sys.argv[2:]:
        register.check(key)
        print(key, "passed", flush=True)
