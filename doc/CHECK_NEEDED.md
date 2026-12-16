# Check needed

Content Claude wrote or decided that Manfred has not approved yet (UI convention 7, 2026-12-06). In the
app it carries a small amber "check needed" tag (`ui/CheckNeeded.kt`), in the data `"checkNeeded": true`.
Manfred approves an item; then the marker and its line here go.

| Where | What | Why unsure |
|---|---|---|
| Examples, group `avoiding` (`index.json`) | Heading "Avoiding C_k and T_k" (was "Without C_k or T_k") | Reworded by Claude with a reviewer: each example is a lower-bound witness for N(C_a, T_b), so it avoids a C and a T (h-convex ones contain no T_5; generalized twisted ones no C_5); "Without ... or ..." was correct but stiff |
| `examples/plane-hc/n11-noT5-HC-plus-star.json` | Label "n = 11" and its group | Not in a paper; what it shows is unknown (its derived description "Drawable, not convex." was dropped 2026-12-07); its group (Plane Hamiltonian cycles) is only by the file name |
| `examples/empty-triangles/n11-hconvex-75-empty-triangles.json` | Label "n = 11" and its group | Not in a paper; only its tags are computed (75 empty triangles and its group Empty triangles only by the file name) |
| `examples/empty-triangles/n12-hconvex-92-empty-triangles.json` | Label "n = 12" and its group | Not in a paper; only its tags are computed (92 empty triangles and its group Empty triangles only by the file name) |
| `examples/avoiding/n20-hconvex-no-C6.json` | Label "n = 20" and its group | Not in the paper; only its tags are computed (no C_6 and so its group only by the file name) |
| Help > General, last paragraph; USER_GUIDE "Load rotation systems" | Sentence on the example links (`?example=...`) | New text (2026-12-08), written by Claude |
| Notes of a bad link | Toolbar status: "<name> has no number <k>, showing number 1", "<family>: no n = <v>, showing n = 6"; line at the top of the Examples dialog: "Example not found: <name>" (same texts in all four apps) | Wording by Claude ("Example not found: <name>" is the spec's); notes carry no tag |
| Properties row "symmetries" (tag in the row), its (i) text; Help > Widgets paragraph "Symmetries (in Properties)"; USER_GUIDE Properties table | Row, wording and what is counted (2026-12-08) | New, written by Claude from the shared spec; open points: n <= 3 counts every relabeling as both rotation and mirrored (the system is its own mirror image), "1 rotation" singular |
| Sphere view (View > Sphere (3D), `ui/SphereCanvas.kt`; tag in its bar) | Entry in the View menu, bar wording "Sphere: drag to rotate", its (i) text, "Back to plane", "not verified: curves may cross", the start tilt and the look (light, perspective 5 radii, alphas, dashes, width bands, shadow) | Taken over from ArrView (2026-12-14), where they are check needed too; not yet approved there either |
| Sphere view, RotSysView's own decisions (SPEC 2026-12-16) | Start from the plane drawing shown (with its outer face); sweeps vertex by vertex; the flip faces filled (the outer one too); back vertices as faded dots, crossings unmarked; Vertex colors on the back only in the color of a | Decided by Claude where ArrView's way does not fit (no circles, no colored triangles, the twisted drawings stalled) |
| Help > General paragraph on the sphere view; USER_GUIDE "Sphere view" | New text (2026-12-16), written by Claude | Not reviewed |
