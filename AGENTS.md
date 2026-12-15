# Pathmaker contributor instructions

## Scope and architecture
- Target Starsector 0.98.5a-RC10, Java 8 bytecode, and Nexerelin 0.12.3c. Do not introduce additional hard dependencies without approval.
- Keep code readable, with descriptive names and small, focused classes. Keep shared helpers in `src/pathmaker`, weapon logic in `weapons/`, guardian logic in `guardians/`, rendering in `housings/`, module lifecycle and retreat in `martyrdom/`, and campaign/Nexerelin integration in `campaign/` and `nex/`.
- Prefer native APIs; verify methods against local game libraries. Avoid reflection in production, speculative abstractions, shared vanilla-spec mutations, and unnecessary per-frame allocations or fleet-wide scans. Cache resources and throttle noncritical polling without altering damage or collision timing.
- Preserve serialized identities and provide migrations for save-affecting changes. Keep diagnostics rate-limited and use game logging.

## Gameplay invariants
- No assembled or detached ship component may gain a shield, including through Makeshift Shields. Guardian shields are intentional exceptions.
- Preserve native hull-size classifications, built-in Guardian wings, orbital shields, damage and ammunition transfer, and full weapon/engine restoration on detachment.
- Preserve emergency stern-first retreat, automatic Ludd's Reversal, native exit handling, and retreat music cleanup.
- Preserve approved weapon stats, mount geometry, officer behavior and campaign logistics unless a change is explicitly agreed. Do not silently rebalance during refactoring.
- Keep Faithful Flock recruitment nonstacking and reputation-gated. Keep Nexerelin integration isolated.

## Build and verification
- Inspect current source and configuration before editing. Make narrowly scoped changes and review diffs.
- Run the headless suite using the local dependencies described in TESTING.md. Build a clean JAR with `--package` after tests pass. Add regression coverage for fixes where feasible.
- Verify configuration references and ZIP layout. Distinguish static/headless checks from actual gameplay testing. Never claim unperformed tests.
- Keep development missions out of public builds. Historical fixture scripts may require older archives; see TESTING.md.
- Update CHANGELOG.md for behavior changes and document remaining limitations. Preserve Git history.
- Never commit proprietary game libraries, dependency JARs, personal logs, credentials, or unlicensed third-party material. See LICENSE.txt.
