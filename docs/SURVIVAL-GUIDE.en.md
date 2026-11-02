# Three-world survival guide · 0.6.12

[简体中文](SURVIVAL-GUIDE.md) | English

**Outer Guogaology supplies equipment minerals; Inner and Underworld supply biome ingredients and Ordinal Crystal Ore for core crafting.** The Outer world retains seven ordinary donor creatures. Hydra creatures and bosses are excluded; giant Hydra plants remain in the Inner garden.

The Outer LHO Edge is confined to a narrow coast around the void. Inner LHO islands and neighboring land taper into a real air gap. Terrain changes affect newly generated chunks only. Gummies on Outer Laver tables may mix plain and embossed styles, with an 80% chance of plain per gummy. All four plain colors can be harvested, sliced, and used in the existing portal rituals.

## Travel and local return materials

Every ring has twelve blocks in a 5×5 outline without corners and an empty 3×3 center.

| From | Offering | To |
|---|---|---|
| Overworld, whole-cake/Guogao ring | Apple | Outer |
| Outer, 12 mineral storage blocks (ω/ε/Γ/Ω, any mixture) | One Ω mineral | Inner |
| Inner, 12 Guogao blocks of any color | One Guogao block | Underworld |
| Outer, 12 Outer Return Frames | One Return Token | Overworld |
| Inner, 12 Inner Return Frames | One Return Token | Outer |
| Underworld, 12 Dread Forest Return Frames | One Return Token | Inner |

Return frames have fixed recipes: 4 cobblestone + 1 plank for Outer, 4 Ordinal Shards + 1 plank for Inner, and 4 Guogao Dreadsoil + 1 Dread Fir Plank for Underworld. Each recipe yields one frame, so craft twelve times for one ring. Use any planks where unspecified. The three frame types cannot be mixed. One plank above one stick crafts one Return Token, and activation consumes one token. All materials are locally obtainable; Ordinal Crystal Ore drops shards when mined by hand; a base crystal can also be crafted into four shards. No mineral, intact core or carried apple is required. Ordinary terrain blocks and wood no longer qualify as return frames or offerings. Outer-to-Inner specifically requires the nine-mineral storage blocks, not ores, and an Ω offering. Normal arrivals also create a reverse gate. Breaking a frame disables the entire gate.

Destination styles are ivory/gold Omega for surface/home, indigo matrix-and-mountain for Inner, and dark jade Guogao for Underworld. The portal surface sits approximately 0.3 blocks above its cell's bottom.

Activated frames have hardness 200, four times obsidian. They can be mined, but never drop items with any tool, including Silk Touch; breaking one still collapses the entire gate. Unactivated construction materials and return frames retain their original hardness and drops.

Horizontal scales are Overworld:Outer:Inner:Underworld = 1: 1: 4: 16. Falling to Y≤−500 in Outer leads to Inner Y=500; void damage remains active during the descent, so insufficient protection can be fatal. Falling to Y≤−120 in Inner leads to Underworld Y=500; quarter gravity and no fall damage apply there. New destinations still require chunk generation. Approaching a portal only prepares chunks. Entering first reuses a nearby complete, safe portal, then scans real ground. Ordinary replaceable vegetation and thin snow can be cleared, and short foundations can fill height differences of up to three blocks. When complete ground is unavailable, a connected ledge or near-water platform takes priority over a void platform. Exits are no longer deliberately raised into the sky; existing safe gates are not relocated. Loading and search have time and per-tick limits. An unsuccessful trip is silently cancelled and the player is returned outside the source gate; leaving allows another attempt. Containers and structures are not overwritten.

Everyone can use `/guogaology` or `/guogaology help`. The following commands require administrator permission level 2:

- `/guogaology tp <outer|inner|underworld|overworld>` goes directly to the named dimension; using it in that dimension only displays a message.
- `/guogaology up` returns one layer: Underworld → Inner → Outer → Overworld. It does not return to a previous position, bed or spawn point.
- `/guogaology kit portal <outer|inner|underworld>` provides the forward portal frame and activation materials for the named destination.
- `/guogaology kit return` provides 12 Return Frames for the current layer and one Return Token.

## Four mineral tiers

