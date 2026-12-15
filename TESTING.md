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
