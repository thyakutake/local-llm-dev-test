"""Run scoped checks against an empty local preview and clean up only created records."""
import json
from pathlib import Path
import sys
import verify_api as api


def check_registration():
    groups = {}
    for name in ("A", "B"):
        groups[name] = next(x["id"] for x in api.request("subdomain", name=name)["subdomains"]
                            if x["name"] == name)
    a, b = groups.values()
    for group in (a, b):
        api.request("document", subdomain=group, kind="要件定義書", url=f"https://example.org/{group}")
    assert len(api.request()["subdocuments"]) == 2
    for kind in api.request()["domainKinds"]:
        api.request("document", kind=kind, url="https://example.org/doc")
    assert len(api.request()["documents"]) == 3
    for kind in ("screen", "api", "batch", "table"):
        api.request("item", 400, name="Missing", kind=kind)
        api.request("item", 400, name="Multiple", kind=kind, subdomain=[a,b])
        api.request("item", name="First", kind=kind, subdomain=a)
        api.request("item", 409, name="First", kind=kind, subdomain=b)
        rows = api.request("item", name="Second", kind=kind, subdomain=b)["items"]
        first, second = [x for x in rows if x["kind"] == kind]
        assert first["id"] != second["id"] and first["document_url"] is None
        api.request("item", 409, id=second["id"], name="First", subdomain=b)
        updated = api.request("item", id=first["id"], name="Updated", subdomain=b,
                              url="https://example.org/updated")["items"]
        item = next(x for x in updated if x["id"] == first["id"])
        assert item["subdomain_id"] == b and item["document_url"] == "https://example.org/updated"
    api.request("deleteSubdomain", 409, id=b)
    api.request("deleteSubdomain", id=a)
    assert not any(x["subdomain_id"] == a for x in api.request()["subdocuments"])
    print("Registration, uniqueness, document links, membership and deletion checks passed")


def clean():
    state = api.request()
    for edge in state["edges"]:
        api.request("unlink", source=edge["source"], target=edge["target"])
    for item in state["items"]:
        api.request("deleteItem", id=item["id"])
    for group in state["subdomains"]:
        api.request("deleteSubdomain", id=group["id"])
    for doc in state["documents"]:
        api.request("document", kind=doc["kind"], url="")


if __name__ == "__main__":
    api.endpoint = "http://127.0.0.1:18778/api"
    keys = ("items", "subdomains", "edges", "documents", "subdocuments")
    if any(api.request()[key] for key in keys):
        raise ValueError("An empty, dedicated preview is required")
    try:
        check_registration()
        clean()
        api.check_fixture(*(json.loads(Path(path).read_text()) for path in sys.argv[1:]))
    finally:
        clean()
    assert not any(api.request()[key] for key in keys)
