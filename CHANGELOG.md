## V1.0.0 — Official release

- Promote the player-tested v0.9.54 build to the first stable release without changing combat code, ship stats, assets or saved-data identities.
- The unique persistent Pathmaker wreck is discoverable near a random eligible planet outside the core worlds, always recoverable without a story point. The Nexerelin custom start remains available and excludes the discovery wreck.
- Add discovery and custom-start story text; Faithful Flock volunteers can join while Luddic Path reputation is above -50.
- Weapon-slot indicators render above selected module hulls in refit; the v0.9.54 fix was confirmed by the player.
- The core uses a native 80 DP base, with 65 effective recovery supplies. Damage-triggered detachments spawn with 30% maximum hull; retreat releases preserve current hull capped at replacement maximum. Armor damage is retained.
- Update mod and version-checker metadata, release download URL, and documentation. No new dependencies.

## V0.9.54 — Refit panel-local slot outline test
- Replace the unsuccessful campaign-level slot redraw with a small non-interactive render panel inside the native refit UI, ordered after its ship display. This uses the normal ship's hull-first, indicators-last draw order within the selected module view.
- Synchronize via transient campaign script (including pause) and UI callback. Scope remains the five selected Pathmaker modules only, including D-hulls. Log the first successful native slot redraw or a one-time fail-open diagnostic.
- No changes to hull geometry, weapons, variants, combat rendering or saved-data schema. Native UI verification pending.

## V0.9.53 — Module refit slot outlines (test)
- Redraw the native weapon-slot controls above the selected Pathmaker module's sprite, after the RC10 refit renderer's hull pass. Includes existing D-hulls; not applied to the core, released modules or other ships.
- Use a transient refit-only UI listener with an isolated RC10-specific bridge and one-time failure fallback. No new required mods or saved-data changes.
- Preserve slot positions, arcs, type, size, sprite art, weapon selection behavior and combat rendering. Native UI verification pending.

## V0.9.52 — Guaranteed discovery recovery
- Explicitly guarantee ordinary recovery of the unique discovery wreck, with no story point requirement or random recovery selection.
- Keep the wreck persistent, exclude random mission targeting, and allow leaving the recovery dialog without consuming the wreck.
- Update unrecovered v0.9.51 discovery wrecks on load without duplicating or respawning ships. Native battered condition and repair requirements are unchanged.
- No combat or balance changes. Native campaign verification pending.

## V0.9.51 — Discovery test
- Add one recoverable Pathmaker wreck in orbit of a seeded random planet in an eligible uninhabited non-core system after campaign generation, including existing campaigns when no Pathmaker is detected.
- Persist a one-time placement marker; never respawn a recovered or lost wreck. The Nexerelin Pathmaker start records a persistent exclusion. Existing core hulls in active fleets or accessible storage also suppress placement.
- Native recovery dialogue now includes the approved discovery narrative. The custom start displays its own narrative.
- The Faithful Flock recruits above -50 Luddic Path reputation instead of requiring +50. Daily recruitment rates and capacity limits remain the same.
- Wreck uses native battered condition, ordinary recovery and standard D-mod/weapon pruning; no new hard dependencies or combat changes.
- Headless regression and package verification passed. Native discovery, recovery and save/reload testing remain pending. Older campaigns where a Pathmaker was lost, sold or removed before this patch cannot always be identified as prior Pathmaker starts.

## V0.9.50 — Damage release HP compatibility
- Damage-triggered detachments start at exactly 30% of the replacement hull's maximum HP. Retreat-triggered detachments retain the attached module's current absolute HP, capped at the replacement maximum. The trigger is latched when detachment begins; a damage release already underway remains a damage release if retreat is subsequently ordered.
- Preserve actual armor deficit, ammo, cooldown, aim, repaired weapons and engines, existing release delay, damage protection and collision behavior. Avoid replacement ships spawning dead due to mismatched max hull values from external modifiers.
- Set 80 DP as the native recovery-supply base (used by the game for deployment cost); retain 65 effective recovery supplies using a -15 recovery-only modifier and remove the previous DP surcharge. Fleet-generation points unchanged.
- All changes are local test candidates pending native verification.

