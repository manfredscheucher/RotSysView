"""One-off (2026-12-06, the coordinator's decisions): the database/website links (OEIS, Lidický's data,
rotsys-sat on GitHub) come back on their sets as of commit 70c2b83 (shown behind the "i", not in the
list); the N_... bounds and section numbers leave the visible descriptions for "note" (behind the "i");
the files not in a paper get a description from their computed properties only. Run from the repo root."""
import json, subprocess

# applied first to more files; the review (2026-12-06) reverted all but the N_... bounds and the files
# not in a paper to their previous descriptions (only decision 4 moved text behind the "i")
DESCRIPTIONS = {  # name: (visible description, note behind the "i" or None)
    "n12-gtwisted-no-T8": ("Generalized twisted, without T_8.", "N_gt(T_8) > 12 (Section 5.5)."),
    "n16-no-C5-T6": ("Neither C_5 nor T_6.", "N_s(C_5, T_6) > 16 (Section 5.5)."),
    "n21-hconvex-no-C6": ("h-convex, without C_6.", "N_hcv(C_6) > 21 (Section 5.5)."),
    "n23-no-C6-T5": ("Neither C_6 nor T_5.", "N_s(C_6, T_5) > 23 (Section 5.5)."),
    "n16-hconvex-no-4-crossing-family": ("h-convex.", "Section 5.4."),
    "n8-unlucky": ("No lucky vertex; 12 empty triangles.", "The only such drawing on at most 9 vertices (Section 4.3)."),
    "n10-unlucky": ("No lucky vertex.", "Contains n = 8, unlucky (Section 4.3)."),
    "n8-HC-not-extendable-2n-3": ("A plane Hamiltonian cycle that extends by only 4 edges.",
                                  "Not to a plane subdrawing on 2n−3 edges (Section 4.1, Figure 8)."),
    "n15-hconvex-all-edges-crossed-sub": ("Every edge crossed, also in subdrawings.", "rotsys-sat -aecsub; not in the paper."),
    "n22-hconvex-all-edges-crossed-sub": ("Every edge crossed, also in subdrawings.", "rotsys-sat -aecsub; not in the paper."),
    **{f"n{n}-hconvex-all-edges-crossed": ("Every edge crossed.", "Such drawings exist for n = 11 to 21 (Section 5.3).")
       for n in range(11, 22)},
    # not in a paper: from the computed properties only (Manfred, 2026-12-06)
    "n11-noT5-HC-plus-star": ("Drawable, not convex.", None),
    "n11-hconvex-75-empty-triangles": ("h-convex.", None),
    "n12-hconvex-92-empty-triangles": ("h-convex.", None),
    "n20-hconvex-no-C6": ("h-convex.", None),
}

# their labels said what the file names claim; now only n (Manfred: no claims beyond the properties)
LABELS = {"n11-noT5-HC-plus-star": "n = 11", "n11-hconvex-75-empty-triangles": "n = 11",
          "n12-hconvex-92-empty-triangles": "n = 12", "n20-hconvex-no-C6": "n = 20"}

index = json.load(open("composeApp/examples/index.json", encoding="utf-8"))
for g in index["groups"]:
    for f in g["files"]:
        path = f"composeApp/examples/{f}"
        old = json.loads(subprocess.run(["git", "show", f"70c2b83:{path}"], capture_output=True, text=True, check=True).stdout)
        lines = open(path, encoding="utf-8").read().split("\n")
        o = json.loads("\n".join(lines))
        papers = [l for l in o.get("links", [])]
        data = [l for l in old.get("links", []) if not l["title"].startswith("Paper: ")]
        links = papers + [l for l in data if l not in papers]
        # drop the old links block and any note, then write them after the description
        if '  "links": [' in lines:
            i = lines.index('  "links": [')
            j = lines.index("  ],", i)
            del lines[i:j + 1]
        lines = [l for l in lines if not l.startswith('  "note":')]
        k = next(i for i, l in enumerate(lines) if l.startswith('  "description":'))
        desc, note = DESCRIPTIONS.get(o["name"], (o["description"], None))
        lines[k] = f'  "description": {json.dumps(desc, ensure_ascii=False)},'
        if o["name"] in LABELS:
            lines = [f'  "label": {json.dumps(LABELS[o["name"]])},' if l.startswith('  "label":') else l for l in lines]
        extra = []
        if note: extra.append(f'  "note": {json.dumps(note, ensure_ascii=False)},')
        if links:
            extra.append('  "links": [')
            extra += ["    " + json.dumps(l, ensure_ascii=False) + ("," if n < len(links) - 1 else "") for n, l in enumerate(links)]
            extra.append("  ],")
        # after "properties" if present, else after the description
        at = next((i for i, l in enumerate(lines) if l.startswith('  "properties":')), k)
        lines[at + 1:at + 1] = extra
        text = "\n".join(lines)
        json.loads(text)
        open(path, "w", encoding="utf-8").write(text)
