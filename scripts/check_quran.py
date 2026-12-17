import json
from pathlib import Path
root = Path(__file__).resolve().parents[1] / "app/src/main/assets/quran"
index = json.loads((root / "index.json").read_text(encoding="utf-8"))
surahs = [json.loads(x) for x in (root / "quran.txt").read_text(encoding="utf-8").splitlines()]
assert len(index) == len(surahs) == 114
expected = []
for n, (meta, text) in enumerate(zip(index, surahs), 1):
    assert meta["n"] == n
    assert len(text["a"]) == len(text["b"]) == meta["count"]
    assert all(isinstance(x, str) and x.strip() for x in text["a"] + text["b"])
    expected.extend((n, a) for a in range(1, meta["count"] + 1))
assert len(expected) == 6236
pages = [list(map(int, x.split())) for x in (root / "pages.txt").read_text().splitlines() if x.strip()]
assert len(pages) == 604
actual = []
for s, a, e, b in pages:
    assert 1 <= s <= e <= 114
    for n in range(s, e + 1):
        start = a if n == s else 1
        end = b if n == e else index[n-1]["count"]
        assert 1 <= start <= end <= index[n-1]["count"]
        actual.extend((n, v) for v in range(start, end+1))
assert actual == expected, "Page coverage mismatch"
print("PASS: 114 surahs, 6236 Arabic/Bengali pairs, 604 pages, exact ordered coverage. Not a religious text verification.")