## V0.9.49 — Martyr release and deployment balance
- Once the release threshold is crossed (30% hull) or retreat release begins, block further native hull hits to the still-attached module until the existing release delay completes (0.8s normally, 0.12s on retreat). Applies to all five detachable modules. No hull healing, armor reset, extra collision immunity, post-release immunity or attack balance changes.
- Existing release failure cleanup removes protection and the listener.
- Raise the core deployment cost from 65 to 80 DP using the native deployment-cost modifier. Keep recovery supplies, fleet-generation points and combat stats unchanged.
- Add Version Checker metadata for TriOS update notifications, direct playable ZIP downloads and changelog support. Requires publishing the matching version metadata and release asset on GitHub.
- Native gameplay and live update-download confirmation pending.

## V0.9.48 — Breath rotating arc correction
- Convert hull-relative turret slot bearings to world-space bearings before targeting, fixing missed targets after the Pathmaker turns. Keep both mirrored arcs, force-fire behavior, actual cone gating and hard flux unchanged. Added 72 headless checks across six Hunter hull identities and four world headings. Native gameplay verification pending.

## V0.9.47 — Breath targeting and shield pressure
- Ludd's Breath shield hits now explicitly generate hard flux, at the existing 1.5x shield damage multiplier. Set native hard-flux flags on every packet and in the shield-hit callback; damage, own flux cost and all other weapon parameters unchanged.
- Ludd's Breath autofire: acquire reachable hull or active shield edges and check the actual damaging spray rays from the muzzle before firing. Ignore empty collision-radius circles, keep fighter exclusion, and preserve all weapon stats and mechanical arcs. Outer-only grazes are conservatively excluded because one outer lane is randomly omitted. Thirteen new headless cone and autofire checks passed, including a better-than-centre aim-angle test. Prefer the angle that maximizes nominal spray coverage, with a 0.10-second refresh and exact fire gating every frame; native timing/aim validation pending.
- Ludd's Breath: show native base DPS and flux/second, and explicitly put effective per-volley damage and maximum shield/armor/hull DPS in the primary weapon data section. Clarify the scripted multipliers override the standard Energy ratios; no weapon balance changes. Native tooltip visual verification pending.

## V0.9.46 — Prayers guidance test
- Register custom Prayer guidance through the native missile AI selection hook in addition to assigning the selected target at launch. Conventional missiles remain untouched.
- Replace direct angular velocity changes with native turn commands and angular-rate feedback. Retain the initial 0.65-second straight ejection, predictive targeting, range, timing and approved weapon stats.
- Ignore invalid external target redirects and retain enemy-only target acquisition and reacquisition.
- Full headless suite passed, including 11 new missile guidance checks. Missile tracking confirmed in player campaign testing; D-mod inheritance across modules remains planned separately.

## V0.9.45 — damaged hull identity
- Resolve the functional hull identity centrally instead of comparing the raw hull id. Starsector's generated _default_D variants and explicit D-hull parent/base identities are recognized without reading, removing or altering D-mods.
- Apply the shared check to the core, all attached and released module roles, Guardians, cannon recoil, Breath, Prayers, cargo propulsion, engagement and custom-start recognition. A damaged module still resolves to its proper released hull.
- Preserve all D-mod penalties, normal hull IDs, variant data, weapon parameters and previous collision and rendering changes. Fighter layering was confirmed in native v0.9.44 testing.
- Clean build and 238 headless assertions passed, including 63 damaged-hull checks. Player confirmed the damaged-hull functionality fix in campaign testing.

