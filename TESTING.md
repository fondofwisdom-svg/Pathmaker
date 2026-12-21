# Testing Pathmaker

## Headless regression suite

Use Python 3 and a JDK supporting `javac --release 8`. Provide local Starsector development libraries (`starfarer.api.jar`, `starfarer_obf.jar`, `lwjgl.jar`, `lwjgl_util.jar`, `log4j-1.2.9.jar`) and Nexerelin's `ExerelinCore.jar` in a separate directory outside the repository.

```sh
python3 tests/run_tests.py --core /path/to/local/libraries
python3 tests/run_tests.py --core /path/to/local/libraries --package
```

The second command rebuilds the mod JAR only after the suite succeeds. The runner also accepts `--classpath` with the platform's classpath separator.

The retained Java tests cover geometry, weapon/damage regression, Guardian registration and flux, recruitment, propulsion, detachment damage and weapon restoration, and pre-release personality/system behavior. They do not instantiate the full game.

## Historical static tools

The Python `check_*.py` scripts and art-generation scripts are retained as development references. Several compare specific earlier builds and may require archived ZIPs or fixtures; they are not a current release gate. Inspect each script's arguments before running. Some require Pillow, NumPy, Shapely or OpenCV. Do not regenerate artwork casually.

## Native checks

Use a fresh Nexerelin Pathmaker start and normal combat/refit simulation. Check logistics and recruitment, weapon tooltips and firing arcs, AI engagement, built-in Guardian formation, detachment damage transfer, and automatic stern-first retreat. Check for crashes and unintended self-damage. The public build intentionally contains no development missions.

### V0.9.40 checks

Verify the core has zero-flux boost when otherwise eligible and Guardians orbit with Regroup locked. Destroy a Guardian and observe the redistribution and replacement. Confirm player-side released modules are blue, autonomous and still hostile to enemy ships; check normal post-battle resolution. Observe idle cargo exhaust, gradual thrust changes, and damaged engine scaling. Verify the Faithful Flock and Sacrificial Architecture built-in tooltips and absence from ordinary hullmod selection. Test Rammer travel and charge with Burn Drive, and Stare against missile-heavy enemies.

### V0.9.41 checks
Verify Guardian flux stats, starting rear Devastator, exhaust alignment in combat (including detached cargo), and loading an existing campaign. Existing ships may need the rear weapon refitted manually.

### V0.9.42 public alpha
Back up an existing save and load outside combat. Verify sensor stats, attached module hover, stationary cannon targets, Stare firing through friendly hulls and shields without damage or knockback, Breath nozzle and engine alignment. Check detached cargo exhaust. No native game run performed here.

### V0.9.43 public alpha
Verify the cannon holds fire against out-of-range, crossing and shield-edge-only targets, and remains manually fireable. Check friendly obstructions, native sensor UI, mirrored exhaust at idle and full thrust, and fighters passing above the replacement turrets. Back up and load the existing campaign outside combat. Headless tests do not establish native behavior.

### V0.9.44 campaign test
With a backed-up existing campaign, release the Rammer while close to a large station or hull, and verify it becomes solid immediately after clearing the Pathmaker; repeat for hunters and cargo. Verify attack and detonation behavior remains intact, and no released component clips the parent. Check fighters and Guardians crossing replacement weapon housings, including attached and detached ships, for correct occlusion and visible recoil. Verify the README disclosure. The early rendering layer is a candidate, not a confirmed visual fix.

### V0.9.45 damaged hull test
Back up a campaign in which the Pathmaker already has a D-mod. Load with the new build and enter at least two battles without restarting. Confirm Guardian regroup and orbit, module damage/detachment, cargo thrust, Answer recoil and firing, Breath/Prayers behavior, retreat, and persistent D-mods. Repeat after gaining more D-mods if feasible. Fighter layering was confirmed by the player in v0.9.44. Headless tests exercise the native API surface with simulated D-hull identities and controllers; no live combat was run here.

### V0.9.46 Prayers guidance test
With a backed-up existing campaign, observe both launchers on each side against a moving enemy at an angle. Verify missiles eject straight briefly, turn toward the enemy, reacquire after a target dies or phases, and continue steering after detachment or a second battle. Confirm normal equipped missiles remain unaffected. If they still fly straight, report whether gold trails are visible, which target type and whether the launcher is attached or released. Headless tests exercise the actual guidance code and native command selection with API proxies, not the native physics engine. When the minimal handoff has no JSON library, a test-only empty JSONObject type supplies the reflection signature; it implements no JSON functionality and is excluded from the production JAR.

### V0.9.47 — Breath cone, tooltip and hard flux
Test both attached and detached Hunters against narrow ships, irregular hulls and station modules. A ship's collision circle alone must not cause firing; a hull edge or raised shield arc actually intersecting a reliable spray lane within muzzle range should. Check both sides, partially reachable targets, fighters, out-of-range hulls and shield lowering. Nominal lane checks intentionally exclude a lone outer-lane hit because the outer lane is randomly omitted; actual lane jitter and native movement remain gameplay variables. Verify the effective DPS and per-volley values in Primary data. Headless tests passed with no damage, range, flux or mount changes.

