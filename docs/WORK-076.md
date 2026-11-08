# 0.7.6 Hydra tracking and splitting

Experimental branch `codex/0.7.6-hydra-split`, parent `7a608ee` (0.7.5).
Keep real main at `a9afba5`. No merge, push or Release authorization.

## Current behavior

- Full three-dimensional target tracking: the quarter-sphere cap follows player
  yaw and elevation. Whole head and collar positions move, not only face pitch.
  Targets stop above the root ground plane, with a local center-height floor of
  1.2 blocks. This is not terrain navigation or arbitrary obstacle collision.
- Depth shells remain r / 2r / 3r / 4r with the previous density formula and
  bounded smooth movement. Every logical neck retains four flexible sections.
- Heads, collars and each of the four section endpoints contribute soft contact
  probes in a spatial grid. Contact steers logical endpoints tangentially;
  crowded inner collars can move aside while outer segments bend independently
  toward the player. Directly connected sections are exempt. This deliberately
  permits occasional intersections and prioritizes shell radius, as requested.
- New copies inherit source position, yaw, pitch, full size and neck-curve seed.
  Client interpolation starts at the currently displayed source pose. They do
  not start as tiny buds. Promoted neck nodes become full-size heads immediately.
  The new phase connector alone extends from the root; old phase branches retain
  their sixty-tick frozen poses. Copied branches start coincident and separate.
- Sonic radius is strictly less than 15 blocks from each head to player eyes.
  Participating heads are combined into one native mob hit. The source retains
  native mob attribution, armor, difficulty and defenses, but answers true to
  the native NO_KNOCKBACK tag. No global damage tag or player velocity is changed.
  Cadence, per-head damage, copy/HP rules, 200/201 limit and power-16 blast remain.

## Persistence and scope

Motion payload version 2 adds source and inherited curve seed, bounded to 800
nodes and 26000 Base64 characters. Its reader still accepts version 1 motion;
old tree-only data still uses the existing fallback. Registered IDs, tree codec,
world resources, recipes and other Mod classes remain unchanged. This is an
experimental candidate requiring matching client/server builds, not a promise
of mixed-version network interoperability.

## Verification

Four targets compile and package: 1.21.1, 1.21.11, 26.2, 26.3. Actual game runs
are only 26.3 and 26.2. Build evidence: `build/hydra076-build.log`,
`build/hydra076-host.log`, QA-only correction `build/hydra076-qa-b.log`.

- Original 6600 golden attacks: 19822 assertions pass; mechanics unchanged.
- Pure motion suite: 10611483 assertions (mostly repeated per-tick invariants,
  not that many independent scenarios). Full-size clone/interpolation/provenance,
  old motion decoding, height following, collar repulsion, shell radius and
  random cuts pass. A single head moves from local Y14.741 to Y2.066 when its
  target changes from elevated to ground position, without violating speed caps.
- Strict four-target package comparison against 0.7.5 permits only Hydra class
  changes and release metadata. Every previous asset/data/non-Hydra class is
  identical. No QA helper is packaged. `build/hydra076-package-delta.json`.
- Localhost-only dedicated servers `hydra-26.3-1c2ba928` and
  `hydra-26.2-715e97cc` each pass 112 native checks: actual egg, damage, immediate
  targets, vertical nearest-player tracking, real NBT reload, phase freeze,
  armor, strict 5.1/14.9/15/15.1 range probes, unchanged nonzero 3D velocity,
  exact head limit, native blast and reset. Their 200-root-tick/200-head samples
  take 311.82ms / 289.38ms total (~1.56 / 1.45ms per root tick). These isolated
  timings exclude full multiplayer/render load and are not a server TPS claim.

- Final hidden native clients `hydra076-263-b` (Sodium) and `hydra076-262-b`
  (native renderer) each pass **82 checks / 15 scenes**, including real client
  attack packets, native animations, front/back translucent-block controls and
  ground/elevated/crowded-neck photos. Inspected native screenshots confirm the
  whole branch height change. Normal mod/launcher files remain unchanged (50 /
  59 files respectively). The new scene camera is QA-only, not game behavior.

The first native a runs pass functional checks, but a frozen high-target photo
can retain an early empty motion render. That photo is not accepted as visual
proof. QA-only b changes the viewing player to spectator after settling the
height target and lets native packets/interpolation continue. Production JARs
are unchanged by that fixture correction. Normal saves/config/accounts are
never copied or opened; dedicated listeners bind only to 127.0.0.1.

## Delivery

Four built JARs and manifest/checksums: `build/releases/0.7.6/`.
Native gallery/animation frames: `../outputs/20261109-hydra-076/预览.html`.
Closed normal fo262 was updated after process recheck, with previous 0.7.5 backed
up at `build/install-backups/fo262-before-076-20261109-045506/`. Exactly one main
Mod remains, all 56 other mod-directory files match. No normal saves, config or
fo263_2 changes. Evidence: `build/hydra076-install-fo262.json`.

26.2 SHA256: `cc2aa7fc5568740c8cf16ab77ca3830b243ab400f9520a0e897a9a5add383b48`.
26.3 SHA256: `7e1f3f8f05dd2b48ef3eee5cf4a53927ca7569fe4fb809cc0f99cfa61f03426c`.
Local branch commit and complete matching source archive only; no main merge,
push or Release. This round does not certify arbitrary terrain avoidance, every
old world/modpack combination, or long multi-player battles.