## V0.9.44 — detachment collision and visuals
- Restore normal ship collision as soon as a released module's hull outline is clear of every surviving Pathmaker component. The previous minimum timer and outer routing field no longer delay collision restoration. The existing separation push, navigation, damage protection duration, detonation trigger, and attack parameters are unchanged.
- Move replacement weapon housings to the layer immediately before phased ships, earlier than the previous station weapons layer. This is a visual correction candidate; native fighter overlap and turret visibility still need confirmation.
- Add a brief AI assistance disclosure to the README.
- Add 30 headless separation assertions across all five released hulls. Existing regression suite and clean package pass. Native gameplay not run.

## V0.9.43 — cannon targeting, sensors and visual polish
- Ludd's Answer projectile speed increased from 450 to 750 units/sec; predictive autofire uses the same speed and rejects grazing shots, shield-only intersections, targets whose current hull is outside effective range, and predicted friendly obstructions. Manual fire, range, damage and reload unchanged.
- Core sensor strength and profile now use base values of 150 instead of the previous flat bonus. Cruiser classification unchanged.
- Core and cargo exhaust origins and widths revised against the dark nozzle openings in the original sprite artwork. Cargo offsets are mirrored across the two hull origins; attached and released variants use the same geometry. Thrust and idle behavior unchanged.
- Replacement turret artwork now renders on the native station weapons layer below fighters, instead of above ships. Native combat appearance requires verification.
- Headless compilation and regression suite passed; native save compatibility, cannon behavior, sensor display, exhaust and layering remain to be checked.

## V0.9.42 — combat and sensor fixes
- Core sensor strength and profile increased to 150 via flat modifiers; cruiser class retained.
- Remove hull-only HUD tag from five attached modules.
- Answer shell follows the actual weapon angle checked by targeting AI.
- Stare uses native RAY_FIGHTER collision for friendly pass-through trial.
- Extend Breath nozzle and muzzle offsets four pixels; recess core/cargo exhaust another three units and narrow width 15%.
- User reports Stare lasers fixed in campaign testing. Other native checks remain incomplete; exhaust alignment still needs refinement. No fighter bay changes.

## V0.9.41 — Guardian defense and loadout
- Guardian flux capacity 600 → 800 and dissipation 50 → 65; shield efficiency, formation and replacement rate unchanged.
- Standard Pathmaker rear large ballistic slot WS 110 now carries a Devastator Cannon; existing saved loadouts are not intentionally migrated.
- Recess core exhaust origins 3 units and cargo exhaust origins 4 units into the existing nozzle artwork; idle and thrust behavior unchanged.
- No AI, hull IDs or campaign script changes.

## V0.9.40 — refinement and polish
- Lock the core's Guardian wings to native Regroup mode (the isolated experiment was confirmed in-game); retain automatic orbital shields and native replacements. Smooth slot redistribution with a bounded 45-degree/second correction relative to the unchanged 10-degree/second orbit.
- Detached player modules are flagged as allies on both the spawned fleet member and combat ship; retain their original combat owner and autonomous pursuit AI.
- Ludd's Stare: 25 to 35 DPS, impact 30 to 22.5. Other weapon stats unchanged.
- Released Rammer base speed: 600 to 200. Keep the +400 committed-charge bonus and Burn Drive; cancel both on loss of a valid target. Temporary separation protection/speed remains unchanged.
- Attached cargo engines use an 18% idle exhaust level and gradual throttle transitions. Existing engine-health-scaled propulsion stats unchanged.
- Show the existing built-in Sacrificial Architecture tooltip with cargo propulsion bonuses; hide Faithful Flock from installable hullmod selection while retaining built-in visibility. Update Ludd's Reversal flavor text.
- No change to the core hull classification, Breath, orbital shield stats or replacement times. Campaign exhaust and weapon housing artwork remain deferred.

## V0.9.39 — targeting patch
- Ludd's Breath no longer deliberately targets fighters; incidental damage remains unchanged.
- Ludd's Answer uses a dedicated autofire controller checking actual forward hull/shield intersections, including stations and modules. Manual fire and weapon stats unchanged.

