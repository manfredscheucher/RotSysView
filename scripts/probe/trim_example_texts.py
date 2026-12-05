"""One-off (2026-12-05): database/website links leave the example files (they go to Help > Further
reading), the trivial set descriptions get shorter, index.json loses its group descriptions.
Line-based, so the one-line-per-rotation-system layout stays. Run from the repo root."""
import glob, json, re

MOVED = ("https://oeis.org/", "https://lidicky.name/", "https://github.com/manfredscheucher/rotsys-sat")
DESCRIPTIONS = {
    **{f"n{n}-all": "Up to relabeling and mirroring." for n in range(4, 8)},
    "n15-hconvex-all-edges-crossed-sub": "Every edge crossed also in subdrawings (rotsys-sat -aecsub); not in the paper.",
    "n22-hconvex-all-edges-crossed-sub": "Every edge crossed also in subdrawings (rotsys-sat -aecsub); not in the paper.",
}

for path in glob.glob("composeApp/examples/*/*.json"):
    lines = open(path, encoding="utf-8").read().split("\n")
    name = json.loads("\n".join(lines))["name"]
    out = [l for l in lines if not (l.strip().startswith('{"title"') and any(u in l for u in MOVED))]
    # the last link line has no trailing comma
    i = out.index('  "links": [')
    j = out.index("  ],", i)
    links = out[i + 1:j]
    if not links:
        del out[i:j + 1]
    else:
        out[i + 1:j] = [l.rstrip(",") + "," for l in links[:-1]] + [links[-1].rstrip(",")]
    if name in DESCRIPTIONS:
        out = [f'  "description": {json.dumps(DESCRIPTIONS[name], ensure_ascii=False)},' if l.startswith('  "description":') else l for l in out]
    text = "\n".join(out)
    json.loads(text)
    open(path, "w", encoding="utf-8").write(text)

idx = "composeApp/examples/index.json"
o = json.load(open(idx, encoding="utf-8"))
for sg in o["supergroups"]:
    sg.pop("description", None)
    for g in sg["groups"]:
        g.pop("description", None)
open(idx, "w", encoding="utf-8").write(json.dumps(o, indent=2, ensure_ascii=False) + "\n")