From 0.5.7, vein attempts per chunk are 24/6/6/4 for ω/ε/Γ/Ω, and exposed ore candidates have a 50% air-discard chance. Γ and Ω favor the bottom: Γ height candidates span approximately Y=−64…55, with very few at Y≥50; Ω spans approximately −64…15. Veins can extend around their starting point and still require suitable host stone and biomes. These changes affect newly generated chunks only.

Only Outer naturally generates ω, ε, Γ and Ω ores, including understone variants in its underground biome. The deeper dimensions do not generate these four equipment ores; they generate separate Ordinal Crystal Ore for the core economy. All four drop usable minerals directly, support Fortune and Silk Touch, and can be mined with an ordinary iron pickaxe. There is no core-dependent processing or exponential ore-mining gate.

Nine-mineral storage blocks match their ores: hardness ω 3, ε 3.5, Γ 4, Ω 4.5, all requiring an iron or better pickaxe. Activated portal frames retain their separate hardness of 200 and no drops.

Each tier crafts a pickaxe, sword, bow, four armor pieces, a Manuscript, and a reversible nine-mineral storage block. Manuscript passive effects work in either hand, with offhand priority when both hands hold one. Names omit “Stone”, for example ω Pickaxe or Ω Chestplate. Each Manuscript has a distinct scroll/folio icon. The four mineral families retain Alice 0.5.4.1 artwork; the ε name has no zero suffix. Number pickaxes/swords remain: three Number Stones give the floor of their average digit, with ordinary stone-to-netherite stats at levels 0–9.

| Tier | Mining | Pick attack | Sword attack | Gear slots | Manuscript slots |
|---|---:|---:|---:|---:|---:|
| ω | 9 | 6 | 8 | 2 | 2 |
| ε | 11 | 8 | 10 | 4 | 3 |
| Γ | 14 | 10 | 12 | 6 | 4 |
| Ω | 18 | 12 | 16 | 8 | 6 |

Numeric pickaxe harvesting tiers are stone for digits 0–4, iron for 5–7, diamond for 8, and netherite for 9. Ordinary mining speed and attack still progress with the digit; mining stone does not bypass an ore's harvesting requirement.

Native full-set armor/toughness totals are15/0,20/8,24/12,30/16. ω matches iron and ε matches diamond. Head/chest/legs/feet armor is2/6/5/2,3/8/6/3,4/9/7/4,5/11/9/5; each piece has0/2/3/4 toughness by tier. All values are integers. Bare armor has no extra custom factor; core protection keeps its independent20/40/25/15% slot weights.

## Enhancement and Manuscripts

Unavailable items are dimmed in the enhancement interface: an empty table emphasizes equipment; an occupied table or manuscript emphasizes currently insertable materials. Compatibility, grade, capacity and Totem rules all apply. “Effect preview” describes only the edited item, with +HP for normal-realm attack and ×factors in deep realms. Armor protection contributions already include slot weights and add across pieces; the manuscript shows its separate protection factor.


Enhancement tables have reversible sockets and highlight eligible cores in the inventory. Basic/Advanced/Ultimate tables accept core grades 1/2/3; the ungraded Ordinal Crystal is also accepted. Ordinal Cores fit manuscripts only. Mineral equipment has 2/4/6/8 sockets; manuscripts have 2/3/4/6, all four tiers accepting core grades 1–3. Removing cores preserves wear; broken equipment releases installed cores.

Manuscripts have no durability. With one in your offhand, open the inventory and click **Book** to edit its sockets; a main-hand manuscript can also be right-clicked. Offhand manuscripts do not intercept ordinary right-click actions. Passive effects keep their pre-edit values until the menu closes; the right panel previews the edited setup. They work in either hand; **the offhand takes priority when both hands hold manuscripts**. Ordinal Crystals and Ordinal Cores are manuscript-only, and Heart of Nuclear Awe cannot enter manuscripts. Numeric pickaxes/swords and all four mineral tiers of picks, swords, bows and armor accept applicable native enchantments. **Enchantments and sockets are mutually exclusive:** any enchantment, including a curse, prevents inserting a core or Totem; any occupied socket prevents enchanting. Empty every socket to enchant, or remove every enchantment to socket again. Manuscripts do not receive artificial vanilla enchantment categories with no actual benefit. Normal realms are Outer and the vanilla dimensions; deep realms are Inner and Underworld.

