# Check needed

Content Claude wrote or decided that Manfred has not approved yet (UI convention 7, 2026-12-06). In the
app it carries a small amber "check needed" tag (`ui/CheckNeeded.kt`), in the data `"checkNeeded": true`.
Manfred approves an item; then the marker and its line here go.

| Where | What | Why unsure |
|---|---|---|
| Examples, group `avoiding` (`index.json`) | Heading "Avoiding C_k and T_k" (was "Without C_k or T_k") | Reworded by Claude with a reviewer: each example is a lower-bound witness for N(C_a, T_b), so it avoids a C and a T (h-convex ones contain no T_5; generalized twisted ones no C_5); "Without ... or ..." was correct but stiff |
| `examples/plane-hc/n11-noT5-HC-plus-star.json` | Description "Drawable, not convex.", label "n = 11" | Not in a paper; derived from its computed properties only, what it shows is unknown; its group (Plane Hamiltonian cycles) is only by the file name |
| `examples/empty-triangles/n11-hconvex-75-empty-triangles.json` | Description "h-convex.", label "n = 11" | Not in a paper; derived from its computed properties only (75 empty triangles and its group Empty triangles only by the file name) |
| `examples/empty-triangles/n12-hconvex-92-empty-triangles.json` | Description "h-convex.", label "n = 12" | Not in a paper; derived from its computed properties only (92 empty triangles and its group Empty triangles only by the file name) |
| `examples/avoiding/n20-hconvex-no-C6.json` | Description "h-convex.", label "n = 20" | Not in the paper; derived from its computed properties only (no C_6 and so its group only by the file name) |
