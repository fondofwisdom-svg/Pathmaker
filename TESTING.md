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