| Core | Equipment | Manuscript |
|---|---|---|
| Matrix Core | Pickaxe extra excavation, combining installed copies | Flat mining speed and percentage bonuses, each combined by root-sum-squares |
| Power Tower | Sword/bow attack | Attack, calculated separately from the weapon |
| Hydra Bud | Fortune II/IV/VI or switchable Silk Touch from Lv1; Looting II/IV/VI; bow infinity/multishot/piercing | Reach +1/2/3 blocks, root-sum-squares |
| Absence Core | Wear protection 4/16/64, summed | 30% ordinary discovery range / blocks ordinary, phantom and regular piglin acquisition / blocks mob targeting and clears anger toward you; Lv2+ night vision; no durability effect |
| Laver Condensation | Helmet oxygen consumption 1/4, 1/16, zero; Aqua Affinity; boots Depth Strider I/II/III | Heal 1/2/3 HP per 4 seconds, root-sum-squares; food floor 10 at Lv2, 19 at Lv3 |
| Heart of Nuclear Awe | Sword/bow burst within 3 blocks including the target; 15%/22.5%/30%, root-sum-squares | Incompatible |
| Boundary | Armor protection | Protection; Lv1 jump/fall protection, Lv2 slow flight, Lv3 free flight; Lv2+ fire resistance |
| Heart of Guogao | Sword/bow harmful effects, highest copy | Health +4/8/12 HP, root-sum-squares; immunity; Lv2+ real inventory Totem rescue |
| Ordinal Core (including the base crystal) | Incompatible | Attack, protection, multiplies Laver healing, extends Guogao effects; no mining/wear/reach/health bonuses |

Identical attack/protection cores within an item use root-sum-squares in both realm types. Each armor piece calculates its Boundary amount independently, then head/chest/legs/feet combine with weights 20%/40%/25%/15%. Native armor and toughness apply first; custom protection then divides damage, including fall, fire, sonic and void damage. Bare armor has no extra custom multiplier.

All manuscript tiers also accept vanilla Totems of Undying, one per socket. They activate when the editing screen closes and consume one real item on a lethal hit; they add no core stats. Active Guogao Lv2/3 uses inventory totems first, then socketed ones. A newly inserted totem is inactive until closing. A previously active totem moved to the cursor or inventory can still be consumed during editing; closing or dying never restores a spent item. Absence in a manuscript does not protect the durability of tools, weapons or armor.

Normal sword attack is weapon base + bare-manuscript 1/2/3/4 HP + sword Tower + manuscript Tower + manuscript Ordinal. Sword Tower grades add 3/6/9 HP, manuscript Tower adds 2/4/6 HP, and Ordinal still adds 0.5/1/1.5/2.5 HP. Deep attack keeps the same weapon base and multiplies independent bare-book, book-Ordinal, book-Tower and sword-Tower factors. Bare-book attack increases are 10%/20%/30%/40%; book Tower is 50%/100%/200%; sword Tower is 100%/200%/400%; Ordinal is 5%/10%/20%/40%. Same-source copies still use root-sum-squares, applied to percentage increases before adding one. Bare-book protection remains its independent 5%/10%/15%/20%. A bow's own Tower changes its arrow coefficient instead, as explained below.

Let A be armor's weighted Boundary amount, Q the manuscript Boundary amount, U its Ordinal amount, and b the bare manuscript amount. Protection is `(1+2A)*(1+b+Q+U)` normally, or `(1+2A)*(1+b)*(1+Q)*(1+U)` deep. Damage is divided by this factor. Original armor wear points are independently consumed with probability `1/(protection * Absence-wear-factor)`.

Healing is `sqrt(sum(level²))*(1+bare-book-healing+Ordinal-healing)` HP per 4 seconds, requiring Laver. Bare-book healing is 10%/20%/30%/40%; Ordinal is 10%/20%/30%/50%, combined by root-sum-squares. Guogao health comes only from the active manuscript, identically in both realms. Lv2 prevents Poison/Hunger/Weakness; Lv3 additionally prevents Nausea/Slowness/Wither/Blindness/Darkness. Lv2+ rescue consumes a real inventory Totem; no free revivals.

