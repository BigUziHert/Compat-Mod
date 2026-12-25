# 1.2.31 development build

The earlier tests issued fixed destinations before physics advanced. To reproduce the wheat report, the new test moved an actual client player with movement input and gave the player wheat in the main hand. A cow started eight blocks away and chose its own routes through Minecraft's `TemptGoal`. No probe code set the cow's destination, yaw or walking speed. The tests used isolated integrated servers with the same 25 × 25 deck, shaders and pack setup as 1.2.30.

The first course combined a parked approach, straight travel, turns, reversals, a fast turn, putting the wheat away and holding it again. The second course used a rectangular walking route while the ship travelled at 95.57 blocks per second and turned at about 46° per second in both directions. The controlled comparisons disabled random strolls. The server logged the first path node, deck-relative positions, active wheat checks and body and head direction. The client logged interpolated angles at render time.

Version 1.2.30 could start a path 5.35 blocks away from the cow. The first correction aligned the cow and player with the deck but occasionally sent the cow back toward the center of its own starting block. One recorded replanning event put that center 0.494 blocks behind the cow, outside the ordinary 0.45-block waypoint tolerance. Version 1.2.31 skips an already occupied starting point on a multi-point food-following route.

| Controlled wheat-following measurement | 1.2.30 | 1.2.31 |
| --- | ---: | ---: |
| Largest separation at high speed on the first course | 7.46 blocks | 2.74 blocks |
| Largest error between cow and first route point on the first course | 5.35 blocks | 0.61 blocks |
| Largest server body turn in 20 ticks on the first course | 717° | 240° |
| Largest rendered body turn in 20 client ticks on the first course | 378° | 239° |
| Largest separation on the high-speed rectangular route | 9.25 blocks | 3.84 blocks |
| Largest server body turn in 20 ticks on the rectangular route | 300° | 117° |
| Wheat goal updates over 825 ticks on the rectangular route | 197 | 412 |

Turn measurements subtract ship yaw and unwrap successive angles. The observation windows start after approach and end before putting away the wheat. The goal normally updates every other tick. Both 1.2.31 trials kept the cow and player attached for all 1,100 ticks each. The cow stopped pursuing the player when the wheat was removed and resumed after it was held again. The tests used one player on an open deck and did not cover a dedicated server.

With normal wandering enabled and the turn direction reversed, the cow stayed within 2.97 blocks for the 825-tick high-speed follow. The ship turned at about 49° per second. The cow remained on the deck, stopped following when the player put the wheat away and followed again when the player held it out.

All 306 JUnit tests passed. The production jar is `emf-attachments-compat-1.21.1-1.2.31.jar`, SHA-256 `acbd7151fd4123789259a2d30d65ab4cc7464e87f9fd010da2ac371d84ccad59`.

# 1.2.30 development build

The December 23 rotation tests used a 25 × 25 Sable 2.0.7 plank deck on disposable NeoForge 21.1.268 integrated servers. The pack supplied Alex's Mobs 2.3.0, Naturalist 2.0.7, Entity Culling 1.12.3, Responsive Knockback 1.1 and Complementary Unbound r5.10.1 with Euphoria Patches 1.11.7. The test copies added the missing Titam Library 1.0.4 and disabled automatic Ragdoll Reactions. The ship reached 95.57 blocks per second at a target of 96. The camera looked away and back while the deck turned, then the ship reversed its turn before braking.

The server recorded facing, body and head angles separately from deck position. The client recorded the interpolated angles, actual draw positions and non-shadow renderer returns. The subjects were a chested, riderless Alex's Mobs trader elephant, a Naturalist elephant, an Alex's Mobs grizzly, a cow and an ordinary armor stand.

| Measurement during the first 207° turn | 1.2.29 | 1.2.30 |
| --- | ---: | ---: |
| Largest change in idle body direction relative to the deck on the server | 179.25° | Below 0.01° |
| Median apparent difference after looking back, across the five subjects | 141.1° | 2.5° to 2.6° |

The controlled runs removed competing goals, then used the mobs' own movement and look controls. All four mobs walked 2.82 to 3.30 blocks during the 207° trial and 2.62 to 3.50 blocks on a continuous crossing with a 314° turn in the opposite direction. They looked left and right independently. The armor stand stayed within 0.001 block of its original deck location. Normal client interpolation accounts for a small delay during turns. All five subjects rendered in all 478 and 494 high-speed frames facing the deck, respectively.

With all goals enabled, the first trial ran out of heap in Alex's Mobs when a random stroll mixed world and ship coordinates. The corrected build completed a 632-tick trial with unrestricted goals. Each mob independently selected paths and all five subjects rendered in all 642 high-speed frames facing the deck.

A separate trial requested two paths per mob on the reversing ship. With only the crash fix, three mobs never finished the outbound path before the return request. Matching the waypoint to the deck pose at the start of the mob's tick let all four complete their outbound paths in 20 to 47 ticks. Both legs used normal path following without teleporting the mobs.

During one route trial the integrated server fell 9.46 seconds behind while several clients ran concurrently. The Naturalist elephant and cow each missed one draw and the armor stand missed two, affecting two of 700 frames. The entities stayed tracked and their invisibility flags stayed off. Repeating the same route in isolation gave identical server paths and all five subjects rendered in all 506 high-speed frames. The exact cause of the two missed frames remains unconfirmed.

Across the five final runs, all five subjects stayed on deck for all 2,672 server ticks. The trader elephant rendered in all 2,820 high-speed frames facing the deck. The cow's measured hitbox stayed at least 4.97 blocks inside the edge. These checks did not exercise a dedicated server or a particular helm.

All 297 JUnit tests passed. The production jar is `emf-attachments-compat-1.21.1-1.2.30.jar`, SHA-256 `14193d8cb20c2a165073014362d9ccf98997e185a6fbd0475f07b28cf253615f`.

# 1.2.29 development build

The 1.2.28 visibility checks missed a positioning error. The cow and armor stand were drawn beyond the right edge of the platform. The new check records the coordinates passed to the entity render dispatcher, adds the camera position and transforms the result back into deck coordinates using Sable's render pose for that frame. It compares the hitbox width against the deck boundaries and records the actual server positions independently.

The same 25 × 25 deck, five subjects, spawn coordinates, shader pack and 96-block/second target were used. The deck runs from −12.5 to +12.5 blocks along each horizontal axis. The cow started at +7 and the armor stand at +9.5. At cruising speed, each tick moved the deck about 4.795 blocks.

| Straight course, after looking back | Cow on server | Cow drawn | Armor stand drawn | Cow clearance from edge |
| --- | ---: | ---: | ---: | ---: |
| 1.2.28 | +9.527 | +14.321 | +14.294 | −2.271 |
| Packet correction alone | +9.527 | +9.527 | +9.5 | +2.523 |
| 1.2.29 | +7 | +7 | +9.5 | +5.05 |

The packet-only experiment showed the second issue. As the server updated each mob in turn, one mob's new world position could intersect a neighbor's previous position. The cow moved 2.527 blocks toward the armor stand even with zero walking speed. The final build checks contacts in a common deck pose before allowing that push.

The straight and reversing courses kept all five entities on board for 455 and 665 server ticks. They rendered in all 300 and 381 high-speed frames facing the deck, respectively. No measured hitbox crossed the edge during either course. The largest deviation from an assigned position was below 0.001 block, including during braking and rotation. These measurements used disposable integrated servers with automatic Ragdoll Reactions disabled. They do not cover a live dedicated server or keep a mob aboard if its server chunk stops ticking.

A third run through terrain without preloading passed all 214 high-speed frames facing the deck. Across the three runs with Responsive Knockback, each subject appeared in all 895 high-speed frames facing the deck. A separate control without Responsive Knockback retained Sable's original packet code and passed 216 such frames. Two additional cows placed half a block apart pushed apart naturally on the moving and stopped deck in both controls.

All 289 JUnit tests passed. The production jar is `emf-attachments-compat-1.21.1-1.2.29.jar`, SHA-256 `3eacf1d94013e0d6d3298b193ff9add0ba4c01e1727aaf126dcd78d0d7bb82ff`.

# 1.2.28 development build

The December 20 high-speed test used an offline integrated server and a 25 × 25 plank deck driven through Sable's physics pipeline. It used the Enhanced Vanilla client mods, Sable 2.0.7, Entity Culling 1.12.3, the pack's Complementary Unbound shaders and the same disposable Titam Library dependency as 1.2.27. The camera faced across the deck, turned 180 degrees while moving and looked back before braking. The test then stopped, translated slowly and rotated the deck. It did not exercise a dedicated server or a particular Aeronautics helm.

The server spawned a riderless Alex's Mobs 2.3.0 elephant with `Trader:1b`, `Chested:1b` and `Carpet:-1`, a Naturalist 2.0.7 elephant, an Alex's Mobs grizzly, a cow and an armor stand. The fixture set movement speed to zero and removed random stroll goals for the controlled comparisons. It retained gravity and normal ship collisions. Server observations measured attachment separately from client positions and non-shadow renderer returns. Frame counts use the camera direction set before each frame.

On the preloaded straight course, both builds kept all five subjects aboard for all 455 server ticks. After the camera turned away, 1.2.27 left the trader elephant's client position up to 339 blocks behind its projected deck position during the return view. All five entities were missing from every frame after looking back, even after braking. The 1.2.28 screenshots show the blue trader canopy and empty seat.

| Build and route at about 95.6 blocks/second | Frames drawn per subject before turning away | Facing away | After looking back |
| --- | --- | --- | --- |
| 1.2.27 straight, preloaded | 122/122 | 0/76 | 0/96 |
| 1.2.28 straight, preloaded | 63/63 | 0/57 | 104/104 |
| 1.2.28 straight, no preload | 103/103 | 0/76 | 112/112 |
| 1.2.28 repeated direction changes in loaded terrain | 291/291 | 0/207 | 225/225 |

On the three completed 1.2.28 courses, each subject rendered in all 898 high-speed frames facing the deck. The riderless elephant remained attached for all 1,575 server ticks. The repeated course moved back and forth across 124 blocks. On 1.2.27 the trader elephant reappeared there, but the grizzly appeared in only 191 of 225 return-view frames and the armor stand in 125.

The earlier, longer streaming runs with the installed 1.2.26 and with the compatibility mod removed exposed a separate failure. The server left the elephant behind as the deck moved into new terrain. In both runs it lost contact with the deck and fell to the ground. A client position correction cannot recover an entity the server has left behind.

The initial preloading attempts exhausted the 6 GB test heap. The completed comparison used 10–12 GB and a shorter straight course. Disabling all AI prevented boarding, so those trials were discarded. Automatic Ragdoll Reactions threw the camera off the deck during an initial reversal test. The repeat, straight baseline and no-preload comparison disabled that reaction in their test copies. The camera stayed attached in every tabulated run.

The production jar is `emf-attachments-compat-1.21.1-1.2.28.jar`, SHA-256 `52a4fd75fb636091f397a5a004ba45f4fab1fa32212a435fccba9572ff5a2333`. All 282 JUnit tests and all 34 transformed-class checks passed. The natural and injected player controls passed across 6,990 observations in separate clients. The injected audit now also records 62 cow ticks covering a pending position, a moving deck while hidden, the tick clearing the old attachment and resumed ordinary tick culling. All 62 passed.

# 1.2.27 development build

