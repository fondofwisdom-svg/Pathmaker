Pathmaker 0.5.4
Based on 0.5.3. Released rammer speed 600, acceleration 300, scripted charge 1000; forward collision bounds inset 15%, actual hull-edge contact and continued thrust during fuse. Other modules and retreat unchanged. In-game testing required.

V0.5.5 adds Armor Range and Shield Range missions. F8 triggers one module in these missions only. Restart to reset targets. Ludd's Answer not yet implemented.

0.6.1: Ludd's Answer test update. 450 projectile speed, custom hammer sprite and original synthesized single bell strike (no external samples). Shield damage multiplier 3, overload continuation based on remaining damage fraction, otherwise 20 EMP-only hits at random weapon/engine locations. Runtime behavior requires testing. Barrel recoil animation not implemented.

0.6.11: visual barrel recoil; closing-speed kinetic damage (8 per unit, capped 10000), 5000 HE fuse unchanged. Retreat sound uses combat-scoped refresh, no HUD penetration diagnostics. Cannon collision unchanged. Runtime testing required.

0.6.17: native rammer contact fuse shortened to 0.15 seconds; shield trial target moved to 4000 units ahead and map enlarged. Runtime testing required.

V0.6.18: Hunters detonate on active shield or hull contact. Rammer Shield Trial: F8 rammer, F9 next hunter; target brakes after collision.

V0.8.1: Ludd's Prayers gains a subtle golden in-flight glow and detached reload interval of 2 seconds (4x attached rate). Runtime testing required.

V0.8.5: Ludd's Breath uses independent 20-damage plasma shots at nominal 20 shots/sec, 5 flux/shot, 24-degree spread, 1000 range. Purification multipliers retained. Golden particle plume follows active projectiles. No external mod scripts/assets imported. Actual cadence, cone coverage, shield flux, armor and hull damage, and both mounting sides require in-game testing. Projectile armor reduction differs from continuous beams. Firing audio omitted in this experimental build rather than repeating a laser loop on each shot.

V0.8.6: Ludd's Breath uses six collision packets per native paid shot (nominal 120 packets/sec per weapon), transparent rays and dense overlapping golden smoke/plasma. Native shield damage retained; hull-side packets batched by armor grid cell and source every 0.12 sec. Nominal full coverage damage unchanged; replayed hull-side damage, armor reduction, visuals, and runtime performance require in-game testing. No new external assets.
V0.8.7: 20 degree nominal cone, neutral energy base 400 DPS with 1.5x shield/armor and 0.25x hull multipliers (600/600/100 nominal before reductions). Existing soft flux, packet rate, armor-cell batching and flux cost preserved. Localized cosmetic heat patches, shield contact shimmer and sparks; no extra damage. Runtime verification required.

V0.9.0 Ludd's Grace prototype: added a wide curved guardian fighter sprite, two 2-fighter guardian wings on a dedicated test variant, and a mission-only orbital formation controller. Up to four unarmed guardians distribute evenly around the Pathmaker (one rotates; two form an opposing pair; three form a triangle; four complete the circle). Each carries a 90-degree native OMNI shield, offset to the Pathmaker's center at a 520-unit radius and tinted green. Guardians orbit at 440 units, use FIGHTER collision class (no ship-body collisions, still weapon/projectile vulnerable), remain in formation while overloaded, and use a 45-second wing refit interval. Each guardian: 1500 hull, 350 armor, 2000 flux, 100 dissipation, 1.5 shield flux-per-damage, 0.6 shield upkeep multiplier. New test mission: pm_guardian_test. Runtime formation, offset shield collision, overload, and replacement behavior require in-game verification. Stable V0.8.7 retained as the prior build.

V0.9.1: Packaging hotfix. Include all compiled classes, including GuardianFormation$1. No gameplay changes.

V0.9.2: Guardian sprite rotated into standard forward-up orientation and scaled to 64x24 with matching bounds and engines. Orbit radius 392 and common shield radius 410; newly launched or replacement guardians travel from their source bay on a 2.5-second eased curved path before enabling their shield. The fighter remains centered behind its own arc. No changes to flux, armor, hull or other weapon statistics. Mission-only prototype; visual alignment, launch behavior and shield coverage require runtime testing.

V0.9.3: Eight unarmed guardians (four per bay), 45-degree green shield segments with 0.8-second active arc expansion after joining or overload recovery. 750 hull, 350 armor, 1000 flux, 50 dissipation per guardian; other guardian stats unchanged. Released rammer 7000 hull, 2500 armor, 36 degree/sec turn cap, 75 turn acceleration; collision and explosion unchanged. Attached cargo modules provide up to +3 speed and +2 acceleration each, scaled by working engines, and their exhaust responds to forward thrust. Existing weapon files unchanged. Guardian formation remains mission-only. Runtime verification required.

V0.9.4: Prayers reload 6 seconds attached, 1.5 seconds detached; initial staggering adjusted. Breath has no firing audio; unchanged.

0.9.5: Vanilla laser intro/loop at reduced volume; Breath uses a sustained low-tech cruiser engine loop, triggered by actual shots. Supplemental audio for attached cargo thrust, orbiting guardians and emergency retreat. Native low-tech engines remain unchanged. No new sound assets bundled.

V0.9.6: Scripted guardian launch origin moved 24 units aft to painted bay center, native launch slots unchanged. Breath audio loop volume increased from 0.40 to 0.55. Runtime verification required.

V0.9.7: Sacrificial HE yields: hunters 7500, rammer 12500, cargo 20000. Existing falloff, premature multipliers and separation protection unchanged. Runtime calibration required.
