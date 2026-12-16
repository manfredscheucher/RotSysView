# RotSysView spec log

Newest first. Requests are Manfred's (summarized, quoted where useful), decisions and
interpretations are recorded so that a reviewer can check them.

## 2026-12-16: No Greek letters, arXiv years, (i) only on the selected leaf (Manfred's decisions)

### Request (Manfred, via the coordinator, translated)

Three decisions for ArrView, PoCoView and RotSysView: (1) no Greek letters in the UI, the rule of
2026-11-30 stands; RotSysView's "Pi_{5,1}^{oc}" stays, ArrView's N_6^Δ gets a non-Greek rendering;
(2) literature years are always the year of the first arXiv version, in every "Literature:" line and
every `year` field; a paper without an arXiv version gets its publication year (listed in
CHECK_NEEDED); every year checked on the arXiv abs page; (3) the (i) appears only on the selected leaf
of the examples tree (RotSysView already does).

### Done

- Greek letters: the labels keep the word "Pi" (Pi_{5,1}^{oc}, Pi_{5,2}^{oc}, Pi_{6}^{oh}); ArrView
  now writes N_{6}^{tri}, so the apps follow one rule. No Greek letters in visible text.
- Years (rule in `doc/DEVELOPMENT.md`): Aichholzer et al. (empty triangles) 2015 -> 2013, Balogh,
  Lidický, Salazar 2019 -> 2017; Bergold et al. 2023 and Bergold, Scheucher 2025 unchanged. The About
  dialog's "Literature" list (`ui/Dialogs.kt` PAPERS) keeps its full references with journal years
  (not "Literature:" lines of the examples; check needed).
- (i): unchanged (selected leaf only); Help now says "The (i) of the selected entry".

### Checked (paper, year), arXiv abs page "Submitted on" of v1, 2026-12-16

| Paper | arXiv | Year |
|---|---|---|
| Bergold, Scheucher, Investigating simple drawings of K_n using SAT | 2504.02650 (3 Apr 2025) | 2025 |
| Bergold et al., Using SAT to study plane Hamiltonian substructures in simple drawings | 2305.09432 (16 May 2023) | 2023 |
| Aichholzer et al., Empty triangles in good drawings of the complete graph | 1306.5081 (21 Jun 2013) | 2013 |
| Balogh, Lidický, Salazar, Closing in on Hill's conjecture | 1711.08958 (24 Nov 2017) | 2017 |

## 2026-12-16: Example names, Literature, no member chooser, family n in the toolbar (as ArrView)

### Request (Manfred, via the coordinator, translated)

Carry ArrView's examples rework (ArrView commit c4a7df2, its SPEC 2026-12-16) over, so the three apps
stay uniform: labels are the names from the papers where a paper names the object, otherwise
"n = k" / "n = k, <what tells it apart>", never sentences and no property tags that repeat the
group's criterion; behind the (i) no "Found in:" and no "Data:" lines, only the description and a
block "Literature:" with one linked line per source, "Authors year, Title" (arXiv abs page or DOI);
no member chooser in the Examples dialog, lists load at member 1 and the toolbar switches members
(links with a number keep working); a group "Misc" for what fits no property group; a loaded family
gets the compact "n: − k +" stepper in the toolbar (value loads after 400 ms, undoable, status line and
link updated; several parameters: a "Parameters" button with a popover); groups by property (the
SAT framework supergroup regrouped if it still is by source); no branding in visible text. Where an
app has no families or no lists, skip that part and say so.

### Done

