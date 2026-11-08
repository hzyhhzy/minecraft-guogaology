# 0.7.5 Hydra motion experiment

Branch `codex/0.7.5-hydra-motion`, parent `5bc05b7` (0.7.4).
Main remains `a9afba5`. No main merge, push or Release authorization.

## Final movement and appearance

The latest user instruction takes precedence over strict collision avoidance:
depth 1/2/3 heads settle at **r / 2r / 3r from the root attachment**; phase copies
can also have depth 4. Gentle tangential repulsion separates nearby heads without
changing their assigned radial shell or leaving invulnerable buds blocked. Head
overlap during splitting and occasional close motion is allowed. This supersedes
the earlier hard collision/tether prototype.

`r = max(4.8, 1 + sqrt(N * 2 * sqrt(3) / pi))` blocks. The density estimate uses
two-block hexagonal head spacing over a quarter sphere, plus one block of rim;
the minimum clears the roughly five-block torso. The active cap is the forward
half of the upper hemisphere. All nodes move continuously (at most 0.16 blocks
per tick), grow radially by at most 0.12 per tick, and face the nearest living
non-spectator player. Count changes smoothly adjust r. Exact shell radius applies
once a growth/resize transition settles, not instantaneously at birth.

Each logical neck has **exactly four visual sections**, independent of head count.
Sections bend along a shallow curve and stretch between their endpoints. Actual
curved neck length can exceed r when adjacent layers use different directions;
the newest radial-position requirement is authoritative. Bone collars mark
logical nodes. Depths 1/2/3 use green-copper, teal-pale green, and blue-pale blue
palettes, one/two/three ridge marks, and modest horn/cheek changes. Phase-added
depth 4 uses muted mauve and gold. Heads retain their approximately one-block
size and angular fanged face.

Ordinary clones begin at their corresponding source node positions. Surviving
IDs retain their poses. During phase entry, old nodes are frozen for sixty ticks;
the copied forest first appears on the original forest, separates, and gains a
new neck growing from the root. Subsequent normal tracking resumes smoothly.
Gameplay/HP/copy rules remain exactly the 0.7.4 rules documented in WORK-074.

Motion is server-owned, sent at 5 Hz as bounded quantized poses and interpolated
on the client. Per-head native hit targets follow server poses. Growing heads
become targets after their short growth animation. New optional motion/freeze
NBT fields preserve poses through reload; old 0.7.4 tree-only data falls back to
a settled reference layout. Existing registered IDs and other saved data are
unchanged. Clients/servers must use matching candidates.

## Depth ordering repair

The former debug-quad pass tests depth but **does not write depth**. Transparent
Veblen petals drawn afterward could therefore cover the Hydra even when behind
it. Both modern and legacy renderers now use normal opaque entity-cutout passes,
a one-pixel constant texture, native lighting, overlay and face normals. This
repairs the Hydra renderer; no Veblen, glass or other block rendering is changed.

## Verification

- Four targets build and package: 1.21.1, 1.21.11, 26.2, 26.3. Actual game runs are
  26.3 and 26.2 only. `build/hydra075-build-d.log`, `hydra075-host.log`.
- 145 existing Python regressions; resource reachability (2418 retained, zero
  missing/orphaned assets); localization (709 keys/language); outer content audit.
- Original 6,600 HTML attack steps still match: 19,822 rules assertions. Motion
  suite: 10,606,964 assertions, mostly per-tick numerical checks, not that many
  independent gameplay scenarios. Five seeded random sequences, up to thirty
  cuts each, verify all new heads finish growing and settle on their depth shell.
- Four-target strict binary delta from 0.7.4: only Hydra classes, release metadata
  and the new entity texture change. All previous data/language resources and
  unrelated classes are identical; no QA code is packaged.
- Dedicated localhost-only servers `hydra-26.3-d986cdc1` and
  `hydra-26.2-694bc1b1`: **101 checks each**. Native spawn egg, damage/hurt immunity,
  growing targets, NBT reload, sixty-tick phase pose freezing, armor-compatible
  aggregated sonic hit, exact 200/201 limits, native power-16 blast and reset.
- The 200-head fixture's 200 root ticks take 281.40 ms / 251.67 ms respectively.
  These are isolated root-update timings (about 1.41 / 1.26 ms per tick), not
  whole-server TPS, rendering, or multiplayer bandwidth benchmarks.
- Final 26.3 hidden client `hydra075-263-b` with Sodium: **67 checks / 12 scenes**,
  a real client attack packet, 200 heads, native motion/phase frames, Veblen
  behind/in front and vanilla glass. Native images inspected. Normal 50 mod and
  launcher files unchanged; normal saves/configuration never copied/opened.
- Final hidden 26.2 client `hydra075-262-a` with native rendering: **67 checks /
  12 scenes**, matching animation, topology and front/back transparency controls.
  Native layer/vanilla-glass images inspected; all 59 normal mod/launcher files
  unchanged during QA.

The earlier build-a/b/c experiments and strict collision probes are development
evidence, not the final radial-shell behavior. An early rules invocation omitted
its fixture argument and was rerun correctly. Resource audit initially flagged
the new Java-referenced texture; its explicit renderer entry is now retained.
This round does not certify all old worlds, all render mods, long multiplayer
fights, or all modpack combinations.

## Delivery

Four candidate JARs and hashes: `build/releases/0.7.5/`.
Native screenshot/animation preview: `../outputs/20261109-hydra-075/预览.html`.
Installed into closed normal fo262 after rechecking Java processes. Previous
0.7.4 is backed up under `build/install-backups/fo262-before-075-20261109-042943/`.
The installed 26.2 SHA-256 is
`6a6f978112d4bd2d75a807e21f4dcf1b7113d47f3fced0cc157ecdc3b75574d6`;
26.3 is `3cd991ef3a5b3497c9cc60717cac7d6ae3400fb3cbb97f60fd034e809a114d00`.
The main Mod is unique; all 56 other mod-directory files are unchanged.
fo263_2, normal configuration and saves are untouched. Installation evidence:
`build/hydra075-install-fo262.json`.

Local source commit and complete corresponding source archive accompany the
four JARs. No merge into main, upload, tag or Release is performed.