Guogao weapon effects last two seconds before bonuses: Lv1 Slowness I/Poison II; Lv2 Slowness II/Wither II/Weakness I; Lv3 Slowness III/Wither III/Weakness II/Nausea, plus 20% Blindness. Bare manuscript duration bonuses are 25%/50%/75%/100%; Ordinal 25%/50%/75%/125%, root-sum-squares.

Boundary Lv1 adds one jump-height block per copy. Having Lv1 halves fall and elytra-impact damage and doubles safe fall distance once; these bonuses coexist with higher grades. Every Lv1/2/3 core additionally grants 50% walking/running speed, combined by root-sum-square, without changing flight speed. The Inner realm separately halves fall/elytra damage and doubles safe fall distance, so Inner Lv1 means 25% damage and 4× safe distance. The Outer realm and Underworld do not receive this environmental bonus.

Lv2 grants slow flight and fall immunity, with no sprint boost. Both horizontal and vertical speeds are one sixth of Lv3's non-sprinting base speeds in ordinary realms, including the Outer realm, and one third in deep realms (Inner and Underworld). Lv3 grants free flight and collision immunity. The sprint key multiplies both horizontal and vertical speeds by two in ordinary realms and by four in deep realms. Manuscript flight uses its own speeds, independent of creative-flight speed controls. Double-jump toggles flight, jump ascends, and sneak descends; the Lv3 sprint key also works when strafing or moving only vertically. Book removal permits a safe landing without overriding creative/spectator or external permissions.

Fall reduction and immunity follow vanilla's `minecraft:is_fall` tag, including landing on stalagmite tips and ender-pearl fall damage. Boundary manuscript Lv1 and the Inner realm each halve this damage independently; Lv2/3 grants immunity even while flight is switched off. General core protection, vanilla Feather Falling and Resistance continue to stack. A stalactite falling onto the player belongs to a different damage family: ordinary protection still applies, but the fall-specific reduction or immunity does not.

Lv2 also prevents discovery by phantoms and regular piglins. A struck piglin can retaliate. Lv3 clears existing targets and anger toward the wearer, including a warden’s anger. Other players remain targetable. Stray projectiles and area damage still apply. Branch yield copies use max. Native enchantments and cores cannot normally coexist on the same item. The table's Silk Touch switch replaces Fortune. Matrix pickaxe budgets are1/2/4 in every realm, combined by root-sum-squares then rounded down. A pickaxe with Matrix exposes a Pattern button at an enhancement table: left-click extra cells, right-click the unique reference. The5×5 plane always follows world up; horizontal facing at mining START chooses left/right, regardless of pitch or hit face. Cells below the reference are allowed. Only selected positions are attempted, respecting tools, permissions and loaded chunks; skipped cells have no replacements. Sneaking bypasses extra mining. Capacity changes reset to the exact default layout for the new capacity; unchanged capacity preserves custom or deliberately cleared patterns. The reference is manually mined and does not count against the extra budget. Maxedω/ε/Γ/Ω picks add5/8/9/11 blocks.

Core inventory icons are 64×64 native-pixel perspective sketches of each family's actual first-grade form. Family colors and silhouettes remain identical across grades; top-right numerals 1/2/3 identify grades. The ungraded Ordinal Crystal keeps its original item model and white name. All nine core families use yellow/aqua/purple rarity names for Lv1/2/3. World models remain three-dimensional, animated within 64 blocks, cached static beyond that, and approximated statically by Voxy.

[Enhancement simulator](enhancement-simulator.html?lang=en) · [Core effects](core-effects-reference.html?lang=en) · [Numeric audit](enhancement-numeric-audit.html?lang=en)

## Ordinal bows and sanctuary rewards

