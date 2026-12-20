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
