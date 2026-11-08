# Hydra 0.7.4 / 0.7.5 checks

`HydraRulesCheck.java` runs without Minecraft. Compile it with the production
`HydraTree.java` and `HydraLayout.java`, then pass `golden-half-phase.tsv.gz` as its argument.
The golden fixture is 30 seeded head-only games derived from the delivered
`outputs/20261108-hydra-game/engine.js`, containing 6,600 attack steps. It records
ordered HP/tree shapes and phase/cut counters, independent of node ID allocation.
`generate_half_phase_golden.cjs` applies only the latest H/2 neck + H/2 copy change
in memory; the HTML source and the original `golden.tsv.gz` remain intact.
Boundary, damage, data rejection, persistence and geometry checks supplement it.

`python tools/run_hydra_qa.py 26.3` (or `26.2`) builds the separate server probe
and launches a fresh localhost-only dedicated server. It refuses any non-fixture
world, tests actual native entity/damage/spawn/save paths, then stops its server.
It uses the exact packaged JAR under `build/releases/<current version>`.

`tools/run_hydra_client_qa.py` uses the hidden-window / no-mouse-capture QA
infrastructure and native screenshot API. It stages a new game directory, reads
normal installation libraries/mod files only, verifies unchanged hashes and tests
a real client-to-server head attack. The 26.3/26.2 seven-scene run includes both
animation states and 200 heads. No test helper is included in production JARs.

Results and known coverage limits are in `docs/WORK-074.md`.

## 0.7.5 motion

Compile `HydraMotionCheck.java` with the four pure production classes
`HydraTree`, `HydraLayout`, `HydraMotion`, `HydraNeck`. It covers stable IDs,
source-position cloning, the sixty-tick phase freeze, four articulated links,
smooth bounded movement, r/2r/3r/4r settling, wire quantization and five seeded
random-cut runs. The latest user requirement prioritizes shell radius over
collision avoidance: overlapping heads are softly separated, never blocked.
Do not restore the superseded strict no-overlap / equal-chord assertions.

`tools/run_hydra_motion_client_qa.py` is the twelve-scene hidden native runner.
It captures actual splitting and phase-growth frames, plus front/back Veblen
petals and vanilla glass. This supersedes the old seven-scene visual runner for
the motion candidate. Both targets retain real client attack packet checks and
normal-installation file hashes. `audit_motion_package.py` compares 0.7.5 to
0.7.4 and requires all changes outside Hydra code to be version metadata or the
new constant entity texture. Details and limits: `docs/WORK-075.md`.

## 0.7.6 tracking, splitting and sonic

Include the fifth pure class `HydraAvoidance` when compiling the motion check.
Copies inherit source size, yaw, pitch and neck-curve seed; their first client
interpolation frame uses the displayed source pose. Motion version 2 carries
provenance; the version-1 reader remains for existing experimental saves.
The expanded suite checks whole-head vertical movement, collar avoidance and
legacy motion decoding. Four-section probes softly steer neck endpoints; they
never override the depth-shell constraint.

The native helper retains its historical Hydra075Runtime name but now captures
15 scenes, including identical-camera ground/elevated target fixtures and a
crowded inner shell with two longer branches. Server checks cover actual nearest
player height tracking, immediate full-size targets, strict <15m sonic range and
unchanged nonzero player velocity. Original damage/armor/phase/blast checks remain.
`audit_motion_package.py --base 0.7.5 --version 0.7.6` checks the four packaged deltas.