Four bows use the vanilla bow layout with three matching minerals replacing sticks, plus three strings. Launch-speed multipliers are 1/1.3/1.6/2; durability is 768/1152/1536/2304; every tier has native arrow coefficient 2. Bow Tower grades add 0.5/1/1.5 to that coefficient normally, or increase it by 50%/100%/200% deep, using same-bow root-sum-squares. Vanilla multiplies the resulting coefficient by actual impact speed, rounds up, then adds its native full-charge random critical bonus. Manuscript flat attack applies afterwards, scaled by draw; deep manuscript factors also apply after native damage. All bonuses are snapshotted at release, so switching held items in flight does not alter an arrow. Native gravity, drag and enchantment/socket exclusion remain. At nominal full-draw launch speed without criticals, bare bows give 6/8/10/12 HP; actual impact velocity may differ. A Power V Omega bow has coefficient 5 and nominal noncritical damage 30 HP.

Hydra Bud Lv1 provides Infinity in Survival, requiring one ordinary arrow; Lv2 fires three arrows without duplicate direct damage on one target; Lv3 allows each arrow to hit at most two creatures, passing through the first to hit the second. Special ammunition costs one per volley and only the center arrow retains its effects. Nuclear bursts include the direct target without destroying terrain or harming allies; a target takes at most one direct hit plus one burst per volley.

Each of the eight giant landmarks retains eight local Lv1 cores in deliberately designed fixed devices or functional Laver tables. Version0.5.6 restores the former ordinary furniture and specimen-case shapes and counts, using theme materials, ordinary nodes or lamps in their former treasure positions. Ordinary furniture is never randomly promoted to a core exhibit. No base Ordinal Crystals are displayed. The Underworld final eight-family collection is additional, with one Lv1 core per family. The Power Pagoda arena and main chest remain on the true highest floor.

| Reward | Contents |
|---|---|
| Main chest | One local Lv2 core; each Lv1 ingredient, including the central base crystal, averages three times its recipe quantity; 2–4 Ω Ordinal Minerals; 16–24 theme decorations, averaging 20 |
| Side chest | One local Lv1 core; each Lv1 ingredient, including the central base crystal, averages its recipe quantity; 16–24 theme decorations, averaging 20 |

All eight giant families follow these rules; ordinary small-building loot is unchanged. An ingredient required c times has a main-chest range of 2c–4c. Side chests give exactly 1 when c=1, otherwise c−1…c+1. Ingredients roll independently: three/one sets describes each ingredient’s expected quantity, not a guarantee that an individual chest crafts exactly three/one cores. A tagged group selects one legal alternative and supplies that group’s quantity; it does not give a full set of every alternative. No extra high-grade Ordinal Core, shards or other equipment minerals are added. The main-chest material is `true_omega_material` (Ω Ordinal Mineral). Decoration pools do not repeat direct recipe ingredients. Inner landmarks average about 1/km²; Underworld landmarks about 0.5/km².

## Obtaining and fusing cores

The nine core families display Lv1–3; the base Ordinal Crystal is ungraded. The internal Ordinal Crystal stages 2–4 correspond to displayed Ordinal Core Lv1–3. Matrix Core, Absence Core and Heart of Nuclear Awe retain the established Sequence, Empty Set and Criticality effects.

Inner and Underworld wilderness no longer places finished cores or base crystal blocks. Gather theme ingredients from scenery and ordinary sources, including direct Outer ingredients; no pre-existing core or Silk Touch is required:

| Material | Where to look |
|---|---|
| Matrix Sheet | BMS boards and mountain scenery in Matrix Mountains |
| Power Tower Wood | Small power towers and Graham trees |
| SCG Junction | SCG graph vertices; TREE centers consistently contain their matching ordinary colored node |
| Hydra Sprig | Branching plants, Hydras and crowns in the Ordinal Garden |
| Laver Sheet and iBLP Marked Point | Shears or Silk Touch collect intact leaves, each crafting 4 sheets; marked points come from valid iBLP tables |
| Nuclear Blast Block, Compute Chip and Nuke Mushroom | Blocks come from enclosed Astra clouds and knot centers; a rack/monitor dismantles into 2 chips; mushrooms come from Outer Astra scenery |
| Set Membrane, Turing Terminus and Tape | Set shells, long tapes and their two ends in Boundary Highlands; termini can also be crafted from Proof Stone and ordinary stone |
| Guogao, Fruit Guogao Block and Fruit Cake Gel | Star interiors and giant-tree lights provide Guogao; four relief and four plain fruit blocks are valid ingredients; Outer Fruit Cake Slimes and Fruit Slimes provide gel |
| Ordinal Flower and Branch Stone | Six existing Ordinal Garden plants and the ε/ω/Ω/ζ/ψ/φ Branch Stones; Guogao Flowers are excluded |
| Void Glass, fffZ and FOS | LHO terrain and fragment scenery; the recipe requires one fffZ and one FOS, without substitution |
| Stellar Stone | A Stellar Stone Block unpacks into 9 stones; 9 stones now pack back into one block |

