"""Offline PR checks. Runtime acceptance is evaluated separately after deployment."""

import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory


def require(text, *patterns):
    missing = [pattern for pattern in patterns if not re.search(pattern, text, re.I | re.S)]
    if missing:
        raise ValueError(f"Missing contract: {missing}")


def check_graph(source, case):
    lib = Path(os.environ["KOTLIN_LIB"])
    stdlib, = lib.glob("kotlin-stdlib-*.jar")
    with TemporaryDirectory(dir=os.environ["TMPDIR"]) as target:
        java = ["/usr/bin/java", "-XX:-UsePerfData", "-Djava.io.tmpdir=" + target]
        subprocess.run([*java, "-cp", str(lib / "*"), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
                        "-no-stdlib", "-no-reflect", "-classpath", str(stdlib), "-d", target,
                        str(source), str(Path(__file__).with_name("TraceCheck.kt"))], check=True, timeout=75)
        subprocess.run([*java, "-cp", target + ":" + str(stdlib), "register.TraceCheckKt", case],
                       check=True, timeout=10)


def check_web(root, job):
    """Compile and operate widgets in a disposable copy with fixed HTTP responses."""
    steps = Path(__file__).resolve().parents[1] / "04-web"
    stages = json.loads((steps / "steps.json").read_text())
    with TemporaryDirectory(dir=os.environ["TMPDIR"]) as temp:
        web = Path(temp) / "frontend"
        shutil.copytree(root / "frontend", web)
        pubspec = web / "pubspec.yaml"
        pubspec.write_text(pubspec.read_text() + "\ndev_dependencies:\n  flutter_test:\n    sdk: flutter\n")
        tests = web / "test"
        tests.mkdir()
        for stage in stages:
            name = stage["test"]
            if Path(name).name != name:
                raise ValueError("Invalid widget test name")
            shutil.copyfile(steps / name, tests / name)
            if stage["id"] == job:
                break
        flutter = os.environ["FLUTTER_BIN"]
        subprocess.run([flutter, "pub", "get", "--offline"], cwd=web, check=True, timeout=60)
        subprocess.run([flutter, "test", "--no-pub", "--reporter", "expanded"],
                       cwd=web, check=True, timeout=100)


def check(root, job, case):
    plan = json.loads((root / "plan.json").read_text())
    entry = next(j for j in plan["jobs"] if j["id"] == job)
    if case not in entry["criteria"]:
        raise ValueError("Unassigned criterion")
    source = []
    for name in entry["paths"]:
        path = Path(name)
        if not path.resolve().is_relative_to(root.resolve()) or path.is_symlink():
            raise ValueError("Unexpected path")
        source.append(path.read_text())
    text = "\n".join(source)
    if job == "schema":
        if "-- +goose Up" not in text.splitlines() or "-- +goose Down" not in text.splitlines():
            raise ValueError("Expected exact lines: -- +goose Up and -- +goose Down")
        require(text, r"--\s*\+goose Up", r"--\s*\+goose Down",
                r"unique\s*\(\s*kind\s*,\s*name\s*\)", r"references\s+subdomains",
                r"unique\s*\(\s*source_id\s*,\s*target_id\s*\)", r"on delete cascade")
        for table in ("items", "subdomains", "dependencies", "domain_documents", "subdomain_documents"):
            require(text, rf"create\s+table\s+{table}\b", rf"drop\s+table\s+(?:if exists\s+)?{table}\b")
        for table, count in (("items", 1), ("dependencies", 2), ("subdomain_documents", 1)):
            definition = re.search(rf"create\s+table\s+{table}\s*\((.*?)\)\s*;", text, re.I | re.S)
            if not definition:
                raise ValueError(f"Missing table declaration: {table}")
            rule = "CASCADE" if table == "subdomain_documents" else "RESTRICT"
            actual = re.findall(r"REFERENCES\s+\w+\s*\([^)]*\)(?:\s+ON\s+DELETE\s+"
                                r"(CASCADE|SET\s+NULL|SET\s+DEFAULT|RESTRICT|NO\s+ACTION))?",
                                definition[1].upper())
            actual = ["RESTRICT" if value in ("", "NO ACTION") else value for value in actual]
            if actual != [rule] * count:
                raise ValueError(f"{table}: expected {count} x ON DELETE {rule}, actual {actual}")
        kinds = re.search(r"\bkind\s+IN\s*\(([^)]+)\)", text, re.I)
        if not kinds or set(re.findall(r"'([^']+)'", kinds[1])) != {"screen", "api", "batch", "table"}:
            raise ValueError("items.kind: expected screen, api, batch, table")
    elif job == "graph":
        require(text, r"package\s+register", r"data class Edge\b", r"data class PathResult\b",
                r"fun\s+trace\(", r"List\s*<\s*PathResult\s*>")
        if case == "DR-018":
            require(text, r"cycle", r"visited|contains|\sin\s")
        check_graph(Path(entry["paths"][0]), case)
    elif job == "api":
        require(text, r"package\s+register", r"fun\s+main\(", r"JDBC_URL", r"DB_PASSWORD",
                r"DB_USER", r"register", r"dependencies", r"trace\(", r"400", r"409")
        actions = {
            "DR-002": "deleteSubdomain", "DR-003": "subdomain_id", "DR-004": "item",
            "DR-006": "items", "DR-007": "deleteItem", "DR-008": "both", "DR-009": "screen",
            "DR-012": "edge", "DR-013": "domain_documents", "DR-014": "subdomain_documents",
            "DR-015": "subdomain", "DR-016": "unlink",
        }
        require(text, actions[case])
    elif job in ("webbasic", "weblinks", "web"):
        if job == "web":
            require(text, "runApp", "依存関係一覧", "循環参照")
        check_web(root, job)
    elif job == "infra":
        chart, app = source
        require(chart, "Deployment", "Service", "readinessProbe", "register-db", "8080",
                "apiImage", "webImage", "databaseHost", "imagePullPolicy")
        require(app, "kind: Application", "argocd", "targetRevision", "syncPolicy",
                re.escape(str(root / "helm")), re.escape(plan["project"]), re.escape(plan["run"]))
    else:
        raise ValueError("Unknown job")


if __name__ == "__main__":
    check(Path(sys.argv[1]), sys.argv[2], sys.argv[3])