Verify that sustained Breath fire builds hard flux on raised enemy shields. All six packet damage objects and the pre-hit shield callback explicitly set the native hard-flux flag. No change to the 150 percent shield/armor, 25 percent hull multipliers or shooter flux cost.

Aim preference check: on an irregular or elongated enemy, compare centre-facing fire with a reachable exposed hull edge. The turret periodically seeks the bearing with greater actual lane coverage, and checks the current muzzle cone every frame. Native ship motion and random lane jitter are still not simulated by the headless tests.

### V0.9.48 — Rotated Breath arcs
Turn the core through several headings; verify both Hunters acquire real targets in their mechanically allowed arcs and the starboard force-fire path remains gated by actual cone contact. Repeat after detachment and with a damaged hull.

### V0.9.49 — Martyr release hull lock
Under sustained fire, check the Rammer and other four modules immediately after crossing the 30% threshold, plus a retreat release at higher health. Confirm no further hull loss during the existing warning delay, no healing, armor damage still retained, and normal released damage handling (including the existing 90% reduction for 3 seconds). Native scripts that bypass the game's hull damage listener are not covered by this lock.

### V0.9.49 — Deployment and version checking
Verify the core shows 80 DP in the fleet deployment interface, while its unmodified recovery cost remains 65 supplies. Before a public update check, publish the playable ZIP as `Pathmaker-0.9.49-public-alpha-Fondofwisdom.zip` under GitHub tag `v0.9.49`, then publish `pathmaker.version` and `CHANGELOG.md` at the main-branch root. The metadata URLs are not live until those actions are complete. For subsequent releases update the ZIP URL, version number and changelog in step with mod_info.json. Test a local older Version Checker-enabled installation to verify an update appears and downloads the correct playable asset.

### V0.9.50 — Hull transfer compatibility
Test damage-triggered Rammer detachment with boosted max HP and other modules with or without external stat changes. Replacements should spawn at 30% of their own max hull, retaining armor damage. On retreat, compare the attached HP number with the released HP (capped at new max). Verify an 80 DP base with no Pathmaker +15 DP surcharge; effective recovery supplies remain 65 before other modifiers. For future public release use tag v0.9.50 and the exact corresponding public asset name in pathmaker.version. No live update check until publishing.

### V0.9.51 — Discovery
Start a fresh normal Nexerelin campaign, verify the log contains one placement message, then locate the wreck in a reachable, uninhabited non-core system near a planet. Verify the dialog, native recovery, intact module setup and no replacement wreck after recovery, abandonment, or save/reload. New campaigns with different seeds can choose different eligible planets. Start the custom Pathmaker campaign and verify no discovery wreck is created. Load an existing campaign with a Pathmaker in the active fleet or storage and verify no extra wreck appears. Load a backed-up existing campaign without one and verify placement. Old campaigns with a Pathmaker that was lost before this patch cannot be identified reliably. Test recruitment at -51, -50, -49 and neutral reputation. Headless tests cover filters, selection, persistent markers and recruitment boundary; game world placement and UI are not simulated.


### V0.9.52 — Guaranteed recovery
Locate the discovery wreck with zero story points; verify ordinary recovery is available. Cancel the ship picker and leave the interaction, save/reload, and return after time passes. Verify the same wreck remains recoverable. Recover the ship and verify no duplicate appears on reload. Repeat with an unrecovered v0.9.51 wreck in a backed-up existing campaign. Check normal repair requirements and D-mods. Headless tests verify policy flags, persistence tags and idempotent migration without replacing ship entries; the live recovery dialog is not simulated.


### V0.9.53 — Refit slot outlines
Open a backed-up campaign in refit, select each attached module, and verify all empty and equipped slot outlines appear above its artwork without requiring hover. Test weapon picker, hover/arcs, zoom, switching back to core, different UI scaling and other ships. Verify both docked and fleet refit and leave the refit tab; ensure no overlays remain elsewhere. Test a damaged/recovered Pathmaker and a clean custom start. Native UI is not available in the headless test environment; 26 checks exercise scope/version policy only. The isolated bridge uses RC10 native UI classes and disables itself on any exception or linkage failure, retaining normal refit.


### V0.9.54 — Panel-local refit redraw
Repeat v0.9.53 checklist, including refit while docked versus in space. Check weapon picker and other ship UI, module switching, returning to core, zoom and closing refit. The new panel is in the native refit hierarchy instead of a global late draw pass. If outlines still do not appear, inspect starsector.log for “Pathmaker refit slot overlay rendered” or “Pathmaker refit overlay disabled”; no repeated frame logging. Native UI requires the game runtime.

### V1.0.0 release

Same functional source and assets as v0.9.54; re-run the headless regression suite and verify ZIP contents. Player confirmed the module refit overlay and normal discovery in the test cycle. Back up an existing campaign before upgrading; verify loading, the normal discovery wreck and the custom start's exclusion, AI combat, detachment and retreat. Verify the launcher shows 1.0.0 and test TriOS download after publishing the matching GitHub tag and attachment. Native full-campaign and arbitrary mod-combination coverage is not established.
