# Hydra 0.7.4 checks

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
