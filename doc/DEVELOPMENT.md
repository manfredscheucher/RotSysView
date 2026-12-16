# Development

## Run and test

```
./scripts/runWeb.sh       # browser with hot reload, http://localhost:8612/
./scripts/runJVM.sh       # desktop app
./scripts/test.sh         # unit tests (JVM)
./scripts/buildWeb.sh     # static site in composeApp/build/dist/js/productionExecutable/
./scripts/deployPages.sh  # commits the site to gh-pages (no push)
```

Targeted: `./gradlew :composeApp:jvmTest --tests 'org.bytefred.rotsysview.core.CoreTest'`.
`FullSweepTest` (routing on all 11556 drawings of K_7) runs only with `-PfullSweep`.

## Project layout

Single module `composeApp`, package `org.bytefred.rotsysview`; `core/` is pure Kotlin, `ui/` Compose.

| File | Content | From |
|---|---|---|
| `RotationSystem.kt` | rows, `sees`, crossings, lex-min, perfect C_n / T_n | pyrslib `RotationSystem.py`, rotsys-sat |
| `Properties.kt` | patterns (obstructions, convex, h-convex, gen. twisted), crossings, flips, symmetries | rotsys-sat `rotsys.py`, pyrslib `enum_flips.py` |
| `FaceRouting.kt` | planarization by routing (default) | new (see SPEC) |
| `SatPlanarization.kt` | planarization by SAT (CaDiCaL) | rotsys-sat `rotsys_draw.sage` |
| `Planarization.kt` | planarization by search, planarity test | pyrslib `draw2.sage` |
| `Tutte.kt` | iterated Tutte embedding | ArrView (keep in sync), weights of pyrslib |
| `Layout.kt` | outer face, B-splines, face polygons | `graph_2_ipe`, draw2 / rotsys_draw |
| `Sphere.kt` | sphere layout (spherical Tutte, certificate, curves) | ArrView's `core/Sphere.kt` (see SPEC 2026-12-16) |
| `Formats.kt`, `Examples.kt` | text formats, bundled examples | |

The UI is ported from ArrView (which took it from PoCoView). `Tutte.kt`, `Geometry.kt` and the UI
shell are shared in spirit with ArrView: changes there should be carried over (and a memo left in
the other repo's `doc/`).

## SAT solver

`cadical-kotlin` and `ksat-common` are submodules (only their `src/commonMain/kotlin` is compiled
in). Locally their `origin` points to `~/github/cadical-kotlin` and `~/github/ksat-common`.

## Example data

As ArrView and PoCoView: `composeApp/examples/` holds one JSON file per set, `index.json` lists them
in groups in display order, the Gradle task `generateExamples` embeds all of them into
`GeneratedExamples.kt`, and `core/Examples.kt` parses them at first use (members are decoded when
shown). `ExamplesTest` fails if a file is not in the index or the other way round.

`index.json`: `{"groups": [{"id", "title", "info"?, "files": [...]}]}`. Since 2026-12-05 the groups
are named by the property their examples show or obstruct, never by the source (RotSysView has no
supergroups any more, unlike PoCoView's schema); `"info"` is the one or two sentences behind the "i"
of the group header. Tree keys: `G/<group id>`, the generated families (`ExampleFamily`, C_n and T_n
for any n, first in the dialog) `Families`. Groups have no links; the papers are on the sets.

A file is the metadata, then the data, RotSysView's saved JSON format (Open reads it too):

```json
{
  "name": "n6-not-hconvex",
  "n": 6,
  "group": "Obstructions to h-convexity",
  "label": "Pi_{6}^{oh}",
  "description": "Convex, not h-convex.",
  "properties": ["convex"],
  "links": [{"title": "Investigating simple drawings of K_{n} using SAT", "authors": "Bergold, Scheucher", "year": 2025, "url": "https://arxiv.org/abs/2504.02650"}],
  "source": "rotsys-sat rotsys.py",
  "rotation_systems": [
    [[1,2,3,4,5],...]
  ]
}
```

`"properties"` (only in a file of one rotation system): its `ExampleProperty` labels (convex,
h-convex, generalized twisted, crossing-maximal), used by the dialog's filter without computing (no
tags in the tree since 2026-12-16); `ExamplesTest.storedPropertiesAreRight` checks them against the
computed ones. A list under a filter keeps its matching members on Load (`ExampleSet.membersWith`).
`"label"` (spec 2026-12-16, as ArrView): the paper's name where there is one, with sub- and
superscripts written `Pi_{5,1}^{oc}`, `C_{6}` (only the braced forms; `nameText` in `ui/NameText.kt`,
ArrView's, sets them; the plain text is "Pi5,1oc"), else `n = k` or `n = k, <what tells it apart>`
(`ExamplesTest.labelsAreAPapersNameOrNAndWhatTellsItApart`); group titles, group infos, descriptions
and paper titles use the same markup. `"description"`: one or two sentences behind the "i". `"links"`:
the literature, papers only, each `{"title", "authors", "year", "url"}` (the arXiv abs page, else the
DOI; "First et al." for more than three authors; ArrView's and PoCoView's schema), shown behind the
"i" under "Literature:" as "Authors year, Title" (`ExampleLink.citation`); `[]` for a set not in a
paper. `year` is always the year of the first arXiv version ("Submitted on <date> (v1)" on the abs
page), also when the paper appeared later in a journal; only a paper without an arXiv version gets its
publication year (listed in `doc/CHECK_NEEDED.md`). The same rule holds in ArrView and PoCoView
(Manfred, 2026-12-16; the checked pairs are in `doc/SPEC.md`). No data source or "Found in:" line is shown; `"source"` stays for provenance. Databases and
websites are in Help > Further reading. The files were converted by
`scripts/probe/ConvertExamplesProbe.kt`, then edited by `scripts/probe/trim_example_texts.py` and
`scripts/probe/regroup_examples.py` (one-offs).

Provenance:

| `composeApp/examples/` | Source |
|---|---|
| `all/n{4..7}-all.json` | rotsys-sat `sat/rotsys.py n -a -lex -r2f`: all drawings up to relabeling and mirroring, 2, 5, 102, 11556 (OEIS A276110; Aichholzer et al., Graphs and Combinatorics 2015, enumerated them up to n = 8) |
| `convexity/*` | the obstructions Pi of rotsys-sat `rotsys.py` (Bergold, Scheucher, arXiv:2504.02650) |
| other groups | rotsys-sat `examples/`, the file named in each `"source"` |

## Web check

As ArrView: build, serve `composeApp/build/dist/js/productionExecutable` on 8612, headless Chrome
with `--remote-debugging-port`, then `python3 scripts/probe/web_cdp.py 9333 <out> steps.json`; for touch (`touchhold`, `touchdrag`)
`scripts/probe/web_touch.py` (PoCoView's). Chrome needs `--use-angle=swiftshader
--enable-unsafe-swiftshader` for WebGL when headless.

## Deploy to GitHub Pages

```
./scripts/deployPages.sh
git push origin gh-pages
```

`deployPages.sh` builds the site, copies it into a worktree of the `gh-pages` branch (`.gh-pages/`,
created on first use) and commits it there. It does not push. The site is served from
https://scheucher.dev/RotSysView/ (one-time setup on github.com: Settings, Pages, deploy
from branch `gh-pages`, root).