Fruit Cake Slimes (`fruit_cake_slime`) drop 2 Fruit Cake Gels by default; Fruit Slimes (`fruit_slime`) drop 1. Both support normal vanilla Looting increases. Existing small-mob spawning on the larger mob’s death is unchanged; those smaller mobs must be killed separately for their drops.

Ordinal Crystal Ore has numbered-stone, transparent-island and Dreadstone variants with the same drops. Version0.5.6 replaces the iron-specific altitude bands with small veins distributed uniformly throughout the rock, calibrated against the average iron-to-host-rock ratio in a typical vanilla sample. LHO receives one fifth as many vein attempts, with more transparent glass and crystal markings. Both cave walls and exterior rock can expose ore; no extra air-exposure discard applies. Only newly generated chunks change. Hand mining works and pickaxes are faster. Each ore drops 4–6 shards before Fortune; Silk Touch returns the ore.

The ingredients retain clear material shapes: SCG Junctions and Nuclear Blast Blocks are full cubes. SCG uses vivid rose-purple and gold-white; the nuclear block retains its crisp ivory emblem on teal. Matrix Sheets use pale-lavender slabs with broad indigo cells. Hydra Sprigs use clean leaf textures: upright with support below, otherwise hanging with support above, never naturally unsupported. Lv1 Heart of Nuclear Awe restores the original nucleus design from before the 0.5.12 redesign. All three inventory grades restore that Lv1 silhouette; Lv2 and Lv3 world models remain unchanged. Set Membranes use three orthogonal violet-and-ivory planes, with purple borders and symmetric member dots kept clear of the crossing strips. Guogao has slightly rounded edges and light level 15. Each face uses a native 32×32 texture, an approximately 28×28 expression area and a two-pixel safe margin, preserving the 😰 blue forehead, golden lower face, worried brows and eyes, open mouth and sweat drop. Ordinary Astra offices use Shock-Slump Chairs; streetlamp tops use Starlight Glass. Both upright and cloud-hanging Astra Christmas trees have straight, unbranched central axes; only their materials and decorations follow the Underworld family.

Bring a Graham plant from Outer and plant it in Inner or Underworld on suitable ground, leaving enough clear space for a whole tree. It can grow randomly or with bone meal into the existing Graham-tree scenery, with ordinary Power Tower Wood at its center and in its branches. Suitable ground includes dirt, farmland, Symbol Turf, Guogao Dreadsoil, Power Sand, Number Stone and Guogao Dreadstone. Existing planting and growth behavior in Outer and Overworld is unchanged.

Four shards and one base crystal convert both ways. Mining a base crystal returns the block itself, including by hand. It still provides light, LHO stabilization and basic manuscript enhancement.

Regional Lv1 cores use fixed-center 3×3 shaped recipes. Put one base Ordinal Crystal in the center, then fill the other eight slots as shown below. Top/bottom/left/right mean the slots beside the center; corners mean the four corner slots. Numerals, colors, expressions and tape ink states are not recipe requirements.

| Lv1 core | Outer eight ingredients and positions |
|---|---|
| Matrix Core | Corners: 4 Number Bricks of any digits; top/bottom: 2 Matrix Sheets; left/right: 2 Mountain Laminae |
| Power Tower Core | Corners: 4 Power Tower Wood; four cardinal slots: 4 Number Bricks of any digits |
| Hydra Bud | Corners: any 4 of the six Branch Stones; top/bottom: 2 Hydra Sprigs; left/right: 2 Ordinal Flowers, excluding Guogao Flowers; mixing and repeats allowed |
| Absence Core | Corners: 4 Void Glass; top/bottom: 2 Stellar Stones; left: 1 fffZ; right: 1 FOS |
| Laver Core | Corners: 4 Laver Sheets; four cardinal slots: 4 iBLP Marked Points |
| Heart of Nuclear Awe | Corners: 4 Compute Chips; top: 1 Nuclear Blast Block; left/right/bottom: 3 Nuke Mushrooms |
| Boundary Core | Corners: 4 Tape Blocks; top/bottom: 2 Turing Termini; left/right: 2 Set Membranes |
| Heart of Guogao | Corners: 4 Fruit Cake Gels; top: 1 Guogao; left/right/bottom: 3 fruit blocks, relief or plain |

