"""Verify the exported Room schema and actual DAO queries with synthetic in-memory SQLite.
Complements Android migration tests. Never opens the user's database.
"""
import json
import re
import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SOURCE = (ROOT / "app/src/main/java/vn/scamshield/data/local/HistoryDatabase.kt").read_text("utf8")


def schema(version):
    db = json.loads(next((ROOT / "app/schemas").rglob(f"{version}.json")).read_text("utf8"))["database"]
    assert db["version"] == version
    result = sqlite3.connect(":memory:")
    for entity in db["entities"]:
        for item in [entity, *entity["indices"]]:
            result.execute(item["createSql"].replace("${TABLE_NAME}", entity["tableName"]))
    return result


def query(start):
    queries = re.findall(r'@Query\("([^"]+)"\)|@Query\("""([^"]+)"""\)', SOURCE)
    return next(a or b for a, b in queries if (a or b).startswith(start))


def check():
    db, fresh = schema(1), schema(3)
    db.execute("""INSERT INTO scans(owner,id,type,level,signalsJson,advice,status,createdAt,fromQr)
                  VALUES('legacy','same','MESSAGE','LOW','[]','','COMPLETE',1,0)""")
    for source in (1, 2):
        block = SOURCE.split(f"object : Migration({source}, {source+1})", 1)[1].split("\n            }", 1)[0]
        statements = re.findall(r'db\.execSQL\("([^"]+)"\)|db\.execSQL\("""([^"]+)"""\)', block)
        assert statements
        for a, b in statements:
            db.execute(a or b)
        assert db.execute("SELECT id,billExpected,billActual FROM scans WHERE owner='legacy'").fetchall() == [
            ("same", None, None)]
    for table in ("scans", "ai_cache"):
        for pragma in ("table_info", "index_list", "foreign_key_list"):
            sql = f"PRAGMA {pragma}({table})"
            assert db.execute(sql).fetchall() == fresh.execute(sql).fetchall()
    db.executemany("INSERT INTO scans VALUES(?,?,?,?,?,?,?,?,?,?,?,?)", (
        (owner, str(i), "MESSAGE", 0, "LOW", "[]", "", "COMPLETE", i//3, 0, None, None)
        for owner in ("a", "b") for i in range(1000)))
    sql = query("SELECT * FROM scans WHERE owner = :owner\n")
    args = dict(owner="a", type=None, qr=None, level=None, offset=0)
    history_plan = [row[-1] for row in db.execute("EXPLAIN QUERY PLAN "+sql, args)]
    assert any("index_scans_owner_createdAt" in step for step in history_plan)
    ids = set()
    for offset in range(0, 1000, 50):
        rows = db.execute(sql, dict(args, offset=offset)).fetchall()
        assert len(rows) == min(51, 1000-offset)
        assert all(row[0] == "a" and row[1] not in ids for row in rows)
        ids.update(row[1] for row in rows[:50])
    assert len(ids) == 1000
    db.execute(query("DELETE FROM scans WHERE owner = :owner AND"), {"owner": "a", "id": "1"})
    assert db.execute("SELECT owner FROM scans WHERE id='1'").fetchall() == [("b",)]
    db.executemany("INSERT INTO ai_cache VALUES(?,?,?,?,?,?)",
                   (("a", str(i), "synthetic", "{}", 1, i+2) for i in range(110)))
    db.execute(query("DELETE FROM ai_cache WHERE expiresAt"), {"now": 6})
    db.execute(query("DELETE FROM ai_cache WHERE rowid"))
    assert db.execute("SELECT count(*) FROM ai_cache").fetchone() == (100,)
    cache = query("SELECT * FROM ai_cache")
    args = dict(scope="a", key="109", now=110)
    cache_plan = [row[-1] for row in db.execute("EXPLAIN QUERY PLAN "+cache, args)]
    assert any("scope=? AND cacheKey=?" in step for step in cache_plan)
    assert db.execute(cache, args).fetchone()
    for other in [dict(scope="b"), dict(now=111)]:
        assert db.execute(cache, {**args, **other}).fetchone() is None
    assert db.execute("PRAGMA integrity_check").fetchone() == ("ok",)
    db.close()
    fresh.close()
    print("PASS SQLite", sqlite3.sqlite_version, "1 -> 2 -> 3, 20 pages, two owners, expiry and capacity")
    print(*history_plan, *cache_plan, sep="\n")


if __name__ == "__main__":
    check()