## V0.9.38 — forward Breath coverage trial
- Both attached Breath arcs 200°, centers +75° port and -75° starboard; detached/trial centers -15° port and +15° starboard. No AI or weapon-stat changes.
- Static clearance FAIL: 61/801 port samples (-25° to -10°) and 58/801 starboard samples (+10.75° to +25°) intersect the core outline. No adjacent module intersections other than core. Retained requested geometry as a gameplay trial, not a clearance-certified release. Native combat verification required.
- PASS 47 Java sources, 121 headless assertions, clean JAR and bytecode equivalence.

## V0.9.37
- Rotated both attached Ludd's Breath mounts 5° toward the bow; detached and trial Hunter variants now align to their own forward axes.
- Slightly increased minimum assembled-ship aggression by lifting Cautious officers to Steady while Hunters remain attached; Timid still lifts to Cautious and stronger personalities remain unchanged.

## V0.9.36 — mirrored Hunter mounts
- Both Breath arcs 188 degrees, port -9 to 179, starboard -179 to 9; same released/trial transformations. The 20-degree damaging fan clears adjacent hull polygons at all 1,506 sampled aim angles (0.25-degree increments). Decorative smoke excluded. Recessed muzzle can cross its own Hunter outline locally, up to 35.6 units from the muzzle; complete self-clearance is not claimed. No nozzle relocation or weapon-stat changes.
- Both missile hardpoints on each Hunter point along its own nose: attached port +90, starboard -90, detached and trial 0 degrees. Mount locations and arcs unchanged.
- Static assembled sprite overlay visually inspected; native refit and combat not available here. Campaign exhaust deferred at user request.
- PASS clean compilation of 47 sources, 121 headless regression assertions, bytecode equivalence, static visual alignment and mirrored mount/damage fan checks. No gameplay changes outside the six Hunter hull definitions.

## V0.9.35 — Breath clearance
- Replace 260-degree arcs with port 137 degrees (26 to 163) and starboard 100 degrees (-125 to -25); matching released/trial rotations.
- Model 20-degree packet fan plus conservative smoke size, growth, jitter and drift against adjacent collision outlines. 6,650 sampled plume sectors passed. Existing recessed muzzle overlaps own hull at emission; rays must exit without re-entry. Static model cannot certify native visual clipping during motion.
- No Java, damage, muzzle, or unrelated gameplay changes. Campaign exhaust remains unresolved.

## V0.9.34 — pre-release gameplay candidate
- Increase live and trial core cargo to 1,500 and fuel capacity to 1,200; consumption, crew and burn unchanged.
- Widen both Breath mounts to 260 degrees centered outward; maintain attached/released/trial rotation transforms. Static geometry identifies some angles crossing adjacent modules; native plume and firing tests required.
- Register Ludd's Reversal as the non-manual core system. Existing retreat controller remains sole source of propulsion and triggers its system display when the core is bare.
- Add COMBAT hull hint; unofficered core uses aggressive AI with a Hunter attached, timid assigned officers use cautious AI, other assigned officer personalities unchanged. Restore original override when retreating or no Hunter remains. Native range behavior not yet verified.
- Campaign cargo exhaust remains open: no safe campaign-only nozzle registration established; avoid duplicating damageable combat engines.

## V0.9.33 — flavor descriptions
- Add native descriptions.csv entries for four weapons, Guardian hull, core and attached/released/trial module hulls.
- Remove weapon flavor from customPrimary; preserve customAncillary and mechanics.
- Append Faithful Flock flavor to existing mechanics description.
- Other approved gameplay changes remain pending.

## V0.9.32
- Register GuardianFormation once per combat through the existing core hullmod, including campaign battles and refit simulation.
- Remove duplicate mission-only registrations. Preserve permanent built-in Guardian wings and shield/formation parameters.

## V0.9.31
- Permanently install two four-fighter Guardian wings using native hull builtInWings. Remove duplicate variant wings; preserve fighter-free trial hull and 260-degree rear turret.