- Labels (`ExamplesTest.labelsAreAPapersNameOrNAndWhatTellsItApart`): the paper's names from
  Bergold, Scheucher, "Investigating simple drawings of K_n using SAT" (https://arxiv.org/abs/2504.02650,
  read in its HTML view): Pi_{5,1}^{oc} (= T_5), Pi_{5,2}^{oc}, Pi_{6}^{oh}; else "n = k" / "n = k, <what
  tells it apart>": "n = 12, no T_{8}", "n = 20, no C_{6}" (was "n = 20"), "n = 11, 75 empty
  triangles" (was "n = 11"). Sub- and superscripts are written `Pi_{5,1}^{oc}` and set by `nameText`
  (ui/NameText.kt, copied from ArrView) in labels, group titles ("All drawings of small K_{n}",
  "Avoiding C_{k} and T_{k}"), group infos, descriptions, paper titles, family names ("Perfect convex
  C_{n}") and the status line. Lists show their size as "n = 6 (102)", as ArrView and PoCoView.
- No property tags in the tree (`NameAndTags` removed); the "Show only:" filter stays.
- Info: the selected leaf has an "i" (ArrView's); behind it the description and "Literature:" with one
  linked line per paper (`ExampleLink.citation`, the new fields `authors` and `year`). The notes were
  folded into the descriptions (without section numbers), every set has a description now; "Found
  in:", the data source line, OEIS and the rotsys-sat GitHub links are gone from the dialog (the
  websites stay in Help > Further reading). The families' info: the description and the same
  Literature line. Sets not in a paper have no Literature block.
- No member chooser: Load opens a list at member 1, `<` `>` step; links with `number` unchanged.
- Status line: `Examples.displayName` (the paper's name, else "<group>, <rest of the label>", a family's
  title; files and filtered lists keep their name).
- Toolbar: `FamilyStepper` (Panels.kt) after the `<` `>` of a set, RotSysView's `CompactNumberField`
  (ktoy's look; an empty error text now means the red border only); a value standing 400 ms loads
  (`AppState.loadedFamily`, `changeFamilyN`: "Save changes?" first, then the undoable load as the
  dialog's), the status line and link follow.
- Groups: already by property since 2026-12-05 (no supergroups, no "SAT framework" or "Database" node);
  nothing to regroup. Misc: not added, every bundled set fits its group. Several parameters: both
  families have only n, so no "Parameters" button (not built, as ArrView).
- Help (General), USER_GUIDE and DEVELOPMENT (schema) updated, doc/img/examples.png re-rendered.
- Tests: ExamplesTest (labels, display names, literature fields, descriptions), AppUiTest (info
  content, no chooser, no tags, the toolbar family stepper with undo), ExampleLinksUiTest (texts).

### Decisions (Claude's, check needed, doc/CHECK_NEEDED.md)

- The label and description wording; "n = 6 (102)" instead of "n = 6, 102 rotation systems".
- The years (arXiv year for Bergold et al. 2023), Balogh, Lidický, Salazar's paper instead of their data
  page, OEIS dropped from the sets.
- Years: the year of the version Manfred's bibliography or the file's reference names (journal year
  where published: Aichholzer et al. 2015, Balogh et al. 2019; else the arXiv year: Bergold et al.
  2023, Bergold, Scheucher 2025), linked to the arXiv abs page. The three apps do not yet follow one
  written rule; open for Manfred.
- Left as they were (outside the Examples dialog): the flat "Pi4o / Pi5,1o / Pi5,2o / Pi6oh" in Help,
  the Drawable (i) and the not-drawable message, and "Found in:" in the Properties > Classes (i).
- n11-noT5-HC-plus-star stays in Plane Hamiltonian cycles (its group only by its file name, check
  needed); it would be the one candidate for Misc.
- The "check needed" tag on the row only (it was also in the details); the "i" only on the selected
  leaf; sub- and superscripts as styled text (no special glyphs). The paper writes the Greek
  capital Pi; the labels keep the word "Pi" (Pi_{5,1}^{oc}), because the spec of 2026-11-30 says no
  Greek letters in the UI. ArrView's N_{6}^{Δ} has a Greek letter, so the two apps differ here until
  Manfred decides which rule wins.

## 2026-12-16: Sphere view (3D)

### Request (Manfred, via the coordinator)

"You can also do the sphere option in RotSysView, the default stays the plane." The same as ArrView's
sphere view (ArrView `doc/SPEC.md`, 2026-12-14 "Sphere view (3D)"): the plane drawing of the current
object is the start, spread on the sphere, edges as smooth curves on the sphere, the same certificate
(embedding and rotation system kept), the same look (real 3D: shading, slight perspective, front and back
clearly apart, smooth curves), the same controls (arcball drag, touch drag, wheel / pinch, keys), the same
menu entry View > Sphere (3D) and bar texts; the default stays the plane view.

### Done (the implementation mirrors ArrView's: same decisions, same check-needed items)

- `core/Sphere.kt`, `SphereLayout`: the graph is the vertex-edge-face graph of the planarization with a
  vertex for every face (the outer one too): the vertices of K_n and the crossings, one segment vertex
  per edge of the planarization, one face vertex per face. (1) Start: the plane drawing shown (its
  straight-line Tutte embedding, `RotDrawing.positions`, its outer face, so Make outer face and the
  Settings change the start), a segment vertex at the middle of its segment, a face vertex at the mean
  of its corners, inverse stereographic projection scaled so the mean height is 0, the outer face's
  vertex at the north pole; mirrored if needed so the faces are counterclockwise seen from outside.
  (2) Spread: spherical Tutte sweeps (uniform weights) with the centering by the centroid of the
  planarization's vertices; a sweep is kept only if the drawing is still a certified embedding; at
  most 400 sweeps. (3) Curves: each segment is a smooth curve through its two ends (Hermite pieces,
  tangents along its edge of K_n, the same tangent on both sides of a crossing), else through its
  segment vertex too, else two great-circle pieces through the segment vertex; halved until every piece
  is at most 0.04 rad.
- Certificate (`SphereLayout.certifyDrawing`): per face, the triangles from its vertex to every piece
  of its boundary are all counterclockwise and together have area 4π: an embedding. The faces are
  oriented by the rotation system (`counterclockwiseFaces`: at vertex 0 the face cycles must turn as
  its rotation says), so the certificate also says the drawing has the rotation system, not its
  mirror image. Independent test checks (`SphereCheck`): no two pieces meet except at common ends, at
  every vertex of K_n the edges leave in its rotation (counterclockwise seen from outside), at every
  crossing the two edges alternate, all points on the unit sphere. If it ever fails, the bar says
  "not verified: curves may cross".
- View (`ui/SphereCanvas.kt`, ArrView's renderer): View > Sphere (3D) (a check item; in the sphere view
  View's Fit reads Reset view and Zoom acts on the sphere), the canvas replaced by a bar
  "Sphere: drag to rotate" (i) (check needed), Reset view, Back to plane (also Esc). The same look:
  perspective (eye at 5 radii), lit translucent body, highlight, shadow, shaded translucent front
  faces, front curves thinner towards the rim, back side tinted with dashed thinner curves under a
  veil; arcball (mouse and touch), wheel and pinch zoom (0.5 to 6), arrow keys 10 degrees, + / -,
  0 / Home reset. The view stays on through flips, set steps, loads, undo / redo and setting changes
  (computed in the background after the plane drawing, "Computing…" over the previous one, 8 cached).
  A system that is not drawable shows the plane canvas's reason ("Cannot draw: ...") instead.
- Tests: `SphereLayoutTest` (C_4, T_5, C_9, T_10, members of n6-all and n7-all, the start example in
  both styles, all drawings of K_4 to K_6, C_16 and T_16: certified, rotation system kept, no crossing
  pieces, smooth at the crossings; the certificate rejects the mirror image and a broken drawing),
  `SphereUiTest` (menu, mouse and touch drag, wheel, keys, Reset view, View menu, (i), set step, flip,
  Ctrl+Z, a system that is not drawable, Esc, Back to plane), `RenderTest.sphereView` (screenshots).
  JVM times of the layout (after the plane drawing): n <= 10 under 0.2 s, C_20 0.6 s, the n = 23
  example 0.5 s.

### What differs from ArrView, and why

- No rounding phase: ArrView pulls each pseudocircle towards its best-fit plane so it looks like a
  real circle; the edges of K_n are no circles, so there is nothing to round.
- The sweeps go vertex by vertex (Gauss-Seidel) and a vertex whose move would flip one of its fan
  triangles halves its own step (or stays); ArrView moves all vertices at once and halves the step of
  all. With ArrView's way the twisted drawings stalled at once (T_10 after 16 sweeps, the longest
  segment 243 times the shortest; T_16 4800 times), because the plane drawing's tiny regions flip with
  any common step. Vertex by vertex: T_10 12, T_16 70, C_9 7; the pictures spread over the whole
  sphere. The centering is halved while it would break the embedding.
- Faces filled: the canvas fills no triangles and digons as ArrView does, but the faces where a click
  flips (light yellow); the sphere fills those, the outer one too (on the sphere no face is outer).
  Nothing can be clicked on the sphere, so the fill only marks where the flips are.
- Colors as on the canvas: Edge colors (one color per edge) or Vertex colors (edge ab in the color of
  a, dashed in the color of b on top in front; on the back only the color of a, dashed).
- The vertices of K_n are drawn as on the canvas in front (with their numbers, Settings > Vertex
  numbers) and as small faded dots on the back; crossings are not marked (the canvas does not mark
  them either). ArrView marks the back crossings, which are its vertices.
- No "not while inserting" reason (RotSysView has no insert mode).

### Decisions (Claude's, check needed)

- As ArrView: view only (no clicks, Export SVG exports the plane drawing), uniform weights, centering
  by the centroid of the planarization's vertices, the entry in the View menu, the bar wording, its (i)
  text, "Back to plane", "not verified: curves may cross", the start tilt and the look.
- RotSysView's own: the start is the plane drawing shown (with its outer face), the vertex-by-vertex
  sweeps, the flip faces filled, the back vertex dots, the colors of Vertex colors on the back.

## 2026-12-08: Symmetries in Properties

### Request (Manfred, uniform for ArrView, PoCoView, RotSysView)

"kannst du bitte symmetries auch dazu geben bei properties? das fehlt aktuell sowohl pocoview als auch
arrview bzw auch rotsys - symmetrien automorphismen graphen gruppen ordnung in pyotlib".

### Spec (shared)

- One row "Symmetries" in Properties: `12 (6 rotations, 6 mirrored)`, only rotations `3 (3 rotations)`,
  trivial `1`; an (i) with one sentence on what is counted.
- Counted: the relabelings of the elements that map the object to itself ("rotations") or to its mirror
  image ("mirrored"), split as pyotlib's `SmallLambda.getLexMinSymmetries`; each automorphism once, not
  once per starting flag. Lazy/cached, no UI freeze for the largest examples. Tests with known values and
  against brute force; Help/user guide one line; new text "check needed".

### Decisions (RotSysView)

- Rotation systems: rotations = vertex relabelings keeping every rotation, mirrored = relabelings
  mapping the system to its mirror image (all rotations reversed); the total is their sum (pyotlib's).
- Computed over the natural labelings of the lex-min search (`a, b`, then the rotation of a after b;
  for the mirror image the reversed rotation), compared with the natural form of the system. For n >= 3
  a relabeling is fixed by the images of 0 and 1, so each is counted once; O(n^4), all bundled examples
  (n <= 23) together take about 0.1 s, so it is computed synchronously (`remember(rs)`), no "...".
- n <= 3: the system is its own mirror image, so every relabeling counts as both (pyotlib's double
  count; also the symmetries of the drawing on the sphere): n = 1 `2 (1 rotation, 1 mirrored)`,
  n = 2 `4 (2 rotations, 2 mirrored)`, n = 3 `12 (6 rotations, 6 mirrored)`.
- One rotation (and some mirrored): `2 (1 rotation, 1 mirrored)`, singular "rotation".
- Shown for drawable systems only, after "lex-min labeling", as the other labeling rows (a
  non-drawable system shows only its obstruction).
- Known values (tests): C_n `2n (n rotations, n mirrored)` for n = 4..24; T_4 = C_4 relabeled;
  T_n `2 (2 rotations)` for n >= 5 (i -> n-1-i, T_n is not its own mirror image); K_4 with one
  crossing 8, without 24 (the tetrahedron); brute force over all n! relabelings for all drawings of
  K_4..K_6, T_4..T_7 and random pre-rotation systems. The larger bundled examples are all `1`, except
  n8-unlucky, n10-unlucky, n8-HC-not-extendable-2n-3 and n5-not-convex-1 `2 (1 rotation, 1 mirrored)`,
  n5-not-convex-2 `2 (2 rotations)`, n6-not-hconvex `4 (2 rotations, 2 mirrored)`.
- Aligned with ArrView and PoCoView (cross-app review): label case as the neighbouring rows ("symmetries"),
  the (i) as one sentence "The ... that map ... to itself (rotations) or to its mirror image
  (mirrored).", the in-app "check needed" tag in the row, (i) test tag `info-symmetries`.
- Code: `Symmetries`, `RotationSystem.symmetries()` in `core/Properties.kt`, `SymmetriesTest`,
  `AppUiTest.symmetriesRow`; row and (i) text `SYMMETRIES_INFO` in `ui/Widgets.kt`, one Help paragraph.

## 2026-12-08: Example links

### Request (Manfred, uniform for ArrView, PoCoView, RotSysView, ksat-chess)

"wenn example geöffnet wird ... so nen code oben in der url, bzw auch damit man über nen vorgegebenen
code direkt zum beispiel kommt bzw sonst dialog wenn nicht vorhanden ... für alle einheitlich". Later:
"dass eine example datei mehrere beinhalten kann, bzw dass familien auch konstruiert werden, da machst
dann sowas wie example=family&parameter=value ... bzw bei den dateien mit mehreren examples (fest) sowas
wie &number=xy".

### Spec (the shared one of the four apps)

- Web only: `?example=<name>` (the bundled example's `"name"`), `&number=<k>` for member k (1-based, as
  in the toolbar's "k / m") of a set of several; generated families `?example=<family id>&<param>=<value>`.
- Loading an example (Examples dialog) or stepping with < > writes the link with `history.replaceState`
  (no reload, no history entry; path, hash and other parameters stay).
- A link at start opens that example instead of the start example; a bad `number` (or family parameter)
  opens member 1 (the default) with a short note; an unknown name: note "Example not found: <name>" and
  the Examples dialog.
- Anything that is no example (file, import, edits that change the rotation system) removes the link;
  the start example leaves the address clean.
- Bundled names and family ids share one namespace and must not collide (test).

### Decisions (RotSysView)

- Families: `?example=perfect-convex&n=7`, `?example=perfect-twisted&n=9` (the ids `ExampleFamily.id`,
  the parameter `n` as the dialog's "n:"); default n = 6 as in the dialog; one member, so no `number`.
  The loaded name `perfect-convex-n7` is not a link.
- Edits that remove the link: flips, Apply in Encoding, Relabel (all change the rotation system). The
  link is derived from the state: shown member unmodified, so undoing back to the example (or flipping
  back) brings the link back; Make outer face and settings keep it. A member edited earlier and stepped
  to again has no link.
- A list loaded under a filter ("n6-all (h-convex)") has no link: its "k / m" numbers are not the
  file's, and the spec has no filter parameter.
- A link opens as the start: no undo step back to the start example.
- Unknown name: the start example stays and the address loses the bad `example` (it names what is shown).
- The address bar keys `example`, `number`, `n` belong to the link; other parameters stay untouched.
- Notes (cross-app alignment 2026-12-08, same in ArrView, PoCoView, RotSysView, ksat-chess): in the
  toolbar status "<name> has no number <k>, showing number 1", "<family>: no n = <v>, showing n = 6";
  "Example not found: <name>" as a line at the top of the Examples dialog (`examples-notice`), since the
  full-size dialog covers the status line; it goes when the dialog closes. An empty `example=` is no link.
- Code: `ui/ExampleUrl.kt` (parse/format, `AddressBar` seam: `location.search` + `replaceState` on
  JS, none on the JVM), `AppState.exampleUrl` / `openExampleUrl`, `App(addressBar = ...)`.

## 2026-12-08: No "Widgets" label in the toolbar

- Manfred: "lösch das 'widgets' oben aus der leiste, das interessiert keinen". The label before the
  widget chips is gone; the chips stay.

## 2026-12-07: Cross-app pass, coordinator decisions

- Number fields in PoCoView's look: inline "label:" (Max. widgets, Max. iterations, eps, family "n:"
  instead of "n ="), round 40 dp −/+ buttons; behavior unchanged.
- Style options named by their look: "Edge colors" (pyrslib draw2) and "Vertex colors" (rotsys-sat
  rotsys_draw); the tool names only behind the new Style (i).
- Group "Obstructions to h-convexity" (plural, as "Obstructions to convexity").
- Help > Further reading: "name: description", only the name is the link (`ReadingLine`).
- A wrapped title (phones) keeps its "check needed" tag and (i) right after its text: `TightText` (in `Info.kt`) is only as wide as its longest line; used in the Examples tree headers and leaves of all five apps.
- Review fix: name and tags in `NameAndTags` (Info.kt): both at natural width when they fit, otherwise the tags get at most 40 % and the name the rest; nothing wraps that fits, neither is squeezed into a column.
- Review fix: no tool names left in visible labels or Help text: color scheme "Ipe", planarization "SAT" / "search"; Help, Layout (i) and guide speak of Edge colors / Vertex colors; the tools are named in the Layout and Style (i).

## 2026-12-07: Final cross-app pass

### Request (coordinator, final cross-app pass over the five apps)

Make PoCoView, ArrView, RotSysView, ksat-chess and ktoy look and behave the same (shared UI conventions).
Decided by the coordinator: "…" on every menu entry that opens a dialog; ArrView's database groups under
a "Database" node (as PoCoView's); one info box look, with enough contrast on the dialog background;
the shared CheckNeeded tag where open items are shown.

### Done

- Menu entries that open a dialog end in "…" (U+2026): menus, Help, user guide, tests.
- Info box (`InfoBox` in `ui/Info.kt`, the reference): a 1 dp outlineVariant border around the
  surfaceVariant box, which hardly showed on the dialog background (#E6E6E6 on #EDEDED). The group
  (i) in the Examples tree uses the same `InfoBox`. No dark theme exists.
- Widget headers close with the drawn cross (as the notice bar and PoCoView's, ArrView's), not a text "x".
- Examples: no Database node; only one group of all drawings ("All drawings of small K_n"), so no extra level.

## 2026-12-06: Decisions on the open points, welcome notice, check needed

Decisions (Manfred, and the coordinator for points 3 to 7):
1. Convexity filters: convex and h-convex only.
2. All example files stay; the ones not in a paper (n11-noT5-HC-plus-star, the 75 / 92 empty-triangle
   files, n20-hconvex-no-C6) get a one-line description from their computed properties only, and
   their labels say only n (the file names' claims are gone from the visible text).
3. The database/website links (OEIS A276110, Lidický's data, rotsys-sat on GitHub) are back on their
   sets as of the 2026-11-26 spec, behind the "i" under their own titles ("OEIS ...", "Data: ..."); a
   paper reads "Found in: ...". Help > Further reading stays. (`scripts/probe/restore_data_links.py`)
4. The N_gt / N_s / N_hcv bounds moved from the visible descriptions to a `"note"` behind the "i"
   (only those four descriptions changed; the others are as before).
5. Welcome is now a notice bar (ksat-chess's NoticeBar ported: AnnotatedString text, drawn close,
   buttons below the text on narrow screens) with the links "Feedback" (mail) and "Source" (the repo),
   pref key `welcome` unchanged. The sets notice uses the same bar. Error stays a dialog.
6. Heading "Without C_k or T_k" is now "Avoiding C_k and T_k" (check needed): every example avoids a
   C_k and a T_k (chosen with a reviewer; "or" read as "at least one").
7. Filtering inside a loaded set: not now.
- UI convention 7: `ui/CheckNeeded.kt` (small amber "check needed" tag, a click says "Not yet reviewed
  by the author"), `"checkNeeded": true` in index.json groups and example files, doc/CHECK_NEEDED.md.
  Marked only what is still open (Manfred looked over the rest): the heading of 6 and the four
  descriptions of 2. `AppUiTest.checkNeededMarksTheOpenItems`, `ExamplesTest.groupsByProperty`.

## 2026-12-05: Examples by property, tags and filter

Requests (Manfred via the coordinator): group the examples by the property they show or obstruct,
never by paper or source ("SAT framework examples" must go); the SAT-paper examples are mainly
obstructions, so "Obstructions to <property>" in the papers' terminology; every example lists its
properties compactly and the user can filter by property; the source only as "found in ..." behind
the "i". Binding: the coordinator's UI_CONVENTIONS.md (2026-12-05).

Decisions:
- Groups (headings checked against arXiv 2504.02650 and 2305.09432 by a research subagent):
  All drawings of small K_n; Obstructions to convexity (Pi5,2oc, Pi5,1oc = T_5); Obstruction to
  h-convexity (Pi6oh); h-convex, every edge crossed; h-convex, no 4-crossing family; Without C_k or
  T_k; Empty triangles (incl. the unlucky drawings); Plane Hamiltonian cycles. Families first.
  2504.02650 Sec. 5.5 identifies Pi5,1oc with T_5, so the 3-crossing obstruction is Pi5,2oc (the
  earlier SPEC suspected the two names were swapped). "Obstruction" is the papers' word only for
  the convexity configurations; the other groups are named by the property they witness.
- No supergroups any more (index.json is a flat "groups" list with an "info" sentence per group,
  shown behind the header's "i": the former group descriptions, so Harborth's and Rafla's
  conjectures, crossing families etc. are not lost).
- Labels are readable: "n = 11", "n = 8, unlucky", "Pi6oh", ...; a list reads "n = 6, 102 rotation
  systems". The selected entry shows its description; papers ("Found in: ...") and "Data: ..."
  behind the "i".
- Properties: the positive ones the app computes (convex, h-convex, generalized twisted,
  crossing-maximal), stored per single-system file ("properties") and per family, checked by
  ExamplesTest, so tags and filter compute nothing. Obstructions are not tagged "not convex"; they
  are in their group. Filter "Show only:" (chips, AND) hides entries without the properties; a list
  (the all-drawings sets) stays and Load keeps its matching members (computed on Load, e.g.
  "n6-all (h-convex)").
- Review fixes: the "i" stays visible next to long headers; the intro says a drawable rotation
  system determines the drawing; Properties rows drawable, crossing-maximal, natural and lex-min
  labeling and the Classes heading have an "i" with the definition (Classes with "Found in" the SAT
  paper); Help > Visualization keeps the Tutte weight rule and what routing does; Formats keeps the
  provenance parentheticals; Undo/Redo close the sets notice; the notice's x is drawn (the U+2715
  glyph is missing in the web font); the sets notice is shorter.
- Second review: the intro says a drawable rotation system determines which edges cross and
  RotSysView draws one drawing with it (weak isomorphism, not "the" drawing); a filter chip clears an
  invalid member number (else Load stayed off); the three files "not in the paper" no longer say
  "Found in" that paper (n15/n22 -aecsub, n20-hconvex-no-C6); Pi5,1oc listed before Pi5,2oc; under a
  filter a list reads "n = 6, the matching ones"; the filtered Load runs in the background with a
  status note (n7-all: about 1.7 s on the JVM, 139 convex, 126 h-convex, 9 generalized twisted, 115
  crossing-maximal of 11556), yielding every 64 members for the web.
- Open for Manfred (from the review): the N_gt / N_s / N_hcv bounds stay in the visible descriptions;
  n11-noT5-HC-plus-star and the 75 / 92 empty-triangle files are "not in a paper" and their point is
  not stated; n20-hconvex-no-C6 is implied by n21; "Without C_k or T_k" for drawings avoiding both
  (all decided 2026-12-06).
- Open points of this entry are decided in the next one (2026-12-06).

## 2026-12-05: Less text, no pointless dialogs, examples by name

Request (Manfred's UX feedback for PoCoView/ArrView, applied here via the coordinator):
1. Examples: groups by name only, no subtitle lines; no nesting of a single node; what is there
   first, links to databases/websites not in Examples but in Help > Further reading (one line per
   link); the most basic family first.
2. Choosing a family/example or changing its n/member computes nothing; only Load generates.
3. Much less text in help/info/descriptions, no theory paragraphs.
4. Purely informational popups become a slim non-modal notice bar above the canvas with close (x)
   and "Don't show again" (stored); dialogs only for data loss or real decisions.
5. Every number input is the compact ktoy pattern (small label, −/+ buttons, low bordered field as
   high as the buttons, width of the longest value, local edit buffer, range checked).
6. Every dialog/panel/list shows the essentials first; expert information (background, sources,
   theory, paper links) behind one uniform circled "i" (`InfoRow`, look of ArrView's `Info.kt`; by the
   coordinator's UI_CONVENTIONS.md a click expands the text inline below, never a modal dialog).
7. UI conventions: a disabled menu entry says why in parentheses.

Decisions:
- Examples tree: Families (Perfect convex C_n first, then T_n) is the first top-level node (was
  inside SAT framework examples). Database has one group only, so "All drawings of small K_n" is
  shown at top level in its place; a group with one set (No large crossing family) is that set's
  leaf. Supergroup and group descriptions are gone from index.json and the model; the feedback box
  moved to the bottom. There is no "More examples" entry in RotSysView (nothing to move).
- Links: interpretation of "databases/websites": OEIS A276110, Lidický's data page and the
  rotsys-sat examples on GitHub left the set files and are now Help > Further reading. Papers stay
  as the sources of the sets (spec 2026-11-26) but behind the "i" of the selected set, together with
  its description and the "Data: ..." line. Visible: "n = .., k rotation systems" and the member chooser.
- Trivial set descriptions ("All 2 drawings of K_4.") became "Up to relabeling and mirroring.";
  the -aecsub ones were shortened. Done by `scripts/probe/trim_example_texts.py` (one-off).
- Nothing was computed on selection before either; regression test
  `AppUiTest.choosingInTheExamplesComputesNothing` (counters `ExampleFamily.generations`,
  `ExampleSet.decodedCount`; Load decodes/generates exactly the chosen one).
- Dialog audit: the "N rotation systems loaded" dialog is now the notice bar (ArrView's NoticeBar
  look; ArrView's is not committed yet, its text pattern is used). Loading a single system clears a
  stale notice. Kept as dialogs: Save changes? (data loss), Error (a failed action), Save file
  (format choice), Import/Export/Examples/Help/About (opened on purpose), Welcome (kept as in
  ArrView/PoCoView, with its Examples button; text cut to two sentences).
- Help: General/Visualization/Widgets/Formats cut to what a user needs; the flip definition, the
  Layout note and the convexity source moved behind "i" buttons (Flips widget, Settings > Layout,
  Properties > Classes); Import shows one line and its formats behind an "i".
- Disabled menu entries: "Export SVG... (no drawing)", "Undo (nothing to undo)", "Redo (nothing to redo)".
- Sources behind the "i" read "Found in: <authors>: <title>".
- Number inputs: CompactNumberField already was the ktoy port (family n, member, Max. iterations,
  eps); Max. widgets (was a label with text −/+) uses it now too, range 1..5.

## 2026-11-30: No Greek letters, American spelling, parentheses by judgment

Request (Manfred, via pocoview-06, for all apps): no Greek symbols in the UI, write the word (the
obstructions are now Pi4o, Pi5,1o, Pi5,2o, Pi6oh); American spelling everywhere (color, center,
labeling, canceled, neighbor, gray), also in identifiers and docs. Parentheses are not banned: a
sentence often explains better, but parentheses are fine where they fit. No test for them.

## 2026-11-30: About layout of all apps

Request (Manfred, via pocoview-06, the same in ktoy, PoCoView, ArrView): About top to bottom: title,
one sentence saying it is a Kotlin app, "The code is open source (MIT): github.com/manfredscheucher/RotSysView"
(the link inline, opened safely on desktop), "Related links" (the web app, rotsys-sat, OEIS A276110),
Literature, the buttons Terms & privacy (web), Version information, License texts, and the yellow
feedback box last. `AppUiTest.aboutLayoutAsInAllApps` checks the order.

## 2026-11-30: Version information collapsed

Request (Manfred, via pocoview-06, as in ktoy, PoCoView, ArrView): the commit/build line in About is a
TextButton "Version information" / "Hide version information", collapsed, between Terms & privacy and
License texts; open, the lines "Commit: <sha>", "Committed: <date>", "Built: <date>".

## 2026-11-26: Sources on the examples

Request (Manfred): sources belong to the examples, not to the groups (in ArrView the newest maximal
triangles sets are new data, not on the old website); several sources per example are fine; the
complete lists may name Lidický's data as a source with the side remark that it counts mirror images
separately; in the opened example the description and parameters come first, the sources last ("auch
bei pocoview bitte": forwarded to the PoCoView session).
- `index.json` has no links; every set file has `"links"`. All drawings: Bergold and Scheucher,
  Aichholzer et al., OEIS A276110, Lidický's data (mirror images counted separately). n8-unlucky also
  Aichholzer et al. (Fig. 7, the only K_8 without a lucky vertex). Files without a paper link the
  rotsys-sat examples on GitHub.

## 2026-11-24: Database from rotsys-sat, history squashed

Request (Manfred): n5-all showed 6 drawings, the paper and OEIS A276110 count 5 (mirror images are
not counted twice); the data should come from his own tools, not from lidicky.name. Decisions
(AskUserQuestion): enumerate with rotsys-sat `rotsys.py n -a -lex` (lexicographic minima up to
relabeling and mirroring), cite the paper and A276110 as the source (not the tool), and squash the
RotSysView history into one initial commit.
- n4..n7-all: 2, 5, 102, 11556 drawings, the A276110 values. Lidický's data, the Hill paper and
  its link are gone; About links A276110. Lidický's line format stays readable (Open, Import): Manfred first asked to remove it, then "lass drin".
- Manfred: cite Aichholzer, Hackl, Pilz, Ramos, Sacristán, Vogtenhuber, "Empty triangles in good
  drawings of the complete graph" (Graphs and Combinatorics 2015) by its Springer link (not open
  access, the draft is ~/github/research/empty_triangles_GC.pdf). Its table has #RS 2, 5, 102,
  11556, 5370725 for n = 4..8; it is the paper of the All drawings group and replaces the arXiv
  link at Empty triangles (lucky vertices, Section 3).
- Monospace only for code (Manfred, via the peer sessions): the license texts in About use
  bodySmall. Still mono, as data or code: the lex-min JSON line, the Encoding and Export/Import text
  fields, the Import format examples, the number fields.
- Examples as ArrView and PoCoView (Manfred: "machn wie arrview und pocoview mit json"):
  `composeApp/examples/index.json` plus one JSON file per set (metadata and `"rotation_systems"`),
  ArrView's `core/Examples.kt` ported; the old copies (`all/*.txt`, `rotsys-sat/`) are gone. Ids:
  supergroups `database`, `sat-framework`; groups `all`, `convexity`, `all-edges-crossed`,
  `crossing-families`, `avoiding`, `empty-triangles`, `plane-hc`. Labels are the set names for now.
- Terms & privacy in About is collapsed like the license texts (Manfred): a TextButton "Terms & privacy" /
  "Hide terms & privacy" at the heading's place; open, the Privacy and Terms parts follow.
- gh-pages was squashed once to a single commit (Manfred, via the peer sessions; only RotSysView,
  only this once). deployPages.sh is unchanged and adds a commit per deploy.
- Texts without parentheses (Manfred): the intro defines a simple drawing in its own sentence,
  the Welcome hint "To flip, click a light yellow face." is a sentence of its own.

## 2026-11-24: GitHub page, no Google Fonts

Request (Manfred): prepare the GitHub page, checked with the ArrView and PoCoView sessions; the web
apps must not load fonts from fonts.gstatic.com (via turingmachine-ef and pocoview-06).
- Page as ArrView and PoCoView: deployPages.sh (local gh-pages commit, Manfred pushes), README link,
  DEVELOPMENT.md section; nothing more (no meta tags, no web user guide).
- Compose 1.12.1 downloads Noto fallback fonts from fonts.gstatic.com for glyphs the bundled fonts lack.
  RotSysView's own texts never need it; typed emoji, CJK, Korean or Hebrew (e.g. in Import) do. The
  downloader is internal, so index.html has `<meta http-equiv="Content-Security-Policy"
  content="connect-src 'self'">` (the same line in all three apps): the browser blocks the request
  before it leaves, such glyphs show as boxes and the console logs the failed download.

## 2026-11-24: Examples in supergroups

Request (Manfred, via the coordinator, the same for ArrView and PoCoView): group the examples in
supergroups with groups inside: "Database" (the complete lists n = 4..7), then "SAT framework examples"
(the topic groups from rotsys-sat). Same terms and dialog behavior in all three apps.

Decisions:
- Data model: `ExampleSupergroup` (title, description, papers) in display order; every `ExampleGroup`
  has its supergroup. `Examples.groupsIn(sg)`, `Examples.familiesIn(sg)`; `inGroup` still sorts by n.
- Database: one group, All drawings of small K_n (paper link of Balogh, Lidický, Salazar stays on the
  group). Description "Complete lists for small n.", no links.
- SAT framework examples: description "From the SAT framework rotsys-sat and its papers.", links to
  both SAT papers (arXiv:2504.02650, arXiv:2305.09432; abs pages). Groups: Families (C_n, T_n, generated
  by rotsys.py), Not convex or not h-convex (rotsys.py patterns), Every edge crossed, No large crossing
  family, Avoiding C_k and T_k, Empty triangles, Plane Hamiltonian cycles. Each group keeps its own
  paper link and the sourced descriptions. Interpretation: Families and the convexity patterns were
  not named in the request; they come from rotsys-sat's rotsys.py, so they go here (no third
  supergroup).
- Dialog: a supergroup header looks like a group header (drawn arrow, SemiBold) with the larger
  titleLarge font, at depth 0; groups at depth 1, sets at depth 2. An open supergroup starts with its
  description and links. Everything starts collapsed; the state is kept while the app runs. Collapsing
  a supergroup or group that holds the selection (set or family) clears it (as ArrView).
- Start stays n6-all (`Examples.start`). `doc/img/examples.png` is RenderTest's
  `dialog-examples-tree.png` (both supergroups open).

Aligned with ArrView/RotSysView/PoCoView: an open group no longer repeats a paper link its supergroup
already shows (the SAT framework groups now show only their description; All drawings of small K_n
keeps its Hill paper). Later (with pca-a5): a group hides its links only when they equal the
supergroup's links exactly. SAT framework examples links two papers, so each of its groups shows its
own again (the set descriptions cite sections of it). Tree keys as ArrView's and PoCoView's: "SG/<supergroup>",
"G/<supergroup>/<group>", the families "G/<supergroup>/families"; links are compared by URL. Everything else already matched (titleLarge supergroup headers, bodyLarge
group headers without counts, 16 dp per level, collapse rules); `doc/img/examples.png` is unchanged.

## 2026-11-21: User manual and GUI walkthrough

Request (Manfred via pocoview-06, as in ArrView and PoCoView): a user manual `doc/USER_GUIDE.md`, go
through every GUI feature, list what looks broken or inconsistent and fix it.

Fixed:
- Links to https://scheucher.dev/RotSysView/ (README, deploy script); About links the web app and asks
  "Interesting rotation systems, ideas or general feedback?" (was "early development").
- Examples: the sets of each group by n; group "Not convex or not h-convex".
- Start: the whole set n6-all at #1 (as Examples > Load), with `<` `>`.
- Settings: Max. widgets (PoCoView's row); a third widget closes the least recently clicked one (was the
  first opened); Style and Planarization full width; Vertex numbers and eps remembered; Reset also
  resets the outer face and fits, as a style change does.
- Canvas: a "!" in a corner for the outer face (ArrView's); the "edge ab" label is cleared on a change.
- draw2's search stops when its drawing is no longer needed.
- Open file: `.json0` too; desktop filter "Rotation systems" (was "Arrangements").
- Messages "Applied the rotations" / "Cannot apply the JSON"; the routing timeout no longer points to
  doc/SPEC.md or SAT.
- Help: enum_all_flips; the planarizations need not give the same drawing; Widgets lists all Settings.

Later the same day (Manfred):
- Edge names with a separator, for every n: `{a,b}`, crossings `{a,b}×{c,d}` (was `ab`, unreadable from
  n = 11: "1011").
- Non-drawable systems (Manfred: "decide sensibly with a reviewer"): no flips (no drawing, so no
  triangles); the Flips widget says "Not drawable.", as Crossings and Properties ("flips -").
- Colors: Standard (12) and Ipe (17) switch to rainbow when there are more items than colors
  (draw2 colors edges, so Standard is rainbow from K_6 on; Ipe from n = 18).
- Descriptions of Empty triangles and Plane Hamiltonian cycles (Manfred: "lucky" is from a paper, look
  it up): from Bergold, Felsner, Reddy, Scheucher, arXiv:2305.09432 (Sections 4.1, 4.3) and Aichholzer
  et al., arXiv:1306.5081 (lucky vertices). n11/n12 h-convex and n11-noT5 are in no paper: only what
  the file name says.
- Sets notice after loading several rotation systems (ArrView's), with "Don't show again".
- Via pocoview-06 (as in ArrView and PoCoView): desktop Save asks "<name> already exists. Replace it?"
  (No: back to the chooser), for every save and export; menu items that open a dialog end in "..."
  (Export SVG..., the Help pages, About RotSysView...).

Open (Manfred decides): see the end of the 2026-11-21 report (SAT/draw2 time
budget, non-drawable flips, colors repeating for large n, descriptions of Empty triangles and Plane
Hamiltonian cycles, marking examples that time out, sets notice).

## 2026-11-21: Examples by property, families C_n / T_n, shortcuts, line width

### Requests (Manfred)

- "die examples bitte feiner strukturieren ... glieder bitte nach properties, was sie
  veranschaulichen und was das interessante is ... is ja nicht wesentlich wo's her kommt, auch wenn
  man das erwähnen sollte"
- "bei twisted und convex kannst auch family machn bzw generator ... convex = identity in jeder
  zeile, twisted is mitten drin umgedreht"; "wie bei horton sets also parameter n" (PoCoView).
- "die obstructions zu rotation systems sind irrelevant für die website. das sind ja eben genau die
  sachn die KEINE drawings sind"
- "line width 5 px default" (ArrView should have 5 too; PoCoView's lines stay as they are).
- "shortcuts vlt bei allen? ctrl+z undo und so standard zeugs? ctrl s speichern" (all apps: RotSysView,
  ArrView, PoCoView, ksat-chess, ksat-extra).

### Decisions

- Examples dialog as ArrView's: top-level groups by what they show, each with a one-line description
  and the paper; the source stays in each set's "Data:" line. Groups: All drawings of small K_n; Not
  convex, not h-convex; Every edge crossed; No large crossing family; Avoiding C_k and T_k; Empty
  triangles; Plane Hamiltonian cycles. The groups "Examples of the SAT paper" and "Singletons" are gone.
- "Families" node first (as PoCoView's): perfect convex C_n and perfect twisted T_n with an n field,
  generated by rotsys.py's `perfect_convex` / `perfect_twisted` (exactly Manfred's description).
  n = 4..20 for C_n, 4..18 for T_n: T_20 does not route within the 15 s budget in the browser (it does on
  the JVM), C_20 and T_18 draw in a few seconds (checked in headless Chrome). Default n = 6.
- The not-drawable examples (Π4o, Π5,1o, Π5,2o) are removed; the convex / h-convex patterns stay
  (they are drawings). Typed-in non-drawable systems still show their obstruction.
- Line width default 5 px (was 3).
- Shortcuts: Ctrl+O open file, Ctrl+S save file (new; also while a text field has focus, so the
  browser does not open or save the page; checked in Chrome: `defaultPrevented`), Ctrl+Z,
  Ctrl+Shift+Z, Ctrl+Y (existed). Cmd works like Ctrl. Menus show the keys. The other apps: memos
  sent 2026-11-21 to pocoview-06 (ArrView, PoCoView, and ArrView's line width 4 -> 5) and
  sat-chess-kotlin-5e (ksat-chess, ksat-extra playground); Claude changed none of those repos.
- Web: Compose does not prevent the browser's default for keys from a focused text field, so
  jsMain `main.kt` prevents Ctrl/Cmd+O/S on `window` in the bubble phase (pocoview-06's fix, PoCoView
  a7eb90c, taken over verbatim). Checked in headless Chrome: Ctrl+S and Cmd+S in the Encoding field
  open the app's Save dialog with `defaultPrevented`. Inside a dialog (Import, Examples) the browser's
  action is prevented too, but the app's may not run. On macOS Ctrl+O in a text field inserts a line
  break (system binding); Cmd+O works.

## 2026-11-20: Examples of the SAT paper and the obstructions

### Request (Manfred)

"hast du beispiele? in den andren repos sollten paar beispiele gewesen sein bzw im paper"

### Decisions

- All 25 files of rotsys-sat `examples/` are bundled verbatim (`composeApp/examples/rotsys-sat/`),
  group "Examples of the SAT paper". Descriptions only say what the paper states (Sections 5.3 to
  5.5, checked by reading arXiv:2504.02650); files the paper does not mention say "not in the paper"
  (empty_triangles, plane_HC, n20_hconvex_noC6, the `_sub` files; the paper says n = 22 timed out).
- Group "Obstructions": Π4o, Π5,1o, Π5,2o (not drawable), the two K5 forbidden by `--convex`, and
  Π6oh (`--hconvex`), from the patterns of rotsys.py.
- `ExamplesTest` checks the claims that can be computed: every `hc_aec` drawing (n = 11..21) is
  h-convex with every edge crossed; n12_GT_noT8 is generalized twisted; the obstructions are what
  they say. The C_k / T_k claims (Ramsey numbers) are not checked.
- The convex patterns were labeled Π5,1oc / Π5,2oc by Claude, probably swapped (the paper: Π5,1oc
  is T5); now named after rotsys.py's comments ("obstruction with 3 crossings", "T5").

### Routing for large n

- First version had two flaws: a cap of 64 routes per edge (could cut off the right route: not
  exact) and a free start for the first edge of a new vertex (many routes). Now: the first edge of a
  new vertex is routed from its other end (fixed start, the new vertex goes where it ends); the
  crossing side is enforced (rotsys-sat `dcross`; the convention is fixed by a test, the other one
  fails); routes are generated lazily; "fail first" (always the edge with the fewest routes next,
  one route = forced); backtracking over all vertices (drawings with the same rotation system differ
  by triangle flips (Gioan), not every drawing of K_k extends).
- Result: all of n <= 7 and 20 of the 25 SAT examples (up to n = 23, 4321 crossings) in under 2 s.
  n16_hc_aec, n20_hc_aec, n20_hconvex_noC6, n21_hconvex_noC6, n22_hc_aec_sub still backtrack too
  long; the app gives up after 15 s with a note. **TODO**: e.g. try triangle flips of the partial
  drawing when a vertex cannot be inserted, or SAT with the rotations fixed.
- Pattern search (convex, h-convex, ...) checks each part of the labeling as soon as it is
  assigned (same result, h-convex of K_21 in well under a second).

## 2026-11-19/20: First version

### Request (Manfred)

- A website like ArrView and PoCoView for rotation systems of complete graphs: visualize them "wie
  im draw programm" (pyrslib `sage_scripts/`), show the encodings (the rotation system is the
  sequence; compare small lambda in PoCoView), flips under their special conditions ("weiß auch gar
  nicht ob flip graph connected ist"), interactive local changes, settings and widget layout as in
  ArrView. GitHub page.
- Sources: [Bergold, Scheucher, arXiv:2504.02650](https://arxiv.org/abs/2504.02650) (definitions and
  axioms), [arXiv:2403.12898](https://arxiv.org/abs/2403.12898), JGAA article 2999.
- Later (TODO, not now): move rotsys-sat and a Rust port of pyrslib (`rusty-rotationsystems`) to
  `~/github`.
- "Erste Version wird eh nicht perfekt, zieh durch." Do not improvise on the algorithms; ask first.

### Decisions (asked and answered)

- Drawing style: both sage programs, default pyrslib `draw2.sage` (Settings, Style). The other is
  rotsys-sat `rotsys_draw.sage`.
- Planarization: Manfred first said "machs wie in draw2", then SAT (rotsys_draw) when draw2 was too
  slow. Measured (2026-11-20): draw2 literally does not finish many K_6 in 3 s; the SAT encoding of
  rotsys_draw takes 12 to more than 20 s with the native CaDiCaL on K_6 (so it is the encoding, not the
  Kotlin port); draw1's ideas (fewest crossings first, prefix test) leave 7 of 165 K_6 unfinished
  after 5 s. All three test planarity only and check the rotations afterwards. Manfred agreed to
  Claude's proposal, **routing**: insert the edges one by one into the plane map, leaving and entering
  the vertices where the rotations say, crossing exactly the required edges once, with backtracking.
  All 165 K_6 in 0.3 s, a sample of 230 K_7 in 0.6 s. SAT and draw2 stay as options (Settings,
  Planarization). Tutte, B-splines and the outer face are those of the scripts.
- Flips: pyrslib's `enum_all_flips` literally (a, b, c with c right after b around a and a right
  after c around b; swap in the rotations of a and b). Only flips whose result is drawable are
  offered, with the full test (Π4o, Π5,1o, Π5,2o), not only "type I" as in `enum_flips.py`.

### Literal ports and where they deviate

- Crossings: rotsys-sat `does_ab_cross_cd`; pyrslib's `enumerate_crossing_pairs` (lex-min of each
  K4) is ported too and used by the draw2 search. A test checks both agree on all drawings, n <= 6.
- Obstructions and classes: the patterns of rotsys-sat `rotsys.py` (`--valid4tuples`,
  `--valid5tuples`, `--convex`, `--hconvex`, `--gtwisted`, `forbid_subrs` semantics incl. mirror).
  `--gtwisted` forbids the K6 pattern only for n == 6, as in the script.
- draw2.sage refers to `forbidden_pairs`, whose computation is commented out (the script would stop
  with a NameError). Here that list is empty.
- Tutte: ArrView's `IteratedTutte` with the pyrslib / rotsys-sat weights: start `1e-6`, then
  `w + 0.01 (|uv|^2 - w) + j A(f)` for both faces (convex hull area, outer face included), stop when
  the normalized weights change by less than `1e-10`; 100 iterations (draw2) or 20 (rotsys_draw).
- Curves: `graph_2_ipe` control points per edge (`xl, v, xr`); Ipe reads `p0 m p1 ... pk c` with
  more than three points as a spline. Read here as an open uniform cubic B-spline with the end points
  tripled (starts at a, ends at b). **Claude's reading, to confirm.**
- Outer face: draw2 the first face with the fewest crossing vertices; rotsys_draw a face of vertices
  only, else the last largest. Sage's face order is not reproduced (first in our order).
- Orientation: if the embedding comes out mirrored, x is negated so the drawing shows the rotations
  counterclockwise (a test checks every vertex).
- Colors: draw2 colors edges (sage `color_by_label`, here the rainbow over the edges);
  rotsys_draw colors vertices with `IPE_COLORS` (edge ab solid in a's color, dashed in b's).

### Claude's choices (to confirm)

- Vertices are numbered from 0 (as pyrslib and rotsys-sat), also in the GUI.
- Examples: all drawings of K_n for n = 4..7 from Lidický's data (`rotsys_upto7_unlabeled.txt`, mirror
  images counted separately: 2, 6, 165, 22730), perfect convex and twisted C_n, T_n for n = 5..9.
- Clicking a light yellow face flips: a flip touches the faces at its corners at a (between b, c) and
  at b (between c, a).
- Non-drawable systems can be loaded (Import, Encoding); they are shown with the obstruction they
  contain, without a drawing.

### Open / TODO

- Outer face: pocoview-06 relayed (2026-11-20) that Manfred wants ArrView's outer face rule (most
  symmetries, then largest) in RotSysView too. That differs from draw2 / rotsys_draw; ask Manfred
  which applies.
- SAT and draw2 run on the UI thread on the web (they block); a web worker would help.
- c-monotone classes (need the two extra vertices of rotsys-sat), the flip graph (components,
  connectivity), sets notice and (i) popovers as in ArrView, UI click tests, screenshot tests.
- Move rotsys-sat and the Rust port to `~/github` (Manfred: later).
