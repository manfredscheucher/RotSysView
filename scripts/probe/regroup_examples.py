"""One-off (2026-12-05): examples grouped by property, not by source (Manfred via the coordinator).
index.json gets a flat "groups" list (no supergroups), every set file its new "group" title and,
for a single rotation system, its "properties" (checked by ExamplesTest against the computed ones).
Line-based, so the one-line-per-rotation-system layout stays. Run from the repo root."""
import json, re

GROUPS = [
    ("all", "All drawings of small K_n", ["all/n4-all", "all/n5-all", "all/n6-all", "all/n7-all"]),
    ("convex-obstructions", "Obstructions to convexity", ["convexity/n5-not-convex-2", "convexity/n5-not-convex-1"]),
    ("hconvex-obstruction", "Obstruction to h-convexity", ["convexity/n6-not-hconvex"]),
    ("all-edges-crossed", "h-convex, every edge crossed", [f"all-edges-crossed/n{n}-hconvex-all-edges-crossed" for n in range(11, 15)]
        + ["all-edges-crossed/n15-hconvex-all-edges-crossed", "all-edges-crossed/n15-hconvex-all-edges-crossed-sub"]
        + [f"all-edges-crossed/n{n}-hconvex-all-edges-crossed" for n in range(16, 22)]
        + ["all-edges-crossed/n22-hconvex-all-edges-crossed-sub"]),
    ("crossing-families", "h-convex, no 4-crossing family", ["crossing-families/n16-hconvex-no-4-crossing-family"]),
    ("avoiding", "Without C_k or T_k", ["avoiding/n12-gtwisted-no-T8", "avoiding/n16-no-C5-T6", "avoiding/n20-hconvex-no-C6",
        "avoiding/n21-hconvex-no-C6", "avoiding/n23-no-C6-T5"]),
    ("empty-triangles", "Empty triangles", ["empty-triangles/n8-unlucky", "empty-triangles/n10-unlucky",
        "empty-triangles/n11-hconvex-75-empty-triangles", "empty-triangles/n12-hconvex-92-empty-triangles"]),
    ("plane-hc", "Plane Hamiltonian cycles", ["plane-hc/n8-HC-not-extendable-2n-3", "plane-hc/n11-noT5-HC-plus-star"]),
]
PROPERTIES = {  # the computed ones (TagProbe, 2026-12-05); ExamplesTest checks them
    "n5-not-convex-2": ["generalized twisted", "crossing-maximal"],
    "n6-not-hconvex": ["convex"],
    "n12-gtwisted-no-T8": ["generalized twisted", "crossing-maximal"],
}
LABELS = {
    # the papers' names: Pi5,1oc is T_5 (2504.02650 Sec. 5.5), so the other one (3 crossings) is Pi5,2oc
    "n5-not-convex-1": "Pi5,2oc",
    "n5-not-convex-2": "Pi5,1oc (T_5)",
    "n6-not-hconvex": "Pi6oh",
    **{f"n{n}-all": f"n = {n}" for n in range(4, 8)},
    **{f"n{n}-hconvex-all-edges-crossed": f"n = {n}" for n in range(11, 22)},
    "n15-hconvex-all-edges-crossed-sub": "n = 15, also in subdrawings",
    "n22-hconvex-all-edges-crossed-sub": "n = 22, also in subdrawings",
    "n16-hconvex-no-4-crossing-family": "n = 16",
    "n12-gtwisted-no-T8": "n = 12, no T_8",
    "n16-no-C5-T6": "n = 16, no C_5, no T_6",
    "n20-hconvex-no-C6": "n = 20, no C_6",
    "n21-hconvex-no-C6": "n = 21, no C_6",
    "n23-no-C6-T5": "n = 23, no C_6, no T_5",
    "n8-unlucky": "n = 8, unlucky",
    "n10-unlucky": "n = 10, unlucky",
    "n11-hconvex-75-empty-triangles": "n = 11, 75 empty triangles",
    "n12-hconvex-92-empty-triangles": "n = 12, 92 empty triangles",
    "n8-HC-not-extendable-2n-3": "n = 8, cycle not extendable",
    "n11-noT5-HC-plus-star": "n = 11, no T_5",
}
# behind the "i" of a group header: what the property is, one or two sentences (the former group
# descriptions, Manfred's papers' wording)
INFO = {
    "all": "Every simple drawing of K_n for n up to 7, up to relabeling and mirroring (OEIS A276110).",
    "convex-obstructions": "A drawing is convex if every triangle has a convex side: a side that contains every edge "
        "between its vertices. It is convex if and only if it contains neither Pi5,1oc nor Pi5,2oc.",
    "hconvex-obstruction": "A convex drawing is h-convex (hereditarily convex) if the convex sides can be chosen "
        "nested. It is h-convex if and only if it does not contain Pi6oh.",
    "all-edges-crossed": "Convex drawings with n up to 10 have an uncrossed edge; the SAT paper finds h-convex ones "
        "with every edge crossed for n = 11 to 21.",
    "crossing-families": "A k-crossing family: k independent edges that cross pairwise.",
    "avoiding": "Lower bounds for the generalized Erdős–Szekeres theorem: drawings without the perfect convex C_k "
        "or the perfect twisted T_k.",
    "empty-triangles": "Harborth's conjecture: at least 2n−4 empty triangles. Aichholzer et al. prove at least n; "
        "their proof gives 2n−4 for drawings with a lucky vertex. Unlucky drawings have no lucky vertex.",
    "plane-hc": "Rafla's conjecture: every simple drawing has a plane Hamiltonian cycle. These examples limit "
        "stronger forms of it.",
}
HCONVEX = ["convex", "h-convex"]
DESCRIPTIONS = {
    "n5-not-convex-1": "Drawable, not convex; 3 crossings.",
    "n5-not-convex-2": "Drawable, not convex; the perfect twisted T_5, 5 crossings.",
    "n12-gtwisted-no-T8": "Generalized twisted without T_8: N_gt(T_8) > 12 (Section 5.5).",
    "n6-not-hconvex": "Convex, not h-convex.",
}

index = {"groups": []}
for gid, title, files in GROUPS:
    index["groups"].append({"id": gid, "title": title, "info": INFO[gid], "files": [f + ".json" for f in files]})
    for f in files:
        path = f"composeApp/examples/{f}.json"
        text = open(path, encoding="utf-8").read()
        o = json.loads(text)
        lines = text.split("\n")
        out = []
        for l in lines:
            if l.startswith('  "group":'):
                l = f'  "group": {json.dumps(title, ensure_ascii=False)},'
            elif l.startswith('  "label":') and o["name"] in LABELS:
                l = f'  "label": {json.dumps(LABELS[o["name"]], ensure_ascii=False)},'
            elif l.startswith('  "description":') and o["name"] in DESCRIPTIONS:
                l = f'  "description": {json.dumps(DESCRIPTIONS[o["name"]], ensure_ascii=False)},'
            elif l.startswith('  "properties":'):
                continue
            out.append(l)
            if l.startswith('  "description":') and len(o["rotation_systems"]) == 1:
                props = PROPERTIES.get(o["name"], HCONVEX if "hconvex" in o["name"] else [])
                out.append(f'  "properties": {json.dumps(props)},')
        new = "\n".join(out)
        json.loads(new)
        open(path, "w", encoding="utf-8").write(new)
open("composeApp/examples/index.json", "w", encoding="utf-8").write(json.dumps(index, indent=2, ensure_ascii=False) + "\n")