## V0.9.30
- Rear-center large ballistic turret WS 110 widened from 180° to 260° (center 180° unchanged) in live and trial core hulls.

## V0.9.29
- Widened the two side-mounted large ballistic turrets on the assembled Pathmaker from 120° to 180° so they can cover the front and flanks.
- Updated the trial hull to match the live hull arc values.

# V0.9.17 — Visual alignment
- Preserve verified native-flame mechanics; no Java changes.
- Reassign visible carrier plating at both Hunter rear seams and cargo shoulder joins; resolve overlapping front/core artwork.
- Match rotated Hunter sprites, weapon anchors and exhaust. Center Stare, cap-mount Breath with a shorter matching nozzle offset, mirror Prayers door placement. Retain established Answer and conventional anchors.
- Rebuild valid collision outlines; update retreat and recoil art; preserve assembled image at integer placements.
- Add static visual regression script, document native checks.

# Changelog

## 0.9.15 — contributor bug-fix and weapon diagnostics pass
- Corrected guardian shield fallback arguments and module release hull threshold.
- Set up detached AI before removing original module; remove failed replacements and release protection.
- Allow a close target approach inside the broad carrier routing field when individual pieces are clear.
- Answer: intercept active shield at point-blank, continue collision through all targets after shield breach, preserve surplus HE and EMP fallback. Removed unused custom-data report; gated range logging instead.
- Breath: force-fire all three starboard IDs; replace hull-side batch replay with direct local armor erosion and spend only unused base budget on native residual damage. Shield damage multiplier retained at 1.5 and soft flux; armor 1.5, hull 0.25. Add inward cell lookup, target armor damage multiplier and range diagnostics.
- Prayers: no successful launch, no reload. Remove duplicate missile scan. Throttle Breath listener scans.
- Add regression tests and clean packaging. No art, configured weapon statistics, retreat or rammer balance changes.

## 0.9.11 — development restart checkpoint (2026-12-14)
- Recovered original AGENTS.md and appended testing/continuity requirements.
- Added roadmap, test runner, geometry regression tests and test documentation.
- No gameplay or version metadata changes.

## 0.9.16-test-c — controlled Breath experiment
- Restore callback damage.getDamage() collection; retain direct armor erosion, listener scheduling and projectile configuration. Enable existing diagnostic counters on first firing in normal combat.
- All 49 headless assertions passed; native test pending. Sprite cuts and mounts intentionally unchanged for isolation.

## 0.9.16-native-flame
Restore original V0.9.11 BreathShot, BreathDamage, BreathEffect, BreathHeat and projectile configuration. Retain corrected BreathAI and unrelated fixes. Remove assembly-trial artificial armor/hull resistance. Replace direct-erosion assertions with native replay and trial damage multiplier tests.


## V0.9.18 — User-annotated separation revision
- V0.9.17 seam placement was rejected. Follow the user-annotated reference image in `tests/fixtures/annotated-seams.webp`; reproducible pixel ownership polygons are in `tests/seam_reference.json`. The right Hunter and cargo seams are mirrored about x=304 in the left preview coordinate system, following the approved interpretation.
- Preserve the V0.9.16 native Breath behavior and V0.9.17 weapon coordinates. The native flame armor test passed in game; shield and Answer tests remain outstanding.
- Reassign original visible pixels to the correct module using the marked stepped front, irregular Hunter and recessed cargo boundaries. Preserve attached pivots, update released/trial rotations, assault and Hunter exhaust positions, bounds, and recoil/retreat sprites. Core broad-phase collision radius 239→251; assault 169→173 to contain corrected outlines.
- Run both `tests/check_visual_alignment.py --baseline <0.9.17 archive>` and `tests/check_annotated_seams.py --baseline <0.9.17 archive>`, plus full Java regression suite. Do not claim native visual verification from static previews.

The upper Hunter pipes remain intact with the command core rather than being cut through.