| Higher-grade result | Ingredients |
|---|---|
| Power Tower Lv2 | Corners: 4 Power Tower Lv1 cores; top: 1 SCG Junction; left/right/bottom: red/green/blue TREE nodes; central ε Mineral Block |
| Other seven regional Lv2 | Eight matching Lv1 cores around one central ε Mineral Block |
| Any regional Lv3 | Eight matching Lv2 cores around one central Γ Mineral Block |
| Ordinal Core Lv1 | Nine base Ordinal Crystals |
| Ordinal Core Lv2/3 | Nine preceding-grade Ordinal Cores |

The Ordinal Flower tag contains only the six existing ε/ω/Ω flowers, ζ Vine, ψ Fern and φ Flower, excluding Guogao Flowers. Number Bricks use `ordinal_bricks` and accept all digits 0–15. Regional Lv2/Lv3 retain eight outer slots and a fixed central mineral block; Power Tower Lv2 uses four preceding cores and the four node ingredients listed above. Ordinal Cores keep ninefold fusion. Base crystals and Ordinal Cores unpack reversibly; regional cores have no unpacking recipe. Cores drop intact with any tool or hands. Displayed Lv1/2/3 takes100/200/400 game ticks (5/10/20seconds at20TPS), unaffected by tools, enchantments, effects or manuscripts. The ungraded Ordinal Crystal is exempt: hardness1.5 like stone, normal pickaxe acceleration, and intact drops with any tool.

LHO retains its special rules. A base crystal stabilizes the two neighboring rings, a full 5×5×5 cube including corners. Natural ψ, Z, fffZ and FOS visibly change color within that field and are re-evaluated after an anchor is removed. A nearby player's held crystal also counts. Player-placed materials are permanently stable. Absence Cores no longer spawn as wild fragments; the former Empty Set fragment chance is shared equally between fffZ and FOS. Version0.5.15 doubles wild ψ/Z tree and fffZ/FOS fragment generation density in newly generated chunks; other LHO scenery and mechanics remain unchanged.

## Shaping Guogao lamps

Craft a Guogao Lamp Shaper with any emoji lamp at top center, three quartz across the middle, and copper/iron/copper ingots along the bottom.

One input lamp converts into one of 54 same-color shapes: two expressions, each with 26 exterior 3×3×3 tiles and one complete 1×1×1 lamp. The center cell is not an exterior tile. Ordinary mining keeps the color and expression, resetting only the tile to a whole lamp. Silk Touch keeps both expression and tile. Right-click switches Guogao/Guogua while retaining color and tile. Numbered and blank lamps do not enter this machine and keep their own mining rules.

## Shared scenery and building materials

Ordinary Outer tables keep their original Alice patterns. Wild Inner iBLP tables omit the gel apex row: the first row is an inlay, two actual cells and a Matrix Number Brick, with inset legs. Palace layouts, cores and diagram tables stay unchanged.

Without sneaking, right-click an inlay to play one row; held items in either hand are allowed; clicking cells does nothing. The six cardinal directions are scanned for continuous cells ending at a Matrix Number Brick, choosing only the longest valid row. Cells and the digit determine the tune, with blank cells as rests and five ticks per cell (a quarter-second at20TPS). No core or gel is required; player-built matching rows work too. Any unloaded chunk encountered cancels the attempt without loading or waiting. Editing, breaking or unloading a playing row stops it.

Laver wood, Guogao sweets, lamps and numerical bricks use shared items. Three-block Guogao lamps have an air center and26unchanged exterior tiles. The Shock-Slump Chair remains available. Turing tapes run #14263231 with right-angle or vertical turns; an ordinary Turing Endcap provides an inactive endpoint without needing a natural Boundary Core.

