"""Exercise the API against a disposable database, without touching an existing deployment."""
import json
import os
from pathlib import Path
import secrets
import sys
import subprocess
import time
import urllib.error
import urllib.request

root = Path(__file__).resolve().parent
network = "register-" + secrets.token_hex(6)
password = secrets.token_hex(24)
env = dict(os.environ, POSTGRES_PASSWORD=password, DB_PASSWORD=password)
containers = []


def docker(*args, data=None):
    return subprocess.check_output(["docker", *args], input=data, text=True, env=env, timeout=40).strip()


def request(action=None, expected=200, **values):
    data = json.dumps(dict(action=action, **values)).encode() if action else None
    req = urllib.request.Request(endpoint + "/register", data, {"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=5) as response:
            assert response.status == expected
            return json.load(response)
    except urllib.error.HTTPError as error:
        if error.code != expected:
            raise
        return json.load(error)


def paths(source):
    with urllib.request.urlopen(f"{endpoint}/dependencies/{source}", timeout=5) as response:
        return json.load(response)


def check():
    request("subdomain", name="A")
    request("subdomain", name="B")
    for kind, name in (("screen", "S"), ("api", "A"), ("api", "B"), ("table", "T"), ("batch", "J")):
        request("item", kind=kind, name=name, subdomain=1)
    request("item", 409, kind="api", name="A", subdomain=2)
    request("item", 400, kind="api", name="C")
    request("edge", 400, source=1, target=4, mode="read")
    request("edge", source=1, target=2)
    request("edge", source=2, target=3)
    request("edge", source=3, target=2)
    request("edge", source=3, target=4, mode="read")
    request("edge", source=5, target=4, mode="both")
    request("edge", source=1, target=5)
    assert any(x["cycle"] for x in paths(1))
    assert any(x["ids"] == [1,2,3,4] and x["mode"] == "read" for x in paths(1))
    assert any(x["ids"] == [1,5,4] and x["mode"] == "both" for x in paths(1))
    request("item", id=2, name="A", subdomain=2, url="https://example.org/a")
    assert any(x["ids"] == [1,2,3,4] for x in paths(1))
    request("deleteSubdomain", 409, id=1)
    request("deleteItem", 409, id=4)
    request("unlink", source=3, target=4)
    request("deleteItem", 409, id=4)
    request("unlink", source=5, target=4)
    request("deleteItem", id=4)
    request("unlink", source=3, target=2)
    assert not any(x["cycle"] for x in paths(1))
    for kind in request()["domainKinds"]:
        request("document", kind=kind, url="https://example.org/doc")
    assert len(request()["documents"]) == 3
    print("API integration checks passed")


def check_fixture(fixture, plan):
    """Use the local tester's proposed paths against a fresh API and database."""
    groups = {}
    ids = {}
    for item in fixture["items"]:
        name = item["subdomain"]
        if name not in groups:
            groups[name] = next(x["id"] for x in request("subdomain", name=name)["subdomains"]
                                if x["name"] == name)
        rows = request("item", kind=item["type"], name=item["name"], subdomain=groups[name])["items"]
        ids[item["id"]] = next(x["id"] for x in rows if x["name"] == item["name"] and x["kind"] == item["type"])
    def edge(value):
        request("edge", source=ids[value["source"]], target=ids[value["target"]], mode=value.get("mode"))
    for value in fixture["edges"]:
        edge(value)
    def check_path(key, mode, cycle=False):
        if key not in plan:
            print("Pending:", key)
            return False
        expected = [ids[i] for i in plan[key]]
        assert any(x["ids"] == expected and x["mode"] == mode and x["cycle"] == cycle
                   for x in paths(expected[0])), key
        return True
    for key, mode in (("read","read"), ("write","write"), ("both","both"),
                      ("multi","read"), ("direct","both"), ("indirect","both")):
        check_path(key, mode)
    for case, keys in (("DR-008", ("read","write","both")), ("DR-010", ("multi",)), ("DR-011", ("direct","indirect"))):
        if all(key in plan for key in keys):
            print(case + ": API checks passed")
    cases = fixture["cases"]
    src, dest = cases["DR-009"]["forbidden"]
    request("edge", 400, source=ids[src], target=ids[dest], mode="read")
    print("DR-009: API check passed")
    edge(cases["DR-018"]["add"])
    check_path("cycle", None, True)
    check_path("reachable", "read")
    if "cycle" in plan and "reachable" in plan:
        print("DR-018: API check passed")
    change = cases["DR-012"]["change"]
    edge(change)
    for source in cases["DR-012"]["affected"]:
        assert any(x["ids"][-2:] == [ids[change["source"]], ids[change["target"]]]
                   and x["mode"] == change["mode"] for x in paths(ids[source]))
    print("DR-012: API check passed")


if __name__ == "__main__":
    docker("network", "create", network)
    try:
        db = docker("run", "-d", "--network", network, "--network-alias", "db",
                    "-e", "POSTGRES_PASSWORD", "google/alloydbomni:16.14.0")
        containers.append(db)
        for _ in range(60):
            if not subprocess.run(["docker", "exec", db, "pg_isready", "-h", "localhost", "-U", "postgres"],
                                  capture_output=True, timeout=10).returncode:
                break
            time.sleep(1)
        else:
            raise TimeoutError("Database not ready")
        docker("exec", "-i", db, "psql", "-U", "postgres", "-v", "ON_ERROR_STOP=1",
               data=(root / "db/001_schema.sql").read_text().split("-- +goose Down")[0])
        app = docker("run", "-d", "--network", network, "-p", "127.0.0.1::8080",
                     "-e", "JDBC_URL=jdbc:postgresql://db:5432/postgres", "-e", "DB_USER=postgres",
                     "-e", "DB_PASSWORD", "local-design-register:trial")
        containers.append(app)
        endpoint = "http://" + docker("port", app, "8080/tcp") + "/api"
        for _ in range(30):
            try:
                request()
                break
            except (urllib.error.URLError, ConnectionError):
                time.sleep(1)
        if len(sys.argv) == 3:
            check_fixture(*(json.loads(Path(name).read_text()) for name in sys.argv[1:]))
        else:
            check()
    finally:
        for container in reversed(containers):
            try:
                docker("rm", "-fv", container)
            except (subprocess.TimeoutExpired, subprocess.CalledProcessError):
                print("Cleanup pending:", container)
        docker("network", "rm", network)