## V0.9.19 — Emergency Propulsion corrections
- Fix floating conventional housings and live weapon locations during reversal. Clone native RC10 slots per weapon, rebase slot angles and cached aim midpoint, preserve current world aim and refresh beam origins. Rebase empty covers and ring orientation. Guard/rollback unsupported native internals.
- Add exposed-core art with physical emergency engine banks from existing aft engine artwork, hidden while the assault is attached. Trim 1735 stray shoulder pixels on bare core.
- Move particle origins from 126 to 122 forward units to the six nozzle mouths; preserve exhaust timing, speed, visuals and audio. Rebuild exposed collision outlines without changing configured radius.
- Preserve all assembled sprites, recoil frames, module separations, configured mounts, weapon mechanics, ship stats, missions and audio assets. Add native-slot/tracker-data and transaction tests plus visual checks.


## 0.9.20 — Combined propulsion test
- Healthy attached cargo module: flat +25 max speed and +13.75 acceleration (25% of released base). Scale by working nozzles, clear when removed or flamed out, avoid repeated modifier writes. Preserve existing engine effects.
- Emergency speed/acceleration/deceleration/turn boost now applies even if mount or artwork reversal fails. Hidden force-disabled Answer no longer blocks reversal. Include weapon/slot context in preflight exceptions, and log active propulsion/reversal state. Normal orientation and rear engines are deliberately retained in the fallback, rather than showing forward-facing thrust or floating weapons.
- No changes to ship art, weapon damage, sounds, mission configs or other gameplay sources. Added 15 propulsion tests.


## V0.9.21 — Reflection-free emergency retreat
- V0.9.20 native log confirmed the script security manager rejects java.lang.reflect.Field during live mount rebinding. Removed RetreatMounts and its obsolete reflection tests. Hull, native weapon slots, fitted housings and collision geometry remain in the original coordinate system.
- Bare core retains native retreat flag and uses public ship movement commands: turn nose away from own exit (player negative Y, enemy positive Y), brake while misaligned, then accelerate backwards. Suppress original engines and emit six front-bank particle trails only while reverse thrust is commanded. The original retreat music lifecycle is unchanged.
- Existing emergency bonuses retained (+98 speed, +61 acceleration, +41 deceleration, +11 turn rate, +16 turn acceleration). Actual backward speed, steering authority over native retreat AI, exit completion and audio/rendering require native testing.
- Each healthy attached cargo bank adds +25 speed, +13.75 acceleration, +3 deceleration, +1 turn rate, +2 turn acceleration, scaled by operational engine fraction. Remove all contributions on detachment.
- No weapon damage, ship data, approved sprites, sound assets or unrelated gameplay changes. Updated retreat mission instructions only.
- Headless: 64 assertions (32 bug, 12 geometry, 20 propulsion); 38 source files compiled; 47 production classes; clean JAR. Removed obsolete reflection transaction tests rather than counting them as passes. All static visual, seam and nozzle checks passed. Native game execution not available here.

## V0.9.22 — Retreat boundary handoff and Guardians
- Preserve V0.9.21 reverse thrust, stats, art and weapons. RC10 fleet-manager bytecode requires the ship center to cross more than 500 units outside the correct map edge. Once the living, committed, aligned core reaches its collision envelope at the exit and is moving outward, place it at least 550 units beyond that edge and maintain native retreat flags until the native manager handles removal and accounting. No reflection, direct internal method, artificial destruction or manual fleet roster change.
- Match native escape/pursuit direction; log boundary and registration. Retreat Trial now uses the existing GraceTest variant and GuardianFormation; no campaign loadout changes.

