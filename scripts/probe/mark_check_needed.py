"""One-off (2026-12-06, UI convention 7): "checkNeeded": true on the groups and example files whose
headings, labels or descriptions Claude derived and Manfred has not approved yet (doc/CHECK_NEEDED.md
lists them). Idempotent. Run from the repo root."""
import json

# only what is still open (Manfred looked over the rest, 2026-12-06): the reworded heading and the
# descriptions derived from the computed properties of the files not in a paper
GROUPS = {"avoiding"}
FILES = {"n11-noT5-HC-plus-star", "n11-hconvex-75-empty-triangles", "n12-hconvex-92-empty-triangles", "n20-hconvex-no-C6"}

TITLE = "Avoiding C_k and T_k"

ip = "composeApp/examples/index.json"
index = json.load(open(ip, encoding="utf-8"))
groups = []
for g in index["groups"]:
    g = {k: v for k, v in g.items() if k != "checkNeeded"}
    if g["id"] == "avoiding":
        g["title"] = TITLE
    if g["id"] in GROUPS:
        g = {"id": g["id"], "title": g["title"], "checkNeeded": True, **{k: v for k, v in g.items() if k not in ("id", "title")}}
    groups.append(g)
    for f in g["files"]:
        path = f"composeApp/examples/{f}"
        lines = [l for l in open(path, encoding="utf-8").read().split("\n") if not l.startswith('  "checkNeeded":')]
        name = json.loads("\n".join(lines))["name"]
        if g["id"] == "avoiding":
            lines = [f'  "group": {json.dumps(TITLE)},' if l.startswith('  "group":') else l for l in lines]
        if name in FILES:
            k = next(i for i, l in enumerate(lines) if l.startswith('  "label":'))
            lines.insert(k + 1, '  "checkNeeded": true,')
        text = "\n".join(lines)
        json.loads(text)
        open(path, "w", encoding="utf-8").write(text)
open(ip, "w", encoding="utf-8").write(json.dumps({"groups": groups}, indent=2, ensure_ascii=False) + "\n")