Right-click Matrix Number Bricks to cycle 0–15, or colored number lamps to cycle 0–32. Blank lamps are separate blocks and remain blank when clicked. Number Stones do not cycle. Mined items preserve their edited number and color. The three portal designs follow their actual destination, including return trips.

Christmas-tree scenery uses matching vanilla woods; the two custom Christmas carpentry families are removed. Loquat and Underworld Loquat carpentry also use vanilla oak counterparts; Loquat foliage, saplings and fruit drops remain. Small Outer Christmas trees keep their height and layered conical crowns, using vanilla spruce logs and their dedicated original Christmas leaves. Dread Fir logs produce their own planks, with stairs, slabs, doors, trapdoors, fences, gates, buttons, pressure plates, signs and boats. Dread Fir products are nonflammable and do not convert into spruce; other woods burn normally. Numeric Stone Pickaxes/Swords keep their existing digit levels and attributes.

A server rack costs four Compute Chips, four iron ingots and one redstone dust. A terminal costs two chips, three glass, two iron ingots and two redstone dust. Each recipe produces one block; harvesting yields the block itself, and unpacking either block returns two chips.

See the [import architecture](OUTER-IMPORT.md) for the original Outer source.

Any Number Stone crafts one-way into one cobblestone. The basic enhancement table uses one base Ordinal Crystal. The Advanced table costs the Basic table plus eight base Ordinal Crystals; the Ultimate table costs the Advanced table plus eight Ordinal Core Lv1. Neither needs biome-specific cores.

## Underworld regions

The Guogao Underworld remains one dimension, with Guogao Dreadwood, Misaligned Escarpments and Silent Mire on the surface. The forest retains its large upright/inverted conifers and vines. The cliffs pair recognizable structures whose corresponding levels fail to line up. The mire has water at Y0 and sparse, bottom-rooted cone skeletons. Descending Chain Caverns inside mountains connect repeated, increasingly nested chamber motifs through downhill passages. These are finite explorable landscapes, not an infinite generation system.

The final giant tree still stands in natural large lakes, averaging roughly one landmark per 2 km² across the dimension. Core displays and chest rewards follow the 0.5.5 rules above. New terrain applies to newly generated chunks only.

Core inventory icons remain simplified; held, dropped and framed cores use their actual static 3D shapes. Lv3 manuscript sprint flight now uses 4× normal speed on both axes in Inner/Underworld realms, and 2× outside.

## High-cliff giant descent chains

Underworld cliffs carry giant diagonal chains from actual rims at Y250 or higher down to the valley floor. Misaligned Escarpments have higher natural terraces; existing lake and giant-tree site rules remain. Alternating hollow links interlock, with pointed ends suggesting a descending sequence of greater-than signs. Both ends anchor into rock; the first link may be partly embedded in the rim while the remaining body stays exposed. Neighboring chains, large trees, vines and paired tier structures keep clear of each complete chain. Underground Descending Chain Caverns remain. This scenery applies only to newly generated chunks; existing chains are not rebuilt.

## Survival guide advancements

The Guogaology directory root auto-completes on joining and uses the Mod logo. Into the Outer Realm uses the cake-and-apple emblem. The actual journey begins with Into the Outer Realm. First entering each realm explains its gate; return gates still credit their activator. First Ω ore/mineral precedes Inner in the guide. Number tools, computing and Ordinal Crystal progression belong under Inner.

Eight thematic branches start with the seven Inner biomes and the Underworld dimension. Each divides into representative materials → core Lv1 → Lv2 → Lv3, and a separate megastructure visit. Titles reflect core capabilities, such as Boundary's A Gentle Landing → Above the Ground → Beyond the Boundary. Acquisition completes the milestone; socketing into the proper carrier activates the effects. LHO explains the base crystal's 5×5×5 stabilization and material color changes. Enter the actual built space to complete each megastructure; no chest is required, and each has its own architectural icon. Extra milestones cover eating Guogao, playing a Laver table, and filling all 38 sockets of four worn Ω armor pieces plus an Ω Manuscript with compatible maximum-grade cores. These do not gate gameplay, enforce order, or replace vanilla advancements. Full list: [Survival guide advancements](ADVANCEMENTS-057.en.md).
