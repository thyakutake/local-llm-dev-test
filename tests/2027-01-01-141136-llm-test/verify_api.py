"""Exercise the API against a disposable database, without touching an existing deployment."""
import json
import os
from pathlib import Path
import secrets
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
    return subprocess.check_output(["docker", *args], input=data, text=True, env=env).strip()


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


if __name__ == "__main__":
    docker("network", "create", network)
    try:
        db = docker("run", "-d", "--network", network, "--network-alias", "db",
                    "-e", "POSTGRES_PASSWORD", "google/alloydbomni:16.14.0")
        containers.append(db)
        for _ in range(60):
            if not subprocess.run(["docker", "exec", db, "pg_isready", "-h", "localhost", "-U", "postgres"],
                                  capture_output=True).returncode:
                break
            time.sleep(1)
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
        check()
    finally:
        for container in reversed(containers):
            docker("rm", "-fv", container)
        docker("network", "rm", network)