## V0.9.23 — Initial ship balance
- Approved base statistics on all attached, released and trial hulls: core 10000/1500/8000/600/160; Hunters 3000/750/2000/120/40; Rammer 8000/2000/4000/200/100; cargo 6000/1000/3000/150/80 (hull/armor/flux/dissipation/OP).
- Actual core hull size CRUISER, Hunters FRIGATE, Rammer and cargo DESTROYER. The assembled carrier shares the core hull specification, so the native assembled class is also cruiser; no separate capital hull was introduced.
- Guardian 500 hull, 300 armor, 600 flux, 50 dissipation, .75 shield efficiency (including fallback); built-in GuardianFlux allows native hard flux dissipation at the normal budget, no custom per-frame flux drain. Existing shield upkeep, deployment and replacement unchanged.
- Preserved approved V0.9.22 retreat, weapons, mounts, Guardian formation, hull geometry, art and audio. No variant loadouts changed. Shield-granting hullmod restriction deferred as requested.
- Existing detachment code spawns a new released hull without copying hull or armor damage; retained unchanged, pending decision about intended post-release health (30% trigger is not a 30% spawn guarantee).

## V0.9.24 — Detachment damage transfer
- Preserve actual hull loss and armor deficit on released entities, including rotated Hunter grids. Restore released engine health and functionality deliberately. Existing weapon-state and flux transfer retained.
- Detachment Trial uses Guardian-equipped variant and applies 75%, 50%, 30% hull ceilings at two-second intervals, damages armor cells and an installed weapon, and disables an engine at the final stage. Logs actual before/after hull, total armor deficit, healthy engines and matched weapon state. Test-only scripted damage; no campaign damage changes.
- 94 headless assertions passed (81 existing plus 13 damage-transfer); 40 Java sources compiled. Native mission and state transfer require in-game verification.

## 0.9.25 — Detachment subsystem restoration
- Restore weapon health and disabled state on release; preserve ammo, aim and cooldown. Engine restoration and hull/armor transfer unchanged.
- Retreat Trial now disables attached module weapons and engines once at deployment and enables release diagnostics. Core and Guardians untouched.

## V0.9.26 — Campaign integration test
- Nexerelin 0.12.3c is now a mandatory dependency (its own dependencies still apply). New selectable Pathmaker start uses Nexerelin faction, commission, and random market APIs. Final new-game hook fixes crew at 600, supplies at 200, fuel at 600, credits at 30,000 and Path reputation at +75. If no eligible Path market exists, retain Nexerelin's spawn and log a warning.
- All non-fighter hulls gain native Shield Shunt and ITU, plus the agreed role-specific hullmods; existing hidden combat controllers stay intact. Armor bases unchanged. Guardians untouched.
- Core's campaign hull stores aggregate crew 600/1000, monthly supplies 40, fuel 15/LY; attached modules do not add a second logistics charge. Retained prior cargo/fuel storage and other campaign stats. Six standard variants receive a basic vanilla fit and current Guardians; no edits to test variants.
- Faithful Flock uses one persistent daily fleet check: Path reputation >= +50, no hyperspace, 1/3/5 crew at ordinary/Church or player/Path inhabited market systems, highest rate only, no stacking, capped by fleet free crew space.
- New ship systems are not included pending design. No native engine/campaign launch performed here.

## V0.9.27 — First campaign hotfix
- Native V0.9.26 log confirms Chalcedon start, 600 crew, Path commission and +75 reputation. Correct Breath tooltip text and matching highlight strings to use words instead of raw percent signs; preserve weapon mechanics.
- Core and trial core maximum campaign burn 6 -> 8. Rammer OP 100 -> 120 on attached, released and trial hulls. Equip the existing empty WS 109 large missile hardpoint with a Hurricane, matching WS 108. No new slots or art changes.
- Consolidate standard core and Rammer weapon groups to seven and six respectively, preserving original weapons and autofire settings. Candidate fix for absent selection highlighting; native HUD verification required. Existing saved loadouts may retain their old groups.


## V0.9.28 — Breath firing arc
- Widen starboard Breath turret sweep from 145 to 174 degrees (attached limits -165 to +9; released/trial rotate +90). No weapon spread, muzzle, damage, range or Java changes. Static packet clearance checked; native visual clearance and targeting pending.