The December 20 Enhanced Vanilla client log showed 1.2.26 skipping the invisible equipment hook on EMF 3.3.17. The Sable version check also kept 2.0.7 on full ticks. Version 1.2.27 enables the existing code for these versions. The disposable clients included [Titam Library 1.0.4](https://www.curseforge.com/minecraft/mc-mods/titam-library/files/10400882) because NeoForge rejected the supplied Aeronautics Curios 2.4 jar without its required `titamlib` dependency.

The production jar is `emf-attachments-compat-1.21.1-1.2.27.jar`, SHA-256 `e05ce99b2b26c3effc2d9d8b25faff07dcb66f5b04d268dfd792c5c899b5b75f`. Java 21 built the mod, test harness and performance harness against NeoForge 21.1.268. The Minecraft 1.21.1 clients ran on Java 25 with the same NeoForge version.

| Check | Result |
| --- | --- |
| JUnit | 280 passed, zero skipped |
| NeoForge mixin application | All 53 eligible target pairs applied without FirstPerson and all 75 with FirstPerson 2.7.3. The optional FirstPerson run covered mixin application only. The 1.2.26 control enabled 50 pairs without FirstPerson. |
| EMF 3.3.17, ETF 7.2.11 and Fresh Player | With Complementary Unbound r5.10.1 and Euphoria Patches 1.11.7, all 167 scarf frames and 168 vanilla invisibility frames updated the player pose and emitted zero body vertices. Backpack and Power Glove torso yaw matched the armor throughout. Body rendering returned after both effects. |
| Sable 2.0.7 and Entity Culling 1.12.3 | All 34 transformed-class checks passed. The natural occlusion and injected control suites passed 69 and 54 checks across 5,295 and 1,695 tick observations respectively. They recorded 630 hidden reduced ticks and verified interpolation, reentry, detachment and cleanup after platform removal. |

In the first local third-person run the scarf worked for 129 hidden frames, then a fall triggered a ragdoll during the vanilla invisibility stage. The complete measurements above come from a repeat with automatic Ragdoll Reactions disabled in that test copy only.

The moving-deck tests used remote-player clones on real Sable platforms. The Aeronautics Curios 2.4 goggles, Friends & Foes 5.0.9 totem and Simple Voice Chat 2.6.28 render targets matched the prior class files byte for byte. The update checks did not exercise a live dedicated server, every accessory, or voice transmission.

# 1.2.26 development build

The update audit used the Enhanced Vanilla client jars for NeoForge 21.1.268, including EMF 3.3.16, ETF 7.2.9, Entity Culling 1.12.3, Not Enough Animations 1.12.8, Friends & Foes 5.0.7 and The Bumblezone 7.20.2. The 1.2.25 client log recorded that the EMF invisible-equipment hook skipped 3.3.16. Its version check also kept Entity Culling 1.12.3 on the Sable full-tick fallback.

All 279 JUnit tests passed against the updated dependency jars. The EMF pose-only contract and Entity Culling's tick callback and interpolation injection passed the existing bytecode tests. NeoForge applied all 53 eligible mixin-target pairs with the pack's FirstPerson-absent setup and all 75 with FirstPerson 2.7.3 added. Both variants linked Sable's native reduced-tick callbacks. The full-pack launches reached mixin application before CodxLib's updater hit the local sandbox's loopback restriction.

Two disposable clients omitted CodxLib, Alex's Mobs and its two add-ons. Both completed resource loading and reproduced the native Sable link, including with Fresh Player resources loaded for the invisibility fixture. The integrated server hit the same loopback restriction before player join, leaving the in-world scarf and moving-deck sequences unverified on these versions.

The production jar is `emf-attachments-compat-1.21.1-1.2.26.jar`, SHA-256 `afb739383733d5fcfd722e5cb334461cb62419f2df82a05b29395794d34622d1`. Java 21 compiled the sources with the cached NeoForge 21.1.267 development artifacts. Gradle packaged those class files, and the runtime checks used NeoForge 21.1.268.

# 1.2.25 development build

## WATUT on ship beds

A Minecraft 1.21.1 client slept in real beds on an integrated NeoForge 21.1.267 server. The test opened Minecraft's bed chat, typed into it and measured WATUT 1.2.7's emitted quad against the rendered player, using WATUT's own offset for that tick. It covered north-, east-, south- and west-facing ship beds, a ground bed, manual wake and automatic wake at dawn.

With Sable 2.0.6, a player can remain asleep in a ship bed while the client has no current deck contact. Minecraft then interpolates the player's world position each frame. In the rotating and translating test, the 1.2.24 indicator jumped up to 11.74 blocks relative to the player. Across 2,609 samples on 1.2.25, the largest position error was under 0.000005 blocks. Both wake paths cleared the indicator.

A second run drove the ship with Sable's linear and angular velocities. It included rapid banking, entry into an already moving bed and automatic wake at dawn. The largest WATUT error relative to the rendered sleeper fell from 5.176 blocks on 1.2.24 to under 0.000001 blocks across 1,827 samples on 1.2.25. The focused-chat and typing indicators kept their native orientation.

The sleeping player itself could drift away from the mattress during sharp turns. A control with the compatibility mod removed also reproduced the drift and an early wake. One 1.2.25 run woke early and the repeat completed all seven cases. During steady, straight flight at 12 blocks per second the sleeper maintained the same vertical offset from the bed as on the ground. These tests used real Sable ship physics in a disposable world with controlled motion.

A separate observer test used a remote sleeping player and controlled movement packets. Across 900 ship-bed samples per build the largest typing-indicator error fell from 3.1081 blocks to under 0.000002 blocks. The standing-deck, seat and ground regression run also passed all 252 WATUT position checks.

## Simple Voice Chat on ship beds

Simple Voice Chat 2.6.27's speaker icon matched the native name tag in all 257 draws on both 1.2.24 and 1.2.25. These included 160 ship-bed draws across four bed directions, changing pitch, yaw and roll, and five frame fractions. The other draws covered ground beds, waking and riding after waking. The test supplied the speaker state and measured both quads in the native name-tag render event. It did not transmit audio.

All 279 JUnit tests passed. The tested jar was `emf-attachments-compat-1.21.1-1.2.25.jar`, SHA-256 `ed5eb37bacd5b27303ba0bf44a32539e60dc2dd9d0a6d73d4f200d6b1cf57a24`.

# 1.2.24 development build

An isolated Minecraft 1.21.1 client on NeoForge 21.1.267 ran the installed WATUT 1.2.7, Sable 2.0.6 and Simple Voice Chat 2.6.27 renderers. The test moved and rotated a Sable sublevel carrying a remote-player clone. It compared the vertices emitted by each UI renderer with the player or name tag drawn in the same frame.

| Shared UI | Largest baseline error | Largest error with 1.2.24 |
| --- | ---: | ---: |
| WATUT inventory, typing and miscellaneous screen (map route), standing on deck | 4.6411 blocks | < 0.000001 blocks |
| Same WATUT screens, riding a seat on the turning ship | 4.5163 blocks | < 0.000002 blocks |
| Simple Voice Chat speaker icon, mounted and banking | 0.7489 blocks | < 0.000001 blocks |

The WATUT comparison sampled seven fractions of a tick, including both endpoints, for 252 observations per build across deck, seat and ground cases. The speaker check compared all four icon corners with the name-tag plane at four ship poses and four unmounted control poses. The fixture supplied screen and speaking states directly. Opening the actual map and transmitting audio in multiplayer were outside this test.

All 279 JUnit tests passed. The tested production jar was `emf-attachments-compat-1.21.1-1.2.24.jar`, SHA-256 `af766f07f5acf7d48f481e329a8918605f60eecd954b3471ddce4d6a5bcf4469`.

# Release 1.2.23

The November 29, 2026 stable release packages the corrected 1.2.15 backport for Minecraft 1.21.1 on NeoForge. The production file is `emf-attachments-compat-1.21.1-1.2.23.jar`, SHA-256 `96b9a918267927a87f2b752f9d5b89cad0f021be1033990a7c3861e0027dabd1`. Both the production mod and the developer test harness report version `1.2.23`.

The gameplay runs below used the corrected candidate named `1.2.15-backport.1`, SHA-256 `41065869a1c0ae60c699dfc96e22e9808d6a58ca01202d80f793e2ead1496614`. An entry-by-entry comparison with the release jar found the same 158 entry names and identical bytes for all 139 class files. Only `META-INF/neoforge.mods.toml` differed, in its version and line endings.

| Candidate gameplay on NeoForge 21.1.267 | Result |
| --- | --- |
| Scarf and vanilla invisibility on EMF 3.3.14 | Two clients on a dedicated server passed all 112 checks. The wearer's armor and equipped accessories animated in all 880 invisible frames across both views. |
| Player ragdolls on Sable: Ragdolls 0.7.5 | Eleven captures verified knockdown, equipment visibility, and restoration of inventory and camera after revival with RagRevival 1.6.1. The 0.7.5 loader also restored player-ragdoll equipment written by 0.7.2. |
| Fresh Animations on a zombie and a cow | The glass renderer ran 431 times with the earlier build and zero times with the corrected candidate on Ragdolls 0.7.5. Both mobs retained all six visible body parts. [Upstream issue #95](https://github.com/Leo-T22/sable-player-ragdoll/issues/95) |
| Artifice 1.1.0 flintlock regression | First-person rendering with a Power Glove passed on both 1.1.0 and the pack's 1.2.0. |

The release build reran all 267 JUnit tests with zero failures, errors or skips. The candidate also passed the same suite against the supplied archive dependencies. The detailed historical records below reference evidence files retained in the development workspace.

# 1.2.15-backport.1

## Sable: Ragdolls 0.7.5 and the November 29 review fixes

The corrected production jar has SHA-256 `41065869a1c0ae60c699dfc96e22e9808d6a58ca01202d80f793e2ead1496614`. With the supplied pack on NeoForge 21.1.267, Ragdolls 0.7.5, Ragdoll Reactions 0.7.0 and RagRevival 1.6.1 completed a player knockdown and recovery, including normal and cosmetic equipment visibility and inventory and camera restoration. All 267 unit tests passed on both the developer and archived compile dependencies. The final JVM classes contained all 48 expected mixin/target pairs for the 0.7.5 pack. [Upgrade gameplay](verification/1.2.15-backport.1/ragdolls-0.7.5-upgrade/REPORT.md) · [Review fixes and tests](verification/1.2.15-backport.1/ragdolls-0.7.5-and-review-fixes/REPORT.md)

Fresh Animations reproduced the light-blue glass bug on a zombie and a cow. On 0.7.5 the original build generated an empty physics part for each mob and drew glass 431 times. The corrected build created just the six visible body parts per mob and recorded zero glass draws. The same fix passed on the reporter's 0.8.1 stack. [Issue #95 reproduction and controls](verification/1.2.15-backport.1/issue-95/REPORT.md)

The 0.7.5 dedicated server and two EMF 3.3.14 clients passed 112/112 gameplay checks with the pack's impact-ragdoll settings enabled. The wearer and the observer each recorded 220/220 animated frames with the active scarf and 220/220 with vanilla invisibility. The two armor pieces and equipped accessories followed the animated torso while the player skin stayed hidden. The separate Artifice 1.1.0 flintlock regression test that previously crashed also passed, along with the archived Artifice 1.2.0 control. [Frame measurements](verification/1.2.15-backport.1/ragdolls-0.7.5-and-review-fixes/default-settings/measurements.json) · [Artifice captures](verification/1.2.15-backport.1/ragdolls-0.7.5-and-review-fixes/artifice/1.1.0-gameplay.json)

## Invisible equipment on EMF 3.3.14

The original backport in the supplied client ZIP froze the visible equipment pose while the player walked under either the Artifacts Scarf of Invisibility or vanilla invisibility. The first EMF 3.3.14 correction enabled the existing pose hook. That build had SHA-256 `4281135f9a0e0a443864a3a0fcda1cbaa80670b056774488c0282a29869724ed` and carried the version `1.2.15-backport.1`.

| Source and view | Animated frames with the original jar | Animated frames with the updated jar |
| --- | ---: | ---: |
| Scarf, wearer in rear third person | 0/209 | 195/195 |
| Scarf, second client | 0/197 | 220/220 |
| Vanilla effect, wearer in rear third person | 0/220 | 220/220 |
| Vanilla effect, second client | 0/220 | 220/220 |

The chestplate and leggings followed the moving player pose. The measured backpack, Power Glove and equipped scarf torso rotations matched the armor. Both clients recorded zero skin vertices during invisibility and visible skin after recovery. The dedicated server ran the 230 supplied active jars plus a test observer. The two clients used the combined archive files, test instrumentation and NeoForge 21.1.267. Both runs disabled impact ragdolls to keep the test's between-stage teleports from launching the wearer. With the original impact settings and a continuous walk, the patched jar passed all 112 gameplay checks. The scarf animated on 220/220 wearer frames and 174/174 second-client frames, and vanilla invisibility animated on 220/220 frames in each view. All 194 unit tests passed, including a run with the supplied EMF and ETF versions. [Exact-pack test report and frame captures](verification/1.2.15-backport.1/emf-3.3.14/REPORT.md)

## Original backport verification on EMF 3.3.12

The build uses Minecraft 1.21.1 and NeoForge 21.1.264. All 194 JUnit tests passed, including both Entity Culling callback contracts, the 1.12.2 version gate, the invisible-player pose and optional EMF loading.

Compared with the original 1.2.15 JAR, 134 of the 136 existing class files are byte-identical. The only changes to existing classes are in the optional mixin selector and the reduced-tick version check. The one added class is the invisible-player layer pose hook. Its bytecode matches the 1.2.20-dev scarf fix. The only extra mixin registration is client-side.

The original backport JAR has SHA-256 `7d5afc8b50bcf85904ba36b4f069e3d3ccf29e44489dc861cf4760858aa1ae4f`. Both gameplay checks used disposable Minecraft 1.21.1 packs on NeoForge 21.1.265.

| Scenario | Result |
|---|---|
| Entity Culling 1.12.2 and Sable 2.0.6 | 69 natural-wall checks and 54 seeded stale-state checks passed across 6,990 tick observations. A real moving platform carried client-created remote players through occlusion, reentry, detachment and support removal. [Checks and raw observations](verification/1.2.15-backport.1/culling/REPORT.md) |
| Scarf of Invisibility and vanilla invisibility | On a dedicated server, the wearer in rear third person and a separate multiplayer observer each recorded a Fresh pose on 220/220 active-scarf frames. Armor, backpack and glove torso yaw matched, and the skin emitted zero vertices. Vanilla invisibility also passed, and removing the scarf restored visible skin. The private server used disabled impact-ragdoll settings. [Scarves, controls and raw frames](verification/1.2.15-backport.1/scarf/SCARF.md) |

[Production JAR comparison](verification/1.2.15-backport.1/artifact-comparison.json) · [Unit-test counts](verification/1.2.15-backport.1/unit-results.json)

# Version 1.2.15 verification record

## Entity Culling 1.12.1 follow-up — 2026-11-13

The installed NeoForge 1.21.1 Entity Culling **1.12.1** jar retains byte-identical tick/render mixins, culling helper and mixin configuration from 1.12.0. Its changed `CullTask` adds the custom culling API described in the [upstream release](https://github.com/tr7zw/EntityCulling/releases/tag/1.12.1). The production change extends the verified reduced-tick gate through 1.12.1, with Sable still restricted to 2.0.6. Tests accept both audited releases and reject 1.12.2 and 1.13.0.

The complete build and developer harness pass **191 unit tests**, with zero failures, errors or skips. Two fresh isolated Java 25/ZGC clients used the user's current mod/config/resource set, once with the user-installed **1.2.14** jar and once with the **1.2.15** candidate. Each captured **5,295 natural-wall/camera observations** and **1,695 injected-cull observations**. The candidate passes all **69 natural and 54 injected assertions**, including native interpolation, one tick-count advance, visible reentry, detachment, removed-support cleanup, native exemptions and fixture restoration. Stable hidden attachments recorded 420 reduced ticks in the natural run and 210 in the injected run, versus zero on 1.2.14. These are functional tick counts, not FPS measurements.

The installed 1.2.14 baseline loads and passes the other assertions, but fails removed-support stale-reference cleanup in both suites. Its version gate disables the bridge that requests the transition tick, while the historical fallback protects only live support. Both removal controls deliberately seed stale references once after removing a real Sable platform; this establishes a cleanup-policy gap, not an independently reproduced ordinary multiplayer unload bug. Extending the gate activates the existing transition handling and clears the seeded state in the candidate. Unverified later dependency versions still use the historical fallback and are not certified by this check.

All **34 structural checks** pass on freshly exported candidate classes: the bridge calls the three native Sable callbacks in their original order, the reduced hook runs only immediately before Entity Culling's single `aiStep`, normal full-tick callbacks remain, and render culling stays native. All **34 original PNGs** across the baseline and candidate were inspected for visibility, emergence/reentry and removal. This qualitative inspection does not establish pixel or accessory-detail equivalence. The two completed clients have no crash report or mixin-injection failure; unrelated pack/resource diagnostics remain in their logs.

The candidate is `build/libs/emf-attachments-compat-1.21.1-1.2.15.jar`, SHA-256 `ae999106405ee38c7453e9df7bed3a7c192b01a6bde998d64fae7130d10f4635`. The user's 1.2.14 installation was confirmed and preserved. All **1,306 source-pack files** in the rebased snapshot remain unchanged during accepted testing; the earlier user-driven 1.2.13-to-1.2.14 replacement is recorded separately. No candidate installation or push was performed.

Detailed local evidence is in [the follow-up report](verification/entityculling-1.12.1-1.2.15/REPORT.md) and `.local/entityculling-1.12.1-20261113/`. One abandoned preparation coincided with the user's install, and an earlier client hit a Create duplicate client-extension registration crash. Those attempts are preserved separately; the successful retry and candidate do not establish the cause of that isolated startup failure. The disposable options writer now explicitly uses UTF-8. These fixtures use client-only remote-player clones with packet-like targets in an integrated-server world, not independent multiplayer clients. No new FPS benchmark was run, and the Aether cape optimization from 1.2.14 is unchanged.

# Historical version 1.2.14 verification record

## Third-person accessory allocation investigation — 2026-11-12

A 30-second live Java 25 profile captured active player/accessory rendering after a report of sustained 220 to 160–180 FPS when entering third person. It identified repeated Aether cape lookups through accessory pose/skin queries: approximately 2.68 GB of sampled iterator-splitting allocations occurred in that branch. The initial allocation sample's lifetime carry-in was excluded and totals were checked against thread-allocation counter deltas. Sophisticated Backpacks accounted for 46 of 66 sampled accessory-dispatch stacks. This unmarked live capture has no matched first-person baseline and does not prove the cause of the whole FPS drop. [Profile and limitations](verification/accessory-fps-1.2.14/PROFILE.md)

The candidate changes only the parallel flag at Aether's two native cape searches when both fetched cape inventories contain at most one slot. Expanded inventories keep the original parallel behavior. No item results or render data are cached. The full build and developer harness compile successfully, and **191 unit tests pass**, with no failures, errors or skips. New tests cover the installed native call/local-variable contracts, equivalent zero/one-element results without iterator splitting, expanded-slot fallback and optional-mod/control gates. [Native verification and artifact](verification/accessory-fps-1.2.14/REPORT.md)

Two fresh disposable clients using the same production/probe/mod jars passed the same **12 native cape-selection checks**, with original inventory/settings restoration. Runtime bytecode verifies exactly two injected calls in the candidate and none in the focused native control. After 20,000 warmup calls, three 20,000-call windows measured median allocation **9,465.31 to 656 bytes per lookup**, a **93.07% reduction for this helper**. The checks ran on Java 21.0.7; the live profile used Java 25.0.3. Four zero/two-slot checks use synthetic native inventories rather than gameplay slot resizing. A rejected first candidate's startup error was corrected and is retained separately. These helper checks are separate from the gameplay measurements below.

The subsequent FPS comparison completed **four fresh Java 25/ZGC processes**, two per condition in native / optimized / optimized / native order. Both conditions used identical 1.2.14 production, benchmark and mod jars; only `emfattachments.aetherParallelCapeLookup` differed. Sixteen measured scenes produced **262,940 frames over 960.02 seconds**, with matched 1440p shader settings, world resets and camera/workload checks. FirstPerson was absent. [Raw statistics, repeat ranges and frame-time tails](verification/accessory-fps-1.2.14/fps-r4/fps-comparison.md)

| Third-person scene | Native parallel FPS | Optimized FPS | Change |
| --- | ---: | ---: | ---: |
| Ordinary ground | 239.61 | 270.21 | +12.77% |
| Moving deck | 235.91 | 258.79 | +9.70% |

The fixture matches the clarified equipment arrangement: cosmetic aviator goggles replace functional night-vision goggles in the same native hat slot, giving nine selected accessory renderers from ten equipped stacks. The separate helmet and other armor are Netherite, with representative gold Silence trim; the dyed Netherite backpack has no contents, upgrades or displayed items. All **16 original screenshots** were reviewed for consistent gear, camera and scene, with ambient mob positions varying. The 1% lows were mixed and rare stalls remain. These two repeats per condition support an improvement in this fixture, not a guarantee that the user's full multiplayer FPS drop is resolved. The user-instance audit passed unchanged; 1.2.13 remains installed. [Full verification and limits](verification/accessory-fps-1.2.14/REPORT.md)

# Historical version 1.2.13 verification record

## Mod update follow-up — 2026-11-12

Version 1.2.13 fixes the moved Entity Culling helper target and permits reduced ticks for stable remote Sable attachments with the verified Sable 2.0.6 / Entity Culling 1.12.0 pair. Missing or unverified native bridges retain the historical full-tick fallback. The comparison uses the same candidate jar in both modes; `-Demfattachments.sableFullTicks=true` selects the full-tick control. This is a client tick change; Sable's native movement callbacks and Entity Culling's render decisions remain in use.

The combined build passes **186 unit tests**, with main, developer harness and performance sources compiled against the updated mod set. Bytecode contracts cover both Entity Culling helper locations, the reduced tick's bookkeeping/interpolation order, the native Sable callback signatures, conservative version gates and bridge failure fallbacks. A disposable 1.2.11 startup reproduced the old required injection's zero-match failure with Ragdoll Revival omitted. The 1.2.13 candidate loads the complete updated set with Ragdoll Revival retained and completes the functional and performance runs.

| Check | Result and scope |
| --- | --- |
| Natural culling and injected stale-cull comparisons | **13,980 total observations**, 6,990 in each mode: 5,295 natural and 1,695 injected-cull observations per mode. Both comparisons pass, including movement/interpolation, visible reentry, pending attachments, detachment, removed supports, native exemptions and fixture restoration. Stable hidden players use reduced ticks; interpolation and tick-count advancement occur once. |
| Actual runtime weaving | **Nine structural checks passed** against fresh exported classes. The maintenance bridge calls the same three Sable callbacks in native order. The reduced-tick hook has one caller, inside Entity Culling's `basicTick` immediately before the single virtual `aiStep`. Normal full-tick hooks remain once each, and render culling is unchanged. |
| Matched performance comparison | **Four valid JVM runs**, two per mode, with an independent review of run identity and raw evidence. Each run measures eight and 24 equipped players in visible and wall-occluded moving-deck scenes. |
| Visual inspection | **Nine natural-scene PNGs and all 16 performance PNGs** reviewed. Numerical tick/position checks and image inspection are separate evidence; render counters alone do not establish visual correctness. |

The following values are the median of the two per-run mean FPS measurements in each mode:

| Scene | Full ticks | Reduced ticks | Change |
| --- | ---: | ---: | ---: |
| 8 visible equipped players | 144.23 | 143.20 | -0.72% |
| 24 visible equipped players | 71.35 | 71.37 | +0.03% |
| 8 hidden equipped players | 296.44 | 304.65 | +2.77% |
| 24 hidden equipped players | 271.09 | 280.23 | +3.37% |

These are modest improvements in the hidden-player scenes; two repeats per mode do not establish a universal FPS gain. The fixture uses offline client-only `RemotePlayer` clones, packet-like interpolation targets and a real Sable platform in an integrated-server world. It does not reproduce independent multiplayer clients, network delivery, or Ragdoll Revival gameplay. Full-tick-only behavior from every other installed mod on the first visible reentry frame is outside this focused coverage.

The [1.2.13 verification report](verification/sable-reduced-1.2.13/REPORT.md) records the candidate and detailed results. Raw comparisons are under `.local/sable-reduced-tick-20261112/`: `natural-comparison.json`, `injected-comparison.json`, `performance-comparison.json`, `performance-independent-review.json` and `woven-scope-r1.json`. The supplied CurseForge instance remained read-only: **1,305 hashed source-pack files are unchanged**, and the candidate was not installed. All gameplay work ran in disposable repository-local clients.

# Historical version 1.2.12 verification record

## Initial static mod update audit — 2026-11-12

With installed Ragdoll Reactions 0.8.0, Sable Player Ragdoll 0.8.1 and Entity Culling 1.12.0, the updated source passes **179 tests**, with zero failures, errors or skips. Two new tests compare the compiled tick injection targets with actual 1.12.0 and archived 1.11.3 callback bytecode, requiring exactly one match. Main sources, the test harness and all performance sources compile against the updated pack. The harness/performance compilation initially reproduced the moved-helper import failure and passes after the import correction.

The initial production candidate was `build/update-audit-20261112/libs/emf-attachments-compat-1.21.1-1.2.12.jar`; the separately named test-harness artifact is for development only. That static audit preserved the earlier `build/libs` artifacts and the user's installed 1.2.11 jar. It did not include a new game startup, visual/gameplay test, installation or push. Subsequent runtime and reduced-tick results belong to the 1.2.13 record above; the earlier runtime results below apply to their recorded artifacts. Local dependency hashes and test counts for this initial stage are in `.local/update-audit-20261112/checks.json`.

## November 11 overlap verification

The November 11 overlap follow-up removes our added crouched-combat Y offset whenever the verified Core 2.3.2+ crouch normalizer is active. For Core 2.4.0+, it replaces our full Sable motion correction with a narrow Fresh history precision guard. Core absence, older versions and live feature/global switches are covered by fallback/linkage tests.

`build testModJar` passes **177 tests**, with zero failures, errors or skips. Thirty-four new tests execute installed Core/Better Combat/PlayerAnimator instructions, exercise optional API guards, and check the narrow precision behavior and absence of legacy matrix allocation on that path. Combat tests show that Core cancels the extra Y offset, but does not replace our root/torso rotation correction. Gun tests show that Core has no native Artifice pose producer and that its generic restoration differs in offset, visibility, body-follow and reload timing. They also reproduce Core's shared interpolation history across views. The bytecode tests control environment inputs; they do not claim pixel equivalence or FPS results. [Build evidence](verification/overlap-audit-1.2.12/final-r1/build.json)

The final isolated updated-suite client completes **22 native combat cases**, **88 captures** and **1,550 matching local-body/PAL/Core render observations**, with settings restored and no test failures. The [matrix analysis](verification/overlap-audit-1.2.12/final-r1/combat-matrix-analysis.json) observes the old added Y offset becoming zero after Core, the candidate adding no offset, and the fallback remaining active with Core's global or crouch switch off. A root-rotation bypass remains visibly and numerically different after Core, supporting retention of that correction. Separate attacks are sampled at their native frame times; this is not a pixel-equality comparison. Missing-Core linkage is tested in the Java suite, rather than a separate live client in this follow-up.

The [three-way Sable comparison](verification/overlap-audit-1.2.12/sable-three-way-comparison.json) explains why the full 1.2.11 handoff was narrowed. With identical upstream jars and packs, disabling every history helper reproduced one local landing pulse at descent onset. The old full helper prevented it. The final precision-only path also prevents it, while recording **zero legacy deck-motion helper calls**. Its unchanged [52 telemetry checks](verification/overlap-audit-1.2.12/sable-final-telemetry-review.json) pass across **3,076 frames**, including genuine crouch/jump/landing controls and restoration. [Six selected original images](verification/overlap-audit-1.2.12/final-r1/sable-selected-visual-review.json) were reviewed separately; screenshots start after the short onset interval, so native render telemetry establishes that particular fix.

This Sable fixture uses third-person front, shaders, FirstPerson and a client-only remote player on a real Sable platform. It does not certify multiplayer packets, native hand rendering without FirstPerson, walking on a tilted deck, stairs or seated support transitions. The final jar is `emf-attachments-compat-1.21.1-1.2.12.jar`, SHA-256 `80c27d11a6948d4b5ac1a59ed68d474d99850fb3ae594bb8832bacf403094a72`. The user's installed mods are unchanged; this build has not been installed or pushed.

The [selected combat image review](verification/overlap-audit-1.2.12/final-r1/combat-selected-visual-review.json) identifies the intentionally bad `tilt_off` capture separately: its torso clips into the camera. That expected negative control supports keeping our tilt correction; it is not an accepted production result. The candidate captures retain the correction. The isolated client exited cleanly with no crash report; the one missing-class log diagnostic concerns optional Fernflower debug decompilation, not a failed game integration. [Final checks](verification/overlap-audit-1.2.12/final-r1/final-checks.json)

# Historical version 1.2.11 verification record

The EMF Compat Core 2.4.0 update owns Sable's animation-height correction. Version 1.2.11 skips all four legacy `SableFresh*` mixins when Core 2.4.0 or newer is discovered; the fallback remains available with older or absent Core. The [upstream audit](COMPATIBILITY.md#emf-compat-update-audit--2026-11-09) records the release and source comparisons.

`build testModJar` passes **143 unit tests**, with zero failures, errors or skips. FirstPerson 2.7.3 was supplied as a compile-only dependency from an existing disposable client because it is absent from the installed pack. The five new gate tests cover absent/2.3.2/2.4.0/2.4.1/2.10.0/3.0.0 Core, missing Sable or EMF, global disable and continued availability of unrelated integrations. [Build evidence](verification/emf-update-1.2.11/build.json)

Core's published 2.3.2 and 2.4.0 `PoseInterpolator`/`PartFade` classes are byte-identical, preserving the strict eight-field-read injection contract. The NEA bridge's published 1.2.1 and 1.2.2 jars have identical class contents. These checks justify retaining our first-person interpolation and NEA corrections; they do not certify all gameplay after the update. Historical Sable animation results below exercised our fallback, not Core 2.4.0's new height implementation.

The final production jar passes an isolated [four-view rendering smoke test](verification/optional-emf-1.2.11/emf-update-1-2-11-r1/optional-smoke.json): **1,201 world frames** with Core 2.4.0, Better Combat bridge 2.1.2, Carry On bridge 2.2.0, Create bridge 2.1.1, NEA bridge 1.2.2, Supplementaries bridge 1.1.2 and FirstPerson 2.7.3. The client exits cleanly with no crash report, fatal log entry or event-handler failure. [Collection checks](verification/optional-emf-1.2.11/emf-update-1-2-11-r1/collection.json)

[Mixin/export verification](verification/optional-emf-1.2.11/emf-update-1-2-11-r1/mixin-verification.json) confirms that all four legacy Sable height mixins are absent, the player has no legacy height storage, Core's steady-height hook is applied, and the separate sleeping/culling/combat/NEA hooks remain. The transformed interpolator contains all eight first-person history calls. This verifies discovery, transformation and ordinary-world rendering, not moving/tilted-deck animation quality or combat behavior. The installed pack, its configuration and user saves were not changed; 1.2.11 is built for installation separately.

# Historical version 1.2.10 verification record

The six-shooter uses the gun hand for reload and fire in both views. The build passes 138 unit tests. Sixteen in-game scenarios cover both dominant hands, first and third person, sprint reload, recoil, ammunition and projectile spawning. The flintlock and musket serve as two-hand reload controls. The same production jar passed with FirstPerson, EMF and Fresh Player enabled and with those rendering mods and packs removed. [Screenshots and verification](verification/artifice-1.2.10/REPORT.md)

# Historical version 1.2.9 verification record

Iron's Arms 'n Artifice compatibility and the reported ragdoll accessory duplicates are covered by the [focused verification report](verification/artifice-1.2.9/REPORT.md). All gameplay runs use disposable clients and an offline integrated-server world under this repository's `.local/artifice-1.2.9/` directory. The supplied CurseForge instance is read only for mod jars; no installation, configuration change or world change is made there.

The production build passes **133 unit tests**, with zero failures, errors or skips. [Build evidence](verification/artifice-1.2.9/build.json) binds the compiled jar and test results. Checks include actual optional API signatures, accessory transform/visibility restoration, native gun pose selection, head/paired-arm routing, nested geometry masks and optional-class loading without Iron/Better Combat/PlayerAnimator APIs.

The matrix covers all seven installed guns, first-person and front/rear third-person views, left-handed use, hidden and cosmetic accessories, walking, sprinting, crouching, reloads, sprinting during reload, Combat Roll and native ragdoll recovery, firing with server ammunition/projectile witnesses, and switching away/back. Focused ragdoll cases cover Whoopee Cushion in face and flexible anklet slots, hidden and cosmetic-only headwear, Snorkel replacement, running-shoes controls, Aether/Skyjade gloves, Onion Ring, paired claws and cosmetic Fire Gauntlet. Native gun comparisons omit this compatibility jar, EMF/ETF, optional animation mods and custom resource packs. FirstPerson is also tested with EMF present and absent, including straight-down views; the report distinguishes rejected candidates from accepted checks.

## Running the Artifice checks on the current version

Build with Java 21 and the optional FirstPerson API jar supplied through `-PfirstPersonJar=<absolute path>`:

```powershell
.\gradlew.bat build testModJar '-PfirstPersonJar=C:/path/to/firstperson-neoforge-2.7.3-mc1.21.1.jar'
python scripts/run_artifice_tests.py prepare --label example --firstperson C:/path/to/firstperson-neoforge-2.7.3-mc1.21.1.jar
Set-Content -LiteralPath '.local/artifice-1.2.10/example/.local/client/emfattachments-artifice-lifecycle.txt' -Value 'example' -Encoding ascii
python scripts/run_artifice_tests.py launch --label example
```

Preparation requires the existing disposable `.local/client` fixture and creates a new directory for every process. Omit `--firstperson` for the source mod list without FirstPerson; use `--no-emf` to omit EMF/ETF/EMF bridges and custom packs, or `--native-reference` for the native comparison without this compatibility jar and the listed optional animation mods. Do not point the fixture at the supplied CurseForge instance. The launcher uses `emfattachments.artificeOnly=true` to isolate these current probes from older developer sequences targeting earlier Sable APIs.

The trigger contains a unique report label followed optionally by `quick` (four pistol/rifle camera contexts), `cushion` (twelve focused ragdoll contexts), `down` (two first-person contexts at 90 degrees), `free` (thirteen pistol free-arm and control contexts), or `freecontrols` (two extra free-hand accessory contexts). No suffix runs the full 24-context gun matrix. Wait for `finished: true` in `emfattachments-tests/<report-label>/artifice-lifecycle-report.json`, then write `emfattachments-stop.txt` in that disposable client and collect after its normal shutdown:

```powershell
Set-Content -LiteralPath '.local/artifice-1.2.10/example/.local/client/emfattachments-stop.txt' -Value 'completed' -Encoding ascii
python scripts/run_artifice_tests.py collect --label example
python scripts/verify_artifice_tests.py verification/artifice-1.2.10/example/emfattachments-tests/example/artifice-lifecycle-report.json --fixed --output verification/artifice-1.2.10/example/checked-summary.json
```

For the pistol free arm, run both `free` and `freecontrols` for the same graphics setup, validate each with the lifecycle verifier above, then combine their reports:

```powershell
python scripts/verify_artifice_body_hands.py <free-report.json> --mask ownership --supplement <freecontrols-report.json> --output <body-checks.json>
```

The check compares physical gun hands with actual arm geometry and each hand's selected accessory. The flintlock gives the free arm to Iron during its two-handed reload; the six-shooter keeps it throughout its one-handed reload. The main fixture covers ordinary and steep-down views, both dominant hands, rifle, empty-hand and third-person controls. Artifacts' hand slot 0 follows the dominant hand. The supplemental fixture therefore hides or cosmetically replaces the item in slot 1 to test the free arm specifically. `--mask expected` is the historical all-hidden arm check, and `--mask observe` records offscreen geometry; neither establishes the free-arm requirement.

Omit `--fixed` when validating native/baseline gameplay. The lifecycle verifier is not the focused `cushion` verifier; those records need their physical-part vertex and image review. A raw `CAPTURED` status or passing gameplay assertions does not establish visual alignment: the straight-down FirstPerson regression was found by reviewing original images after the numerical checks passed. Evidence includes the production/harness hashes, actual runtime mod list, reports, original captures and unchanged-source-mod checks. These are functional single-player tests, not remote multiplayer or FPS certification.

## Historical version 1.2.8 verification

EMF is now an optional runtime dependency, with the existing 3.3.12 minimum retained when installed. This mod has no direct ETF dependency; EMF itself still requires a compatible ETF version. Independent fixes retain their original mod-presence checks, and the EMF integrations remain gated on EMF discovery.

The production build passes **95 unit tests**, including three new optional-dependency regressions. These inspect the actual metadata, traverse compiled production class references from all registered mixins and the entrypoint, and check that EMF-dependent hooks are skipped while independent fixes stay available with FirstPerson present or absent. The plugin's constructor seam changes only how the tests supply discovered mod IDs; production still reads NeoForge's discovered mod metadata. [Build evidence](verification/build-1.2.8.json).

Three fresh offline clients pass the [optional-dependency smoke checks](verification/optional-emf-1.2.8/REPORT.md): EMF/ETF absent, EMF/ETF present, and EMF/ETF absent with FirstPerson present. The same production bytes render 3,587 world frames across twelve camera views, with all twelve original screenshots reviewed. Native Warden helmet, Night Vision Goggles and Cross Necklace are equipped and synchronized. Each client shuts down normally with no crash report or failed event handler. These are loading/rendering smoke checks, not a full gameplay replay or FPS comparison; the user's disabled Fresh Player pack remains disabled, so the EMF-present run does not reverify Fresh Player animations. Other mods retain nonfatal pack diagnostics, including Supplementaries' optional missing-EMF class warning in absent runs.

[Installation verification](verification/optional-emf-1.2.8/installation.json) confirms the installed 1.2.8 jar matches all three tested copies. Only our production jar changed; all other mod files, user configuration and options retain their previous bytes. EMF and ETF remain disabled and FirstPerson remains absent. The previous 1.2.7 jar is backed up under `.local/installation-backup-20261031-082635/`. Restart Minecraft to load the update.

## Historical version 1.2.7 verification

The focused sleeping-bed comparison is recorded in [the 1.2.7 report](verification/sleeping-1.2.7/REPORT.md). Its separate developer trigger is `emfattachments-sable-sleep.txt`, containing a run label. It uses real Sable plot beds, native server sleep, body-orientation witnesses and actual accessory vertex counts, with original screenshots for visual review.

The final production build passes **92 unit tests**. Paired runtime runs with FirstPerson physically present and absent complete twelve scenarios each, producing **48 final original captures**, 152 body-orientation samples and 56 name-tag samples. Head filtering, non-head visibility, third-person goggles and actual Iris shadow preservation pass the recorded checks. Historical rejected candidate and fixture attempts remain in the evidence; only the two completed r3 runs are final paired release evidence. That sleeping verification did not include FPS measurements; the separate October 27 performance comparison is recorded below. The existing Sable Entity Culling class is unchanged.

Version 1.2.7 is installed with the same production bytes used by both final runs. [Installation verification](verification/sleeping-1.2.7/installation.json) confirms that only our production jar was replaced and FirstPerson remains absent. A Minecraft restart is required to load the update.

## Focused performance comparison — October 27

[The 1.2.7 performance report](verification/performance-1.2.7/REPORT.md) records six fresh-process runs with physical jar removal: 60 timed scenes, 334,915 frame intervals and 1,202.56 measured seconds. It covers ordinary ground, first/rear-third-person transitions, a moving Sable deck, untracked nearby views and a 24-player equipped crowd, with shader-on repeats and a shader-disabled diagnostic pair. FirstPerson is physically absent.

Shader-on third-person averages were 293.63 FPS removed versus 288.78 installed on the solo deck (−1.65%), and 52.87 versus 50.64 in the crowded deck scene (−4.21%). Large hitches also occurred with the jar removed. Repeat ranges, tails and timing before/after camera activation are documented; this does not establish a cause for the pauses observed in this test workload or certify the user's exact multiplayer/complex-ship scene. Production code and the user's installed files were unchanged.

## Historical version 1.2.6 verification

The focused native-hand work and its remaining limits are recorded in [the 1.2.6 report](verification/hand-scale-1.2.6/REPORT.md). The complete Java suite passes **86 tests** with the optional FirstPerson API supplied for compilation only. FirstPerson is physically absent from these runtime tests; the user's EMF animated-hand option and Better Combat arm visibility are retained.

The new Sable correction separates native hand history from world/shadow history. The Aether correction supplements only native first-person attack rendering; it does not change player scale, camera positioning, physics or gameplay. The reported third-person shrinking detachment was not reproduced in the isolated Simply Swords cases. On October 27, after release, the user reported that the Aether glove change also resolved that symptom in their gameplay; this is user confirmation, not an additional automated reproduction. The existing Sable Entity Culling class is byte-for-byte unchanged from 1.2.5. No new FPS benchmark is claimed for this release.

The developer harness now supports `aether`, `thirdperson`, `weapon=<id>`, `weaponstyles`, `phases`, `combo=<n>`, `armsoff` and `offhandoff` in `emfattachments-native-hand-accessories.txt`. `weaponstyles phases` captures six native Simply Swords representatives at full/half scale, including windup, strike and recovery. The two arm controls temporarily alter native Better Combat flags in memory and restore them. `firstperson` in `emfattachments-sable-deck.txt` tests six native deck/movement stages with separate hand/world/shadow telemetry. Raw capture status and generic missing-render diagnostics require review against the actual native render pass; they are not automatic visual verdicts.

## Historical version 1.2.5 verification

Version 1.2.5 replaces the broad Sable player culling exemption with an exemption only inside Entity Culling's client tick callback. Sable's normal tick can consume pending plot positions and update attachments while native render occlusion skips hidden player models and accessories. The existing moving-deck animation correction is unchanged. No camera, physics, networking or user configuration changes are involved.

The production jar is `emf-attachments-compat-1.21.1-1.2.5.jar`, SHA256 `dca5afa425392b3c2095e9e53de94c15b4df581d747425aa024f6a73b24e6058`. [Build evidence](verification/culling-1.2.5/build.json) records **18 passing focused Sable tests**. An earlier unfiltered test invocation encountered two unrelated missing optional FirstPerson API errors; it is not counted as a passing full suite. FirstPerson is physically absent from all current runtime tests, as requested. Its API was supplied only for compiling the separate developer harness.

| Check | Result and scope |
| --- | --- |
| Natural Entity Culling on a moving deck | **120 assertions passed** across nine stages: exposed translation, real wall occlusion, rotation/rocking, emergence, camera away/reentry, boarding, detachment and actual sub-level removal. The native culling worker runs without fixture writes to cull/force-visible flags. Hidden attached players retain 100/100 full ticks with 0/217 settled model returns. Exposed and reentry stages render normally. [Numerical review](verification/culling-1.2.5/natural-r1-review.json), [nine individually reviewed original images](verification/culling-1.2.5/natural-r1-visual-review.json). |
| Injected stale-cull controls | **47 assertions passed** across 20 rows, covering attached and pending-plot players, native exemptions, actual invisibility and ordinary/detached/unloaded controls. Full ticks recover Sable state; native hidden rendering remains suppressed after its force-visible grace expires. Clearing the flags restores rendering. [Numerical review](verification/culling-1.2.5/injected-r1-review.json), [eight individually reviewed original images](verification/culling-1.2.5/injected-r1-visual-review.json). |
| Actual woven hook scope | **17 bytecode checks passed** against fresh running-client exports: the resolver is called only through Entity Culling's tick callback, while `LevelRenderer` retains its native cull check and cancellation. Inspection of the installed helper and production targets separately confirms no global helper modification. [Scope audit](verification/culling-1.2.5/woven-scope.json). |

All native fixture restoration checks passed, including equipment, input, camera/FOV, blocks, witnesses and server state. The natural run also checks Fresh Player landing/sneak telemetry on models that actually render. These functional fixtures use an isolated integrated server, a real 121-block moving Sable platform and five client-only player witnesses. They do not reproduce two independent networked multiplayer clients or certify every possible invisibility cause.

The no-FirstPerson performance comparison completed **six fresh JVM runs, 48 scenes and 127,204 measured frames over 960.23 seconds**. The order was removed / 1.2.4 / 1.2.5 / 1.2.5 / 1.2.4 / removed, using identical current-pack mods, equipment, configuration, resource packs, shaders and restored world snapshots. The standalone developer fixture uses six loadouts containing 62 item IDs, native player/accessory render paths and real moving Sable decks. [Numerical comparison](verification/culling-1.2.5/performance/comparison.json) retains every repeat, frame interval, native coverage check, cleanup result and provenance record.

| Primary scene | Mod removed, mean FPS | 1.2.4, mean FPS | 1.2.5, mean FPS |
| --- | ---: | ---: | ---: |
| 8 equipped players walking on a moving deck | 127.60 | 128.37 | 128.35 |
| 24 equipped players walking on a moving deck | 64.11 | 63.92 | 64.80 |
| 8 equipped players hidden behind a real wall on the moving deck | 240.96 | 128.39 | 240.87 |

The hidden-player average recovers from 46.72% below the removed-mod baseline to 0.04% below it. Each of the eight 1.2.5 actors receives all 400 native full ticks per measurement, continues walking, and submits zero normal player/accessory renders. Version 1.2.4 ticks and renders them every measured frame; removing the mod suppresses both full ticks and rendering. This is a comparison of useful behavior and its cost, not a measurement of isolated hook overhead. Open-deck means are within 1.1% of the removed-mod baseline.

Tail latency is not identical: in the wall scene, pooled 1% lows are 130.04 / 64.73 / 118.85 FPS for removed / 1.2.4 / 1.2.5; p99 frame times are 6.54 / 13.01 / 6.98 ms. The new build retains necessary full player ticks, and two repeats do not establish zero overhead or solve every cause of multiplayer stutter. All scenes, repeat ranges, slow-frame counts and GPU snapshots remain available. The tests use native client-side player clones and an integrated server, so they omit real multiplayer networking, separate server-player simulation and skin downloads.

The first captured attempt was rejected for a real fixture cleanup defect: Sable's separate inherited velocity survived the observer's teleport, causing 0.1289 blocks of drift. The fixture now removes its support first, restores both vanilla and Sable movement, and verifies authoritative server state plus client convergence. A cleanup-only smoke test and all six accepted runs pass all eleven restoration checks. Iris also rewrites a timestamp comment in its shader settings; each accepted run starts from identical shader bytes, and post-run validation permits only that generated comment change. Rejected evidence and the original plan remain immutable; no rejected timings enter the comparison.

The [final performance review](verification/culling-1.2.5/performance/final-review.json) verifies all six report/manifests, the frozen sources, and all **48 individually reviewed original performance images**. Together with the functional views, this release has **65 reviewed original images**. Dense crowd overlap, small accessory details and the trader llamas crossing one candidate walking image remain explicit limits. See the [readable performance report](verification/culling-1.2.5/performance/REPORT.md).

Version 1.2.5 is installed in the supplied modpack. [Installation evidence](verification/culling-1.2.5/installation.json) verifies identical built/tested/installed bytes, exactly one production jar and no developer harness or FPM x Compat. All other mod files, all 434 configuration files, options and resource packs are unchanged; FirstPerson remains physically absent. The replaced 1.2.4 jar is backed up under `.local/installation-backup-20261026-100251/`. [Release integrity](verification/culling-1.2.5/release-integrity.json) binds the build, functional and performance evidence to the installed artifact. The updated jar loads on the next Minecraft launch.

# Historical version 1.2.4 verification record

This release addresses Fresh Player's repeated landing bend on moving Sable decks and Entity Culling's ability to suppress the full client ticks that Sable needs to update attached players. Both changes are client integrations. Physical movement, crouch input, server tracking, networking and actual invisibility are unchanged.

The production jar is `emf-attachments-compat-1.21.1-1.2.4.jar`, SHA256 `6aeec849c303a20a8cc100a44451963eca1fb46d47cd130a794a83c331dacff8`. [Build evidence](verification/build-1.2.4.json) records **80 passing JUnit tests**, including ten new animation-history/transform cases and eight new occlusion-policy cases. The only bundled dependency remains MixinSquared; Sable's companion API is compile-only. The developer harness is separate and is not installed for ordinary play.

[Installation evidence](verification/environment.json) confirms identical built/tested/installed bytes, exactly one production jar, all 434 user configuration files and options unchanged, and FirstPerson still physically disabled. The previous 1.2.3 jar is backed up under `.local/installation-backup-20261025-195852/`. The client must restart to load 1.2.4. The [final integrity audit](verification/sable/final-integrity.json) binds 223 source files, 6,121 native animation frames, 212 controlled occlusion assertions and 52 individually reviewed final images to this artifact.

Tests use the installed Sable 2.0.6, EMF 3.3.12, Fresh Animations Player Extension 1.1 and Entity Culling 1.11.3. The isolated integrated server creates and moves a real 121-block Sable platform. The local player is carried through native collisions; a client-only RemotePlayer is seeded once with native plot coordinates. The developer controller moves the platform through Sable's physics pipeline rather than constructing an Aeronautics aircraft. No user world or multiplayer server is used.

| Check | Result and scope |
| --- | --- |
| Old 1.2.3 animation reproduction | No-input local players remained physically standing and grounded, with all crouch flags false. Fresh Player nevertheless reset its landing timer 28 times during descent and 19 times during rocking. The remote clone also showed false bends. Both players remained visible naturally. [Baseline metrics](verification/sable/baseline-r2-metrics.json), [18 reviewed images](verification/sable/baseline-r2-visual-review.json). |
| Final animation, FirstPerson absent | Descent and rocking have zero false landing-timer resets and zero landing-bend amplitude for both players. Deliberate crouching, walking and a real jump/landing still execute. [Animation assertions](verification/sable/final-no-fpm-animation-review.json), [18 reviewed images](verification/sable/final-no-fpm-visual-review.json). |
| Final animation, FirstPerson installed | The same six-stage native sequence retains the corrected descent/rocking and deliberate crouch/jump controls. The camera remains third-person-front; this is mod-presence coverage, not an active first-person camera test. [Animation assertions](verification/sable/final-fpm-animation-review.json), [visual review](verification/sable/final-fpm-visual-review.json). |
| Injected stale-occlusion baseline | Explicitly forced stale Entity Culling flags block all 100 full ticks and all settled render attempts for attached/pending players, leaving their world position about 2.04 blocks behind the moving deck. Clearing the flags restores native ticking. This is a controlled causal reproduction, not natural multiplayer reproduction. [Baseline review](verification/sable/baseline-occlusion-review.json). |
| Final occlusion controls | Attached and pending-plot players retain every full tick and render attempt despite the injected flags. Ordinary players retain culling; actual invisible players retain hidden skin; detachment and real sub-level removal end the exception. Native exemptions remain intact. Each mode passes 106 assertions across 20 rows and eight reviewed images. [Without FirstPerson](verification/sable/final-no-fpm-occlusion-review.json), [with FirstPerson](verification/sable/final-fpm-occlusion-review.json). |

The actual two-client multiplayer disappearance was not reproduced. The patch corrects the demonstrated Entity Culling/Sable conflict, but does not claim to repair absent server packets or every other possible invisibility cause. Native frustum and depth tests remain enabled. Attached players can consume more tick/render work than when Entity Culling previously suppressed them; no FPS improvement is claimed.

The animation correction modifies only the two recognized Fresh Player position-history variables. It uses world-space displacement after subtracting platform movement, preserving units under deck rotation/scaling. The fixed 2 mm tolerance is per evaluated animation frame: it can also filter equally small genuine grounded height changes, and its temporal effect varies with frame rate. It does not change physical movement or globally suppress crouching. Frame, map, support and native LOD boundaries prevent duplicate or cached-render advancement.

Failed or incomplete development runs are retained rather than counted as passes: the first platform fixture spawned below its deck because of the plot's Y origin; an intermediate patch still allowed tiny rocking-contact bends; and the first injected-occlusion fixture had an injection-order issue in its recovery control. The accepted runs use corrected fixtures and preserve their report/artifact hashes. Current checks do not repeat every historical equipment or weapon replay.

# Historical version 1.2.3 verification record

This release corrects the Onion Ring and nine other Artifacts hand items when EMF/Fresh Animations animate Minecraft's native first-person hands. It snapshots the actual arm supplied by Accessories, applies that pose after Artifacts' native reset, and restores the shared accessory model after base/glow drawing. FirstPerson is optional. It also eliminates avoidable allocations in inactive FirstPerson arm-mask scopes and reuses immutable native arm-visibility results. The Tidal Claws exemption and Combat Roll behavior are unchanged.

The production jar is `emf-attachments-compat-1.21.1-1.2.3.jar`, SHA256 `5fbc1c218ad309c68d80bd1bb5e656ea66f6735a9dd6a1d0ae3f9cde633811cc`. [Build evidence](verification/build-1.2.3.json) records **62 passing tests**, with zero failures/errors/skips. The separate diagnostic harness is SHA256 `25d51ae09ef7373244b23a7f061f77929d6b76cac41a0611ed228903ef3a6f93`; it is not installed in the user pack.

[Historical installation evidence](verification/environment-1.2.3.json) confirms identical built/tested/installed bytes and exactly one production jar, with no FPM x Compat or harness. The user's physical FirstPerson absence was preserved, as were all nine tracked rendering/Better Combat configuration files, including visible combat arms and animated EMF hands. Version 1.2.2 was backed up under `.local/installation-backup-20261025-170625/`. That replacement required a client restart.

## Native animated hands and regression checks

The original disposable EMF configuration incorrectly had `preventFirstPersonHandAnimating=true`, while the user's value was `false`. That first run is retained as an [invalid reproduction](verification/onion-hand/baseline-r1-review.json), not a pass or evidence that animated hands worked. Both disposable copies were corrected; the launcher now refreshes only this explicit user setting during preparation. [Configuration audit](verification/onion-hand/retained-config-audit.json) also checks matching EMF/ETF/NEA options and active resource-pack bytes/order. The earlier historical runs are not retroactively certified with this setting.

| Check | Observed result and limits |
| --- | --- |
| Correct baseline, FirstPerson absent | Original 1.2.2 reproduced 12 mismatched Onion Ring draws in six contexts. Actual EMF source poses changed naturally while the ring stayed at its resting pose. All 12 original images reviewed; source and cleanup restored. [Baseline review](verification/onion-hand/baseline-r2-review.json). |
| Fixed native hand path, FirstPerson absent | Ten item IDs, both actual dominant-hand preferences, standing/crouching, and native Onion Ring swings: 42 contexts / 84 reviewed images. All 100 actual model-part draws (including glow layers) matched the source pose exactly; 7,488 finite vertices, no mismatches or source mutations, and all cleanup gates passed. Actual live skin was WIDE; both WIDE/SLIM installed meshes are covered separately by geometry tests. [Final review](verification/onion-hand/fixed-r1-review.json). |
| FirstPerson arm visibility | Eight native attack contexts / 96 reviewed images across Artifacts, Aether, Deep Aether and Cataclysm gloves, normal/half scale, skins, and native arms-on/off settings. Twenty active arms-off frames suppress the intended geometry; arms-on, F5 and recovery have no leaked mask. All frames retain one expected weapon draw, and all cleanup restores. Under-body F5 views and close native arms-on windups remain visually limited. [Arm review](verification/onion-hand/allocation-fpm-arm-policy-r1-review.json). |
| Ragdoll regression with FirstPerson | Sixteen helper controls preserve 96 selected-claw / zero opposite-claw vertices; 61 bridge checks and cleanup pass. Four images reviewed. The external image shows the paired claws attached; three first-person frames remain obscured by native bedrock overlays. [Claw review](verification/onion-hand/allocation-fpm-claws-r1-review.json). |

The ten hand items are Digging Claws, Feral Claws, Fire Gauntlet, Golden Hook, Onion Ring, Pickaxe Heater, Pocket Piston, Power Glove, Vampiric Glove and Withered Bracelet. These are actual empty-main-hand draws using both real dominant-arm preferences, not a fabricated empty-offhand render. This is bounded live coverage, not a replay of every weapon, ability, multiplayer skin or movement combination. [Integrity audit](verification/onion-hand/final-evidence-integrity.json) binds 196 unique reviewed baseline/final images, reports, archived artifacts and all 204 recorded source files.

## Performance evidence

A [reproducible allocation microbenchmark](verification/performance/inactive-scope-allocation-result.json) measures the inactive mask helper at 768 bytes per call before the change and zero steady-state bytes afterward, across three 100,000-call measurements after warmup. This is a helper allocation result, not an FPS benchmark. The affected render hooks require FirstPerson, so this cannot explain the reported stutter while FirstPerson is absent. [Independent source review](verification/performance/allocation-source-independent-review.json) checks nesting, identity matching and exception restoration.

The user's logs contain OpenGL VAO errors with and without FirstPerson. In the two-hour FirstPerson-absent session, those errors cluster in a short startup burst, so they do not establish the cause of sustained choppiness. No runtime error flood is attributed to this mod. The controlled nearby-player comparison is recorded separately from these logs and the allocation measurement.

Four accepted uncapped, VSync-off runs compare the **same 1.2.3 jar with all production mixins disabled versus enabled**, with FirstPerson absent and EMF hand animation enabled. The order is disabled/enabled/enabled/disabled, each with a fresh process and the same disposable-world snapshot. Both modes retain the same developer harness and non-mixin configuration/tick registration. Resolution is 1100×760, render/simulation distance 8, and each 0/8/24-player stage has 15 seconds of warmup plus 20 seconds of measurement.

| Visible empty-equipped player clones | Fixes disabled, combined average FPS | Fixes enabled, combined average FPS |
| --- | ---: | ---: |
| 0 | 338.57 | 328.72 |
| 8 | 234.93 | 231.07 |
| 24 | 148.78 | 148.41 |

[Comparison and reviewed images](verification/performance/crowd-abba-comparison.json): 57,226 accepted frames and 12 reviewed images; every requested clone was observed every measured frame. All cleanup gates passed. No accepted frame exceeded 33.3 ms, and the user's GL error flood was not reproduced. A first enabled attempt invalidated by camera movement is retained and excluded. Small background mobs/clouds varied, raw Iris properties timestamps changed despite the same selected shaderpack, and the final run's local WATUT idle state was not directly observed. Thus this is descriptive evidence that the large crowd cost persists without our fixes, not proof of zero overhead or an exact prediction for the user's fullscreen multiplayer session. Empty equipment, identical cached skins and client-only clones omit real server/network, equipment and skin-download work.

A separate 63-second [JFR profile](verification/performance/crowd-hooks-on-profile-r1-review.json) uses three 15-second measured windows and is excluded from the timing averages. It contains EMF/Iris animation and vertex work, Accessories processing and a WATUT regex-allocation lead. The full developer harness contributes unquantified wrapper overhead; inclusive stack presence is not self-time. Deep stacks are truncated, and native graphics boundaries do not reveal GPU causality. GC pause totals were 36.21/55.70/59.91 ms across the three windows, not evidence of the user's actual stutter source. No general FPS improvement or complete multiplayer-stutter fix is claimed.

# Historical version 1.2.2 verification record

This release addresses the Whoopee Cushion rendering twice in the Face slot during Ragdoll Revival and appearing despite the Accessories visibility toggle being off. The installed Accessories helper routes Face to the head, while the Curios helper otherwise treats this unknown slot as torso; stored ragdoll item snapshots also omit visibility flags. The correction aligns head-slot routing and reads the actual online owner's current visibility policy. A cosmetic replacement suppresses the functional fallback only after its matching cosmetic draw succeeds.

The production jar is `emf-attachments-compat-1.21.1-1.2.2.jar`, SHA256 `569cbb680399c56d2a6ead3aadec41084c8830685da5cdb6baf9ecf3dba4b470`. [Build evidence](verification/build-1.2.2.json) records **46 passing JUnit tests**, with no failures, errors or skipped tests. The final diagnostic harness is a separate jar, SHA256 `93a64a9992e469627ff1eabf3b4c02866a726baf59e6973836ca57890a3529c3`; it is never installed in the user's instance.

Version 1.2.2 was installed in the supplied modpack. [Historical installation evidence](verification/environment-1.2.2.json) confirms identical built/tested/installed bytes, exactly one compatibility jar, FirstPerson enabled, and no FPM x Compat or developer harness. At that installation, FirstPerson and all four Better Combat configuration files were unchanged from the start of that fix, including the requested visible-arms preference. The previous 1.2.1 jar is backed up under `.local/installation-backup-20261025-105046/`. [Release evidence](verification/release-1.2.2.json) binds the installation, backup and final verification records. The user client required a restart to load that replacement.

Tests use disposable offline clients with EMF 3.3.12, FA Player Extension 1.1, Artifacts 13.2.5, Accessories 1.1.0-beta.54, Accessories Compat Layer 0.1.13, Curios 9.5.1, Sable Player Ragdoll 0.7.2 and RagRevival 1.4.0. FirstPerson 2.7.3 is active in one client and physically absent in the other. The user's multiplayer client and world are not test fixtures. Better Combat's requested visible-arms setting stays enabled.

| Check | Evidence and limits |
| --- | --- |
| Baseline reproduction | The original 1.2.1 jar reproduces six native behavior failures in eleven captures: duplicate head/torso geometry, hidden stored items appearing, and functional/cosmetic overlap. The [baseline review](verification/revival-face/baseline-r1-review.json) retains these failures. |
| Actual Revival lifecycle, both FirstPerson modes | Eleven captures per mode use the native public down and revive APIs, native physical ragdoll/seat, and real server/client visibility synchronization. They cover visible, hidden before downing, hide/show during the same downed session, cosmetic-only and distinct cosmetic replacement, then revival. Visible Whoopee emits 48 vertices per head helper call with no torso/Curios duplicate; hidden Whoopee emits zero; the distinct snorkel cosmetic emits 72 with the functional Whoopee absent. Inventories, cosmetics, visibility, camera/input, downed state and seat restore. |
| Native helper regression, both modes | Each mode has 32 groups across all six physical parts: 18 asserted head-geometry groups, eight hand/feet negative controls compared against baseline, and six bounded Curios-only cosmetic diagnostics. Existing Hat groups and all hand/feet texture/path counts retain native behavior. Diagnostic-only cosmetic fallback groups are not claimed as a new Curios cosmetic-selection feature. |
| Paired claws, both modes | Sixteen transformed native helper controls per mode pass with 96 selected-claw vertices and zero opposite-claw vertices. The 61-check bridge ledger probe passes in each mode. Four actual ragdoll images per mode and all cleanup gates are retained. External views show the paired claws; first-person frames covered by native bedrock overlay remain visually unassessable. |

Final image reviews: [Revival with FirstPerson](verification/revival-face/fpm-fixed-r3-review.json), [Revival without FirstPerson](verification/revival-face/without-fpm-fixed-r3-review.json), [claws with FirstPerson](verification/revival-face/fpm-claws-r3-review.json), and [claws without FirstPerson](verification/revival-face/without-fpm-claws-r3-review.json). There are 30 final-jar images plus eleven baseline images. Ragdoll views are distant and recovery F5 views are low/close; emitted geometry and actual native state establish duplication/visibility behavior, while exact visual fit remains bounded by each view. [Evidence integrity](verification/revival-face/final-evidence-integrity.json) binds reports, original images, archived artifacts and build sources.

The first candidate used a static invoker that failed under the actual module boundaries; [that rejection](verification/revival-face/rejected-fixed-r1-access-error.json) is retained. The replacement uses a cached method handle and passes both runtime modes. A subsequent test attempt stopped at the disposable player's expired Revival death screen before consuming its trigger; [that preflight note](verification/revival-face/r2-preflight-note.json) is not a passing run. Final tests recovered only the identity-checked offline fixture through the native respawn/revival flow before starting; no private downed state was manually cleared.

These checks exercise the native down/revive APIs, not lethal-event interception or feeding-based rescue. The visibility correction requires a currently available owner and slot; Sable's stored snapshots do not retain hidden flags for missing/offline owners, so native fallback remains. Remote multiplayer timing and arbitrary equipment combinations are not certified. The broad equipment and weapon replays below are historical, not new 1.2.2 replays.

# Historical version 1.2.1 verification record

This release addresses the subsequently reported floating ragdoll claws, disappearing running necklace, obstructed straight-down FirstPerson view and crossbow loading pose. Tests use the same Minecraft 1.21.1 / NeoForge 21.1.264 pack with EMF 3.3.12, Fresh Animations 1.11.1, FA Player Extension 1.1 and the normal shader configuration. FirstPerson 2.7.3 is present in one disposable offline client and physically absent from the other. The user's Better Combat arm setting is preserved; FPM x Compat is not used.

The final production jar is `emf-attachments-compat-1.21.1-1.2.1.jar`, SHA256 `2d6b0690202ce0a0b7eaf86340782f0e354822317b41b54e37c4801a1afb941a`. [Build evidence](verification/build-1.2.1.json) records **40 passing JUnit tests**, with no failures, errors or skipped tests. Each runtime run has an immutable artifact manifest; earlier candidate results below are not presented as replays of the final jar.

Version 1.2.1 was installed in the supplied instance. [Historical installation evidence](verification/environment-1.2.1.json) confirms byte-identical built/tested/installed jars, FirstPerson 2.7.3 enabled, FPM x Compat absent and no developer harness installed. The previous 1.2.0 jar is backed up under `.local/installation-backup-20261025-061805/`. At installation, FirstPerson and all four Better Combat configuration files were unchanged. [Release evidence](verification/release-1.2.1.json) records those original backup and configuration hashes.

On October 25, the user subsequently requested visible arms during attacks, replacing the earlier preference to preserve Better Combat's arms-off setting. Only `isShowingArmsInFirstPerson` in `config/bettercombat/client.json5` changed from `false` to `true`; the original file was backed up and all other bytes preserved. The 1.2.1 jar remains unchanged. The [configuration record](verification/arms-visible/config-change.json) records this later change separately from release evidence. A fresh FirstPerson-enabled disposable client captured 48 views of actual diamond-sword swings at 90 degrees, standing/crouching at normal/half size. [Review evidence](verification/arms-visible/straight-down-sword-review.json) separates rendered arms from hands that naturally move outside the viewport and close-underneath F5 views. This configuration change requires restarting the already-running client; its multiplayer session was not manipulated.

| Target | Verification and limits |
| --- | --- |
| Ragdoll claws | Final jar: 16 actual transformed Sable helper controls in each FirstPerson mode, covering both skins, dominant arms, physical arms and API paths. The selected claw emits 96 vertices and the opposite claw emits zero; inventory, globals and exact bridge dedup restore. All eight native screenshots were reviewed. The two external views show one blue and one green attached claw; six first-person views are obscured by a real native bedrock overlay and do **not** establish visual attachment in those views. |
| Running necklace | All seven Artifacts necklace models were exercised in 37-case candidate runs in each mode, including Aether pendant controls. The necklace correction is unchanged in the final jar. Final-jar replays cover the reported gold cross in five states per mode: standing, sprinting, crouching, return and first-person sprint. Native source/copy/draw matrices agree within 9.54e-7 and model state is unchanged. All ten images were reviewed; the pendant stays visible in the eight third-person views. First-person neckline pixels lie largely outside the viewport. |
| Straight-down body clearance | Earlier candidates with the same offset code have 48 glaive, 48 sword and 16 bow captures, covering 90-degree standing/crouching, normal/half size and F5 return, plus later normal-size repeats. All original images were reviewed. The local first-person center clears while native Better Combat arms-off behavior remains intact. F5 front views beneath the model, early offscreen weapon windup and edge-on bows retain their individual limits. The correction shifts only the rendered body, not the camera or interaction rays. |
| Final movement regression | A 19-view final-jar replay covers downward idle/sprint/crouch, free-look, actual melee, horse/seat, half size, eating, F5 return, normal/half-size swimming and level-view release. Native action, render-count and restoration checks are separate from visual judgments in the review. |
| Crossbow lifecycle | Final-jar replays contain 33 initial views, 132 full standing/crouching views, 33 views with NEA's optional clamp selected, and 33 with FirstPerson physically absent. They cover partial, late and full loading, charged hold, firing and cancellation; main/offhand and level/downward views are included. The final support-arm pitch follows actual loading progress. Earlier candidate optical failures and opt-out controls remain recorded separately. |

All **268 final-jar screenshots** were manually reviewed, with the visibility limits retained per image. The [crossbow review index](verification/reported-bugs/crossbow-final-r3-review-index.json) records all 231 crossbow views: 21 native lifecycles passed loading, firing and cancellation, with exactly one held-item draw per capture and full state restoration. Native loaded crouch/idle poses can remain low or below the viewport. The [final movement review](verification/necklace-bug/downward-movement-fixed-r3-review.json) records all 19 movement captures and native action/restoration results. A [source integrity audit](verification/reported-bugs/final-evidence-integrity.json) verified 1,041 unique reviewed image files across retained baseline/candidate/final evidence, the corresponding reports and archived jars, and all 65 files in the final build's source manifest. This integrity check does not reclassify obscured images as visual passes.

Final claw reviews: [FirstPerson present](verification/reported-bugs/claws-fpm-fixed-r3-review.json), [physically absent](verification/reported-bugs/claws-without-fpm-fixed-r3-review.json). Final necklace reviews: [FirstPerson present](verification/necklace-bug/firstperson-fixed-r3-review.json), [physically absent](verification/necklace-bug/without-firstperson-fixed-r3-review.json). Broader necklace evidence: [all models with FirstPerson](verification/necklace-bug/firstperson-fixed-r1-review.json), [all models without FirstPerson](verification/necklace-bug/without-firstperson-fixed-r2-review.json). Body-view evidence: [glaive](verification/reported-bugs/down-glaive-fixed-r1-review.json), [sword](verification/reported-bugs/down-sword-fixed-r1-review.json), [bow](verification/reported-bugs/down-bow-fixed-r1-review.json).

The baseline crossbow bridge discarded the selected native early loading pose, with about one radian of arm error. Preserving that pose corrected third-person loading, but the native first-person charge sat below the viewport. A first pitch adjustment then brought the late pulling hand too close to the camera; that candidate was rejected and remains [recorded](verification/reported-bugs/crossbow-charge-r2-not-promoted-review.json). The final correction uses different holding/support pitch ranges and native charge progress. Firing, ammo and charged-stack transitions remain native.

A bowed idle head in a long necklace run was traced to WATUT's native AFK animation, not the necklace matrix. Final necklace captures directly observe WATUT idle and particles false; no AFK settings or timers were changed. See the [source audit](verification/necklace-bug/watut-idle-source-audit.json).

These are bounded tests of the installed pack. A successful renderer invocation or capture is not automatically a visual pass. Hidden/offscreen geometry, actual terrain overlays, untested random effects, remote multiplayer timing and arbitrary equipment/component combinations remain outside the verified claims. The broad 184-weapon replay below belongs to **1.2.0**, not a fresh full replay of 1.2.1.

# Historical version 1.2.0 verification record

Version 1.2.0 was installed in the supplied instance with FirstPerson 2.7.3 enabled. FPM x Compat and the developer test harness were absent from the user's mods folder. The installed production jar matched the tested artifact; FirstPerson's configuration was unchanged. Verification used disposable copies with FirstPerson present and physically absent. These are bounded compatibility checks, not a guarantee that every ability branch or possible equipment/camera combination works.

Environment: Minecraft 1.21.1, NeoForge 21.1.264, EMF 3.3.12, ETF 7.2.6, Fresh Animations 1.11.1, FA Player Extension 1.1, and FirstPerson 2.7.3 where present. The normal shader configuration is Complementary Unbound r5.9.3 with Euphoria Patches 1.10.5. Tests use an offline integrated world; existing saves, account credentials, and multiplayer servers are not used.

## Final release checks

The historical artifact is `emf-attachments-compat-1.21.1-1.2.0.jar`, SHA256 `524b58479fdc925ed42544df61f9e3cea334f059c3bf6615685a81486b7d6ecd`. [Historical installation evidence](verification/environment-1.2.0.json) confirms identical built/tested/installed bytes, FirstPerson present, the rejected companion absent, and no harness in the user's instance at that release. The previous 1.1.0 jar is backed up under `.local/installation-backup-20261025-035300/`.

| Final check | Scope and result |
| --- | --- |
| Unit tests | 28 passed; no failures, errors or skipped tests |
| FirstPerson-present canonical weapon replay | 1,431 unique cases covering all 184 registry IDs; zero technical coverage, render or cleanup issues. The 720/711 split is one FirstPerson-present replay. |
| Manual weapon review | All 2,862 original active/recovery images reviewed; every stored source-image hash verified. Offscreen and obscured geometry remains unassessed. |
| Attack capture gaps | Twelve nominal active images were late. Twelve exact same-harness replays captured a genuinely active attack; all 24 companion images reviewed. Original gaps retained. |
| Focused native sequences | Twelve sequences, 66 cases and 247 reviewed images. Native prerequisites, effects, expiry and restoration are checked per fixture; Magiblade's downward crouched ability remains cooldown-only/unconfirmed. |
| Final physical-absence regression | Six Bulwark hits, eight NEA lifecycle images, 72 transition cases, native roll and one exact active-capture companion; all 168 images reviewed. No missing-item intervals or renderer violations in the 72-case sequence. |
| Four downward target-selection misses | Exact repeats in both physical FirstPerson modes: all eight attacks remained native target-selection misses with zero damage and zero renderer violations. All 16 images reviewed. These are negative controls, not successful hits. |

Evidence: [canonical union](verification/expanded/final-combat-union-audit.json), [manual-image integrity](verification/expanded/final-combat-visual-evidence-integrity.json), [active-capture reconciliation](verification/expanded/final-active-capture-replay-audit.json), [focused outcome reconciliation](verification/expanded/final-native-outcome-reconciliation.json), [absent-mode Bulwark](verification/expanded/bulwark-without-fpm-release-r1-review.json), [absent-mode NEA](verification/expanded/nea-without-fpm-release-r1-review.json), [absent-mode transition/roll review](verification/expanded/without-fpm-final-storm-roll-review.json), and [paired native-selection controls](verification/expanded/final-soul-downward-melee-target-audit.json).

The raw weapon audit retains 184 unconfirmed outcome labels. Source review identifies 71 expected locked/route/level/no-use controls; 36 rows have distinct prerequisite-complete focused followups. The remaining 77 rows have explicit limits: 56 Runic uses lack recorded gem IDs; Soul Debt, Ferocity and Dread-mark branches are not demonstrated in 16 rows; one Hearthflame gate is unattributed; and four downward attacks miss the fixture's target. The latter reproduce in both modes and are consistent with native attack-cone geometry. None is silently converted into a successful ability result. The separate Magiblade cooldown-only case also remains unconfirmed.

Native effects can intentionally hide the player or obstruct the camera, including Shadowsting, Ceraunus and close targets after pulls. Better Combat's explicitly enabled arms can intersect the camera during windup; this release honors the existing native arm-visibility setting rather than changing those poses. The historical eight-case absent-mode Stormscale omission remains unresolved and unreproduced in the final 72-case transition test. These limits matter when interpreting the broader coverage below.

## Completed equipment coverage

The registry contains **327 wearable item IDs, 400 item/slot/index combinations, and one additional blue-dyed flower variant: 401 cases**. Items without visible accessory geometry are retained and reported separately from visually verified models.

| Evidence | Completed scope | Meaning |
| --- | --- | --- |
| Controlled wearable matrices | 401 variants × 12 poses × standard/slim models × FirstPerson present/absent | 4,812 unique renders per matrix; no render exceptions, nonfinite geometry, shared pose mutation, or targeted anchor/color failures |
| Native eating with each wearable | All 401 cases in both installations, two camera views each | 1,604 screenshots reviewed; actual use progressed, respecting shorter use duration for eating-speed hats |
| Local body visibility | 2,336 actual render contexts, including 1,168 restored third-person draws | Local-only hiding and restoration; 216 expected hidden cases |
| Warden helmet | 14 native head-lookup/cache controls | One model bake per renderer; remote, third-person, shadow and extraction geometry preserved |
| Better Combat ownership | 36 native attack views plus three free-look views | One body and one weapon during 528 owned frames in the neutral sequence; screenshots reviewed |
| Native arm visibility follow-up | Five armor/glove profiles × two actual skins × two native arm settings × two paired size/pitch/posture conditions | 40 combinations, 480 captures and 80 complete five-sample native swings; numeric checks pass and all 480 images manually reviewed |
| Armor abilities | Seven abilities and 14 captures in each installation | Cursium, Bloomstone, Monstrous, Gravitite, Valkyrie and shield-repulsion native action checks |

All native eating images and controlled equipment matrices have been reviewed. Some small, rear-facing or occluded models cannot be fully judged from every frame, and some items intentionally have no distinct model. These are not promoted to visual passes. See [live coverage](verification/expanded/live-wearable-coverage.json), [visual review index](verification/expanded/live-wearables-visual-review-index.json), and [controlled review](verification/expanded/equipment-visual-review.json).

Controlled sprinting, climbing and similar poses are renderer tests; they do not substitute for separate native movement tests. Failed and duplicate captures remain recorded and are not counted as additional completed coverage.

## Native action fixes and evidence

- **Bridged ragdoll accessories:** previously drawn twice through Accessories and Curios. The corrected charm emits 72 vertices once on the torso and goggles emit 48 once on the head; 61 native controls pass. Separate slots, stacks, players and part renders retain independent draws.

- **Shield effects:** 64 scope controls preserve remote, third-person, extraction and shadow behavior. Native tracing exposed skin rendering after the transparent shell. Correct Iris grouping renders skin before the shell in all reviewed first-person and third-person captures. See [shield review](verification/expanded/shield-fixed-visual-review.json).

- **Bow animation:** the native EMF/NEA bridge preserves its selected custom bow pose through Fresh Animations. Four actual half-size bow shots and four dart-shooter shots hit. Later review exposed a separate first-person visibility failure. Controls established that the native aimed bow pose was needed locally, and that an earlier shadow pass's custom pose was overwriting it through shared interpolation history. The current build separates that history without replacing the bridge's easing. All 32 cache-on bow views and eight cache-off controls have been reviewed: the aimed bow is visible at normal/half size, standing/crouching and pitches 0/55; third-person preserves its configured custom animation. The [numeric comparison](verification/expanded/pose-cache-r16-numeric-review.json) records the original approximately 1.5-radian roll overwrite and corrected final-pose agreement. Armor-specific and combat checks remain separate.

- **Tidal Claws:** an actual latch pulled the player 8.72 blocks, then released and restored gravity. Eight impact-handler controls passed. Deliberate grapple motion no longer triggers the generic ragdoll impact heuristic. See [grapple verification](verification/expanded/tidal-r2-verification.json).

- **Carpenter Bee Boots:** actual hanging limited descent to 0.0605 blocks versus 4.844 blocks barefoot; sneaking released the player. Native statistics and screenshots were checked. See [hanging verification](verification/expanded/hanging-r1-verification.json).

Each record identifies its tested artifact. Later narrow corrections do not retroactively change earlier evidence hashes. [Absent-FirstPerson Tidal/hanging replays](verification/expanded/tidal-hanging-without-fpm-r9-verification.json) also pass their native actions and eight grapple scope controls; all eight additional images were reviewed.

## Combat findings and retained limits

The first-person combat review found severe camera obstruction by forearms in native vertical-slash attacks. The original 40-case/five-age comparison contains 480 reviewed views; a second cache-corrected comparison had 72 targeted images reviewed out of 480. Native aim and measured head/eye anchors were investigated, with their failures retained. The actual-eye control contains six camera-inside-arm cube measurements. No anchor or quaternion change has been promoted to production.

A matched native PlayerAnimator comparison now establishes that visible arms also intersect the camera in the native path. Both arms-off and arms-on runs contain 144 reviewed views, and the latter has six measured camera-inside-arm frames. These are API-disabled FirstPerson/temporarily forced native PlayerAnimator controls with the FirstPerson jar still loaded; they are distinct from physical-absence evidence. The installed bridge also selects vanilla arm geometry for that native path, so differences are not attributed solely to body offset.

The narrower production correction preserves Better Combat’s cached native arm visibility, which the coordinated FirstPerson body had bypassed. With the user’s current arms-off setting, [all 144 baseline views](verification/expanded/native-arm-policy-baseline-r24-visual-review.json) are reviewed: 60 active first-person samples have one body and one weapon, no local arm compile entries, and no forced forearm obstruction. F5 restores arms/body and all settings restore. Low chest/collar geometry and edge-of-view native weapon positions remain explicit visual limits. This is a visibility-contract correction, not a claim that enabled-arm windup poses are physically clear. The build has 28 passing unit tests; the final weapon replay and targeted active-capture companions are complete as recorded above.

The [r27 equipment matrix](verification/expanded/arm-policy-equipment-r27-numeric-review.json) completes 40 combinations and 480 required captures with no numeric geometry, visibility, item-count or sampling-window violations. It covers diamond armor alone and Feral Claws, diamond gloves, Blazing Grips and Skyjade gloves, actual default/slim skins, native arms off/on, and paired normal/level/standing versus half-size/downward/crouching conditions. These paired conditions are not the full Cartesian product. Eighty accepted swings have five strictly increasing native samples within each actual duration. Thirty-two first-sample timing misses were retried as whole native swings and remain recorded; the report does not claim that every attempted capture succeeded. All equipment, settings and authoritative hotbar selection restore. [All 480 images were manually reviewed](verification/expanded/native-arm-policy-equipment-r27-visual-review.json). No new visible detached or duplicate equipment was found; explicitly enabled arms, downward F5 near-clips, offscreen weapons and occluded regions retain their documented limits.

The [native hook controls](verification/expanded/arm-policy-hook-r26-numeric-review.json) additionally confirm actual main-hand/off-hand mirroring, independent physical-arm visibility, copied armor/glove/EMF geometry, unchanged hand attachment matrices and fade-out behavior. Eight negative controls preserve remote/shared-model, third-person, disabled, extraction, shadow, exception and held-item rendering. The default wrist renderer is tested through a controlled hook; the installed registry contains no wearable using that default renderer, so it is not described as live item coverage.

Two fixture faults were isolated during the equipment follow-up: Feral Claws shortened the native attack below the old last sample age, and a separate client started with client/server hotbar selections 0/1. Matrix sampling now derives five strictly increasing ages from each actual native swing without altering animation speed. The [physically absent-FirstPerson Bulwark replay](verification/expanded/bulwark-authoritative-selection-r26-numeric-review.json) confirms six native hits after canonical slot synchronization; [all 12 views](verification/expanded/bulwark-authoritative-selection-r26-visual-review.json) were reviewed. Restoration reconciles both selections to the original authoritative server index and explicitly records the pre-existing client mismatch.

The final [1,431-case canonical replay](verification/expanded/final-combat-union-audit.json) replaces the obsolete 82 alias cases with 70 native-form cases. Both 720/711 sections completed using FirstPerson-present clients, all 2,862 images were reviewed, and all twelve late attack captures have exact active companions. This is one complete FirstPerson-present replay, not additional physically absent-FirstPerson coverage.

The historical physically absent-FirstPerson full combat run completed all 1,443 attempts and restored inventory/settings/seat/visibility. All 1,361 captured cases (2,722 images) were manually reviewed; 82 legacy-alias preparation failures have no images. Eight consecutive Stormscale attacks temporarily lost player/item rendering after StormsEdge; a clean eight-case control and 24-case transition replay did not reproduce it. The original failure remains unresolved and retained. Two additional transition repeats and a broader 72-case prefix replay also failed to reproduce it; the broader replay has 144 reviewed images and 4,353 observed frames with no missing draws or violations. Focused native-form replay has now completed 70 cases and all 140 images were reviewed. Native hits, effect signals, locked forms and unconfirmed abilities remain distinct outcomes. Its smaller count reflects canonical attack arrays rather than the obsolete legacy arrays.

Focused r12 ability tests exposed fixture errors: NoAI prevented ordinary target travel during gauntlet pulls; Stormbringer recoil moved the actor away from the fixture's downward hitbox; the shield fixture timed out before any hit; and downward Bloodwake accumulation did not select a target. Failed records remain. Corrected physically absent-FirstPerson replays confirm eight gauntlet cases (including inward Maelstrom movement before explosion), four Stormbringer parry/charge/chain sequences, and 15 shield controls using native damage/block events. Native Bloodwake, Molten Edge, Soulrender, Soulkeeper, Tempest, Ionbound and unattuned relic sequences also completed with reviewed images. Offscreen weapons, effect occlusion and untested optional ability branches remain explicit limits in their individual reviews.

Bulwark's corrected six-case replay confirmed four hits and found a native Better Combat collision defect in the remaining horizontal-plane attacks. Exact installed-class checks show a signed-zero cross axis incorrectly treated as a separating axis at a cardinal yaw. The [audit](verification/expanded/bulwark-native-signed-zero-audit.json) retains both original failures and the collision evidence. The narrow correction passes three additional regression tests, bringing the total to 22; its live absent-FirstPerson replay registers all six native hits. A first-world-frame render omission remains recorded separately, and a warm six-case replay has zero rendering violations. The FirstPerson-present replay also confirms all six hits; all 12 captures were reviewed, with target/shield occlusion limits retained. The queue treats `ACTION_UNCONFIRMED` as failure.

The absent-FirstPerson shield presentation replay contains [45 manually reviewed views](verification/expanded/shield-presentation-without-fpm-r17-visual-review.json): before the hit, shortly after it and after recovery for each of 15 controls. Every sampled shield is visible and coherent. Separate [per-tick telemetry](verification/expanded/shield-equip-height-r17-numeric-review.json) records Azure/Targe's native hand-lowering transition as durability synchronizes; the sampled images are outside its minimum. The old r15 offscreen frames remain unassessed, and exact historical causation is not claimed.

The FirstPerson-present shield replay also confirms 15 native controls with 45 reviewed views and one body/item path. Six lowered Azure/Targe views are offscreen or visible only at the edge; these are not full visual passes. The Bulwark intentionally obstructs much of the foreground. An earlier client/server guard-timing fixture failure was retained and corrected by waiting for the authoritative server guard state.

The apparent diamond bow-armor sleeve mismatch is a [resolved false positive in the tested views](verification/expanded/armor-alignment-r21-conclusion.json). Actual skin and armor arm matrices match exactly in 32 captures. A further eight reviewed views provide 16 actual polygon pairs with matching centers and only native one-pixel armor inflation; their UVs map to deliberately transparent forearms. No armor pose correction is warranted. This targeted result does not certify every custom armor material, and it is separate from the melee camera intersection.

The movement catalog contains **247 stages and 199 climbable surfaces**: 90 tagged blocks and 109 native overrides, including trapdoors, hollow logs and ropes. Both installations have completed all 247 unique stages and all images have been reviewed. Two initially invalid absent-FirstPerson Biomes O' Plenty fixtures were corrected to use native flesh support and replayed; all 199 surfaces have native client/server climbing, rising movement and exact target contact. See the [absent-FirstPerson movement review](verification/expanded/movement-without-fpm-native-247-review.json) and [FirstPerson-present movement review](verification/expanded/movement-fpm-native-247-review.json). The latter combines 31 valid earlier stages with 216 completed stages after correcting a fixture-transition cleanup failure. Hidden geometry, close walls, dark interiors and incidental block pickups remain explicit visual limits.

The combat catalog contains **184 registered IDs**: 133 Simply Swords, 23 Aether, 25 Cataclysm and three vanilla weapons. Its historical **1,443 planned cases per installation** cover attack indices at two pitches, native uses, selected charge/awakening controls, crouching and a roll. Both full runs completed all 1,443 attempts, and all 5,444 captured images across the two installations were manually reviewed. Each run retained 82 legacy-alias preparation failures; the FirstPerson-present run also retained one short-use timing failure, and the absent run retained eight temporary render omissions. Six registered Simply Swords IDs are legacy inputs that migrate to canonical stacks with native form routes and levels; focused replays use those native forms. Cataloguing is not testing; a captured case with an unconfirmed hit or ability is not a confirmed gameplay success. Damage totals can include preparation and lingering effects from previous cases, and have no per-damage-source attribution. The current exporter calls this `TARGET_HEALTH_LOSS_DURING_CASE`; older sheet labels do not provide stronger evidence. Focused ability sequences isolate the conditions and record native effect-specific assertions separately.

Bow-to-eating/melee transitions pass in both installations; [all 16 images](verification/expanded/nea-lifecycle-r9/visual-review.json) were reviewed. Repeated Cloud Staff/Ceraunus actions and Soulstalker wall climbing pass their native assertions in both installations. All 48 images were reviewed. A Ceraunus launch obstruction was investigated in [29 additional captures](research/expanded/ceraunus-r11-review/visual-review.json): it reproduces with FirstPerson enabled and API-disabled while the native anchor is near the camera, clears as it travels away, and has one local held-item path with the thrown model scaled to zero. The evidence supports native projectile occlusion; this is not an unobstructed launch-view pass. API disabling is separate from the physically absent installation's native action tests. The ragdoll block-overlay correction passes scoped actual native lookup tests in both installations; [visual limits](verification/expanded/overlay-r10/visual-review.json) distinguish the corrected false overlay from an actual camera inside terrain. Installed source contains a Dreadtide class but no registered Dreadtide item; the separate Dreadwhisper item remains in the registry-derived weapon plan.

The stricter [NEA lifecycle replay](verification/expanded/nea-lifecycle-r15-r16-numeric-review.json) covers 32 views across physically absent FirstPerson, enabled FirstPerson, API-disabled and bow-opt-out modes, plus four actively using remote-player controls. Local first-person targeting changes only when enabled; third-person, opt-out and remote targets retain the configured custom pose. All restoration flags pass. Remote geometry and its native target were checked; the fixture does not establish remote final-bridge rotations.

## Reproduction and limits

[Build evidence](verification/build-1.2.0.json) records the historical 1.2.0 artifact and its actual JUnit results. Runtime manifests save production/harness/configuration hashes. Raw reports, screenshots and failed attempts remain under each disposable client's `emfattachments-tests` directory. [Expanded exports](verification/expanded/) contain summaries and visual reviews; [README](README.md) describes reproduction.

Coverage concerns this installed pack and finite actions/default stacks plus documented variants. It cannot certify every component/NBT value, equipment combination, random proc, kill/ally/weather condition, awakening branch, skin, shader, multiplayer state or animation transition. Native action assertions, rendering measurements and visual assessments are separate evidence.

Other mods' configuration is preserved. The temporary shader-disabled diagnostic was restored exactly and never touched the user's instance. Native fixtures must restore equipment, input, camera and changed blocks. The developer harness is not installed in the user's instance.

Historical run `expanded-without-fpm-combat-full-r10` is stored at `D:/CodexEvidence/CompatibilityMod-20261025/expanded-without-fpm-combat-full-r10`. Its original workspace path is a folder junction, so existing evidence links continue to work. All 2,723 files were verified byte-for-byte before relocation; see the [storage manifest](verification/expanded/historical-evidence-storage-relocation.json). Other raw runs remain in the disposable test directories. Regenerable reviewed contact sheets were removed to conserve space; original screenshots and review records remain.

Earlier completed verification is archived in [TESTING-1.1.0.md](TESTING-1.1.0.md). [COMPATIBILITY.md](COMPATIBILITY.md) and the [upstream issue audit](research/inventory/fpm-replacement-test-plan.md) distinguish reported issues from tested integrations.
