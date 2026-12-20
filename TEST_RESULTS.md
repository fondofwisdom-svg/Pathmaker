# V0.9.48 verification

Full headless regression suite and rebuilt production JAR passed. 72 additional rotating-arc and force-fire checks cover six hull identities and four headings. Native combat confirmation still pending.

```
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: pm48/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (31 source files)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
Test-only JSON type stub (no JSON behavior exercised)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
PASS Breath rejects empty collision circle in current cone
PASS Breath hits exposed hull edge in inner lane while centre outside cone
PASS Breath rejects real hull outside muzzle range
PASS Breath accepts hull edge in range although centre out of range
PASS Breath accepts real raised shield contact
PASS Breath rejects uncovered shield arc
PASS Breath rejects lowered shield
PASS Autofire holds while aimed at empty circle
PASS Autofire finds accessible edge of off-centre hull
PASS Autofire holds while actual muzzle faces away
PASS Autofire resumes when real inner spray intersects
PASS Breath aims at the actual exposed hull to improve spray coverage
PASS Autofire still rejects fighters
PASS pm_port heading 0.0 targets world-space arc
PASS pm_port heading 0.0 force-fire respects side
PASS pm_port heading 0.0 does not force-fire away from actual enemy
PASS pm_port heading 90.0 targets world-space arc
PASS pm_port heading 90.0 force-fire respects side
PASS pm_port heading 90.0 does not force-fire away from actual enemy
PASS pm_port heading 180.0 targets world-space arc
PASS pm_port heading 180.0 force-fire respects side
PASS pm_port heading 180.0 does not force-fire away from actual enemy
PASS pm_port heading 270.0 targets world-space arc
PASS pm_port heading 270.0 force-fire respects side
PASS pm_port heading 270.0 does not force-fire away from actual enemy
PASS pm_starboard heading 0.0 targets world-space arc
PASS pm_starboard heading 0.0 force-fire respects side
PASS pm_starboard heading 0.0 does not force-fire away from actual enemy
PASS pm_starboard heading 90.0 targets world-space arc
PASS pm_starboard heading 90.0 force-fire respects side
PASS pm_starboard heading 90.0 does not force-fire away from actual enemy
PASS pm_starboard heading 180.0 targets world-space arc
PASS pm_starboard heading 180.0 force-fire respects side
PASS pm_starboard heading 180.0 does not force-fire away from actual enemy
PASS pm_starboard heading 270.0 targets world-space arc
PASS pm_starboard heading 270.0 force-fire respects side
PASS pm_starboard heading 270.0 does not force-fire away from actual enemy
PASS pm_port_released heading 0.0 targets world-space arc
PASS pm_port_released heading 0.0 force-fire respects side
PASS pm_port_released heading 0.0 does not force-fire away from actual enemy
PASS pm_port_released heading 90.0 targets world-space arc
PASS pm_port_released heading 90.0 force-fire respects side
PASS pm_port_released heading 90.0 does not force-fire away from actual enemy
PASS pm_port_released heading 180.0 targets world-space arc
PASS pm_port_released heading 180.0 force-fire respects side
PASS pm_port_released heading 180.0 does not force-fire away from actual enemy
PASS pm_port_released heading 270.0 targets world-space arc
PASS pm_port_released heading 270.0 force-fire respects side
PASS pm_port_released heading 270.0 does not force-fire away from actual enemy
PASS pm_starboard_released heading 0.0 targets world-space arc
PASS pm_starboard_released heading 0.0 force-fire respects side
PASS pm_starboard_released heading 0.0 does not force-fire away from actual enemy
PASS pm_starboard_released heading 90.0 targets world-space arc
PASS pm_starboard_released heading 90.0 force-fire respects side
PASS pm_starboard_released heading 90.0 does not force-fire away from actual enemy
PASS pm_starboard_released heading 180.0 targets world-space arc
PASS pm_starboard_released heading 180.0 force-fire respects side
PASS pm_starboard_released heading 180.0 does not force-fire away from actual enemy
PASS pm_starboard_released heading 270.0 targets world-space arc
PASS pm_starboard_released heading 270.0 force-fire respects side
PASS pm_starboard_released heading 270.0 does not force-fire away from actual enemy
PASS pm_starboard_default_D heading 0.0 targets world-space arc
PASS pm_starboard_default_D heading 0.0 force-fire respects side
PASS pm_starboard_default_D heading 0.0 does not force-fire away from actual enemy
PASS pm_starboard_default_D heading 90.0 targets world-space arc
PASS pm_starboard_default_D heading 90.0 force-fire respects side
PASS pm_starboard_default_D heading 90.0 does not force-fire away from actual enemy
PASS pm_starboard_default_D heading 180.0 targets world-space arc
PASS pm_starboard_default_D heading 180.0 force-fire respects side
PASS pm_starboard_default_D heading 180.0 does not force-fire away from actual enemy
PASS pm_starboard_default_D heading 270.0 targets world-space arc
PASS pm_starboard_default_D heading 270.0 force-fire respects side
PASS pm_starboard_default_D heading 270.0 does not force-fire away from actual enemy
PASS pm_starboard_released_default_D heading 0.0 targets world-space arc
PASS pm_starboard_released_default_D heading 0.0 force-fire respects side
PASS pm_starboard_released_default_D heading 0.0 does not force-fire away from actual enemy
PASS pm_starboard_released_default_D heading 90.0 targets world-space arc
PASS pm_starboard_released_default_D heading 90.0 force-fire respects side
PASS pm_starboard_released_default_D heading 90.0 does not force-fire away from actual enemy
PASS pm_starboard_released_default_D heading 180.0 targets world-space arc
PASS pm_starboard_released_default_D heading 180.0 force-fire respects side
PASS pm_starboard_released_default_D heading 180.0 does not force-fire away from actual enemy
PASS pm_starboard_released_default_D heading 270.0 targets world-space arc
PASS pm_starboard_released_default_D heading 270.0 force-fire respects side
PASS pm_starboard_released_default_D heading 270.0 does not force-fire away from actual enemy
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath shield callback explicitly forces hard flux
PASS Every Breath packet forces hard flux and preserves one-sixth volley damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 32 bug regression assertions passed
PASS ordinary core recognized
PASS default D-hull core recognized even without parent metadata
PASS repeated damaged suffix still recognized
PASS explicit D-parent core recognized
PASS D-hull base fallback recognized
PASS unrelated damaged cruiser not treated as core
PASS unrelated derivative not treated as core
PASS null ship is not a core
PASS pm_assault ordinary module recognized
PASS pm_assault damaged module recognized
PASS pm_assault damaged module resolves original release hull id
PASS pm_assault damaged released hull not mistaken for attached module
PASS pm_assault damaged released identity stays released
PASS pm_port ordinary module recognized
PASS pm_port damaged module recognized
PASS pm_port damaged module resolves original release hull id
PASS pm_port damaged released hull not mistaken for attached module
PASS pm_port damaged released identity stays released
PASS pm_starboard ordinary module recognized
PASS pm_starboard damaged module recognized
PASS pm_starboard damaged module resolves original release hull id
PASS pm_starboard damaged released hull not mistaken for attached module
PASS pm_starboard damaged released identity stays released
PASS pm_transport ordinary module recognized
PASS pm_transport damaged module recognized
PASS pm_transport damaged module resolves original release hull id
PASS pm_transport damaged released hull not mistaken for attached module
PASS pm_transport damaged released identity stays released
PASS pm_transport_r ordinary module recognized
PASS pm_transport_r damaged module recognized
PASS pm_transport_r damaged module resolves original release hull id
PASS pm_transport_r damaged released hull not mistaken for attached module
PASS pm_transport_r damaged released identity stays released
PASS 0 D-mods: exactly one controller of each kind registered
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 0 D-mods: Guardians locked in formation mode
PASS 0 D-mods: sacrificial architecture attaches module listener
PASS 0 D-mods: damage list untouched
PASS 0 D-mods: cannon recoil recognizes assault
PASS 1 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 1 D-mods: Guardians locked in formation mode
PASS 1 D-mods: sacrificial architecture attaches module listener
PASS 1 D-mods: damage list untouched
PASS 1 D-mods: cannon recoil recognizes assault
PASS 2 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 2 D-mods: Guardians locked in formation mode
PASS 2 D-mods: sacrificial architecture attaches module listener
PASS 2 D-mods: damage list untouched
PASS 2 D-mods: cannon recoil recognizes assault
PASS 3 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 3 D-mods: Guardians locked in formation mode
PASS 3 D-mods: sacrificial architecture attaches module listener
PASS 3 D-mods: damage list untouched
PASS 3 D-mods: cannon recoil recognizes assault
PASS 4 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 4 D-mods: Guardians locked in formation mode
PASS 4 D-mods: sacrificial architecture attaches module listener
PASS 4 D-mods: damage list untouched
PASS 4 D-mods: cannon recoil recognizes assault
PASS 5 D-mods: exactly one controller of each kind registered
5    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 5 D-mods: Guardians locked in formation mode
PASS 5 D-mods: sacrificial architecture attaches module listener
PASS 5 D-mods: damage list untouched
PASS 5 D-mods: cannon recoil recognizes assault
PASS damaged hull identity suite (63 assertions)
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS Prayers ejection stays straight and accelerates
PASS Prayers turn left after ejection
PASS Prayers turn right after ejection
PASS Friendly redirect cannot replace valid lock
PASS Prayers reacquire after target dies
PASS Aligned Prayers maintain straight thrust
PASS Prayers counter-steer to arrest angular momentum
PASS No valid targets: no turn or friendly lock
PASS Prayers reacquire after phase ends
PASS Native AI hook selects PrayerGuidance
PASS Native AI hook leaves other missiles alone
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS damaged-id and ordinary healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
26   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor and layer suite (4 assertions)
PASS pm_assault overlapping core remains collision-free
PASS pm_assault overlapping remaining module remains collision-free
PASS pm_assault clear while still inside navigation field
PASS pm_assault collision restored immediately without timer or routing gate
PASS pm_assault separation-only speed modifier cleared
PASS pm_assault collision stays restored
PASS pm_port overlapping core remains collision-free
PASS pm_port overlapping remaining module remains collision-free
PASS pm_port clear while still inside navigation field
PASS pm_port collision restored immediately without timer or routing gate
PASS pm_port separation-only speed modifier cleared
PASS pm_port collision stays restored
PASS pm_starboard overlapping core remains collision-free
PASS pm_starboard overlapping remaining module remains collision-free
PASS pm_starboard clear while still inside navigation field
PASS pm_starboard collision restored immediately without timer or routing gate
PASS pm_starboard separation-only speed modifier cleared
PASS pm_starboard collision stays restored
PASS pm_transport overlapping core remains collision-free
PASS pm_transport overlapping remaining module remains collision-free
PASS pm_transport clear while still inside navigation field
PASS pm_transport collision restored immediately without timer or routing gate
PASS pm_transport separation-only speed modifier cleared
PASS pm_transport collision stays restored
PASS pm_transport_r overlapping core remains collision-free
PASS pm_transport_r overlapping remaining module remains collision-free
PASS pm_transport_r clear while still inside navigation field
PASS pm_transport_r collision restored immediately without timer or routing gate
PASS pm_transport_r separation-only speed modifier cleared
PASS pm_transport_r collision stays restored
PASS separation collision suite (30 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (57 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence

```

# V0.9.47 verification

Clean Java 8-targeted production compilation, complete headless suite and identical rebuilt JAR passed. Fifteen new Breath checks (13 targeting/aim checks, two hard-flux checks) passed. No native battle was run here for this release; the player confirmed missile tracking, fighter layering and the damaged-hull fix in earlier campaign builds.

```
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: pm47/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (31 source files)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
Test-only JSON type stub (no JSON behavior exercised)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
PASS Breath rejects empty collision circle in current cone
PASS Breath hits exposed hull edge in inner lane while centre outside cone
PASS Breath rejects real hull outside muzzle range
PASS Breath accepts hull edge in range although centre out of range
PASS Breath accepts real raised shield contact
PASS Breath rejects uncovered shield arc
PASS Breath rejects lowered shield
PASS Autofire holds while aimed at empty circle
PASS Autofire finds accessible edge of off-centre hull
PASS Autofire holds while actual muzzle faces away
PASS Autofire resumes when real inner spray intersects
PASS Breath aims at the actual exposed hull to improve spray coverage
PASS Autofire still rejects fighters
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath shield callback explicitly forces hard flux
PASS Every Breath packet forces hard flux and preserves one-sixth volley damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 32 bug regression assertions passed
PASS ordinary core recognized
PASS default D-hull core recognized even without parent metadata
PASS repeated damaged suffix still recognized
PASS explicit D-parent core recognized
PASS D-hull base fallback recognized
PASS unrelated damaged cruiser not treated as core
PASS unrelated derivative not treated as core
PASS null ship is not a core
PASS pm_assault ordinary module recognized
PASS pm_assault damaged module recognized
PASS pm_assault damaged module resolves original release hull id
PASS pm_assault damaged released hull not mistaken for attached module
PASS pm_assault damaged released identity stays released
PASS pm_port ordinary module recognized
PASS pm_port damaged module recognized
PASS pm_port damaged module resolves original release hull id
PASS pm_port damaged released hull not mistaken for attached module
PASS pm_port damaged released identity stays released
PASS pm_starboard ordinary module recognized
PASS pm_starboard damaged module recognized
PASS pm_starboard damaged module resolves original release hull id
PASS pm_starboard damaged released hull not mistaken for attached module
PASS pm_starboard damaged released identity stays released
PASS pm_transport ordinary module recognized
PASS pm_transport damaged module recognized
PASS pm_transport damaged module resolves original release hull id
PASS pm_transport damaged released hull not mistaken for attached module
PASS pm_transport damaged released identity stays released
PASS pm_transport_r ordinary module recognized
PASS pm_transport_r damaged module recognized
PASS pm_transport_r damaged module resolves original release hull id
PASS pm_transport_r damaged released hull not mistaken for attached module
PASS pm_transport_r damaged released identity stays released
PASS 0 D-mods: exactly one controller of each kind registered
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 0 D-mods: Guardians locked in formation mode
PASS 0 D-mods: sacrificial architecture attaches module listener
PASS 0 D-mods: damage list untouched
PASS 0 D-mods: cannon recoil recognizes assault
PASS 1 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 1 D-mods: Guardians locked in formation mode
PASS 1 D-mods: sacrificial architecture attaches module listener
PASS 1 D-mods: damage list untouched
PASS 1 D-mods: cannon recoil recognizes assault
PASS 2 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 2 D-mods: Guardians locked in formation mode
PASS 2 D-mods: sacrificial architecture attaches module listener
PASS 2 D-mods: damage list untouched
PASS 2 D-mods: cannon recoil recognizes assault
PASS 3 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 3 D-mods: Guardians locked in formation mode
PASS 3 D-mods: sacrificial architecture attaches module listener
PASS 3 D-mods: damage list untouched
PASS 3 D-mods: cannon recoil recognizes assault
PASS 4 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 4 D-mods: Guardians locked in formation mode
PASS 4 D-mods: sacrificial architecture attaches module listener
PASS 4 D-mods: damage list untouched
PASS 4 D-mods: cannon recoil recognizes assault
PASS 5 D-mods: exactly one controller of each kind registered
5    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 5 D-mods: Guardians locked in formation mode
PASS 5 D-mods: sacrificial architecture attaches module listener
PASS 5 D-mods: damage list untouched
PASS 5 D-mods: cannon recoil recognizes assault
PASS damaged hull identity suite (63 assertions)
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS Prayers ejection stays straight and accelerates
PASS Prayers turn left after ejection
PASS Prayers turn right after ejection
PASS Friendly redirect cannot replace valid lock
PASS Prayers reacquire after target dies
PASS Aligned Prayers maintain straight thrust
PASS Prayers counter-steer to arrest angular momentum
PASS No valid targets: no turn or friendly lock
PASS Prayers reacquire after phase ends
PASS Native AI hook selects PrayerGuidance
PASS Native AI hook leaves other missiles alone
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS damaged-id and ordinary healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
26   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor and layer suite (4 assertions)
PASS pm_assault overlapping core remains collision-free
PASS pm_assault overlapping remaining module remains collision-free
PASS pm_assault clear while still inside navigation field
PASS pm_assault collision restored immediately without timer or routing gate
PASS pm_assault separation-only speed modifier cleared
PASS pm_assault collision stays restored
PASS pm_port overlapping core remains collision-free
PASS pm_port overlapping remaining module remains collision-free
PASS pm_port clear while still inside navigation field
PASS pm_port collision restored immediately without timer or routing gate
PASS pm_port separation-only speed modifier cleared
PASS pm_port collision stays restored
PASS pm_starboard overlapping core remains collision-free
PASS pm_starboard overlapping remaining module remains collision-free
PASS pm_starboard clear while still inside navigation field
PASS pm_starboard collision restored immediately without timer or routing gate
PASS pm_starboard separation-only speed modifier cleared
PASS pm_starboard collision stays restored
PASS pm_transport overlapping core remains collision-free
PASS pm_transport overlapping remaining module remains collision-free
PASS pm_transport clear while still inside navigation field
PASS pm_transport collision restored immediately without timer or routing gate
PASS pm_transport separation-only speed modifier cleared
PASS pm_transport collision stays restored
PASS pm_transport_r overlapping core remains collision-free
PASS pm_transport_r overlapping remaining module remains collision-free
PASS pm_transport_r clear while still inside navigation field
PASS pm_transport_r collision restored immediately without timer or routing gate
PASS pm_transport_r separation-only speed modifier cleared
PASS pm_transport_r collision stays restored
PASS separation collision suite (30 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (57 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence

```

# V0.9.46 verification
Clean production compilation, headless suite and JAR equivalence passed. Eleven new Prayers checks cover straight ejection, both steering directions, invalid target redirects, reacquisition, aligned flight, angular braking and AI selection isolation. The minimal development dependency set required a test-only JSON signature stub for API reflection. No native battle was run.

```
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: pm46/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (31 source files)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
Test-only JSON type stub (no JSON behavior exercised)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 30 bug regression assertions passed
PASS ordinary core recognized
PASS default D-hull core recognized even without parent metadata
PASS repeated damaged suffix still recognized
PASS explicit D-parent core recognized
PASS D-hull base fallback recognized
PASS unrelated damaged cruiser not treated as core
PASS unrelated derivative not treated as core
PASS null ship is not a core
PASS pm_assault ordinary module recognized
PASS pm_assault damaged module recognized
PASS pm_assault damaged module resolves original release hull id
PASS pm_assault damaged released hull not mistaken for attached module
PASS pm_assault damaged released identity stays released
PASS pm_port ordinary module recognized
PASS pm_port damaged module recognized
PASS pm_port damaged module resolves original release hull id
PASS pm_port damaged released hull not mistaken for attached module
PASS pm_port damaged released identity stays released
PASS pm_starboard ordinary module recognized
PASS pm_starboard damaged module recognized
PASS pm_starboard damaged module resolves original release hull id
PASS pm_starboard damaged released hull not mistaken for attached module
PASS pm_starboard damaged released identity stays released
PASS pm_transport ordinary module recognized
PASS pm_transport damaged module recognized
PASS pm_transport damaged module resolves original release hull id
PASS pm_transport damaged released hull not mistaken for attached module
PASS pm_transport damaged released identity stays released
PASS pm_transport_r ordinary module recognized
PASS pm_transport_r damaged module recognized
PASS pm_transport_r damaged module resolves original release hull id
PASS pm_transport_r damaged released hull not mistaken for attached module
PASS pm_transport_r damaged released identity stays released
PASS 0 D-mods: exactly one controller of each kind registered
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 0 D-mods: Guardians locked in formation mode
PASS 0 D-mods: sacrificial architecture attaches module listener
PASS 0 D-mods: damage list untouched
PASS 0 D-mods: cannon recoil recognizes assault
PASS 1 D-mods: exactly one controller of each kind registered
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 1 D-mods: Guardians locked in formation mode
PASS 1 D-mods: sacrificial architecture attaches module listener
PASS 1 D-mods: damage list untouched
PASS 1 D-mods: cannon recoil recognizes assault
PASS 2 D-mods: exactly one controller of each kind registered
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 2 D-mods: Guardians locked in formation mode
PASS 2 D-mods: sacrificial architecture attaches module listener
PASS 2 D-mods: damage list untouched
PASS 2 D-mods: cannon recoil recognizes assault
PASS 3 D-mods: exactly one controller of each kind registered
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 3 D-mods: Guardians locked in formation mode
PASS 3 D-mods: sacrificial architecture attaches module listener
PASS 3 D-mods: damage list untouched
PASS 3 D-mods: cannon recoil recognizes assault
PASS 4 D-mods: exactly one controller of each kind registered
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 4 D-mods: Guardians locked in formation mode
PASS 4 D-mods: sacrificial architecture attaches module listener
PASS 4 D-mods: damage list untouched
PASS 4 D-mods: cannon recoil recognizes assault
PASS 5 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 5 D-mods: Guardians locked in formation mode
PASS 5 D-mods: sacrificial architecture attaches module listener
PASS 5 D-mods: damage list untouched
PASS 5 D-mods: cannon recoil recognizes assault
PASS damaged hull identity suite (63 assertions)
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS Prayers ejection stays straight and accelerates
PASS Prayers turn left after ejection
PASS Prayers turn right after ejection
PASS Friendly redirect cannot replace valid lock
PASS Prayers reacquire after target dies
PASS Aligned Prayers maintain straight thrust
PASS Prayers counter-steer to arrest angular momentum
PASS No valid targets: no turn or friendly lock
PASS Prayers reacquire after phase ends
PASS Native AI hook selects PrayerGuidance
PASS Native AI hook leaves other missiles alone
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS damaged-id and ordinary healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
17   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor and layer suite (4 assertions)
PASS pm_assault overlapping core remains collision-free
PASS pm_assault overlapping remaining module remains collision-free
PASS pm_assault clear while still inside navigation field
PASS pm_assault collision restored immediately without timer or routing gate
PASS pm_assault separation-only speed modifier cleared
PASS pm_assault collision stays restored
PASS pm_port overlapping core remains collision-free
PASS pm_port overlapping remaining module remains collision-free
PASS pm_port clear while still inside navigation field
PASS pm_port collision restored immediately without timer or routing gate
PASS pm_port separation-only speed modifier cleared
PASS pm_port collision stays restored
PASS pm_starboard overlapping core remains collision-free
PASS pm_starboard overlapping remaining module remains collision-free
PASS pm_starboard clear while still inside navigation field
PASS pm_starboard collision restored immediately without timer or routing gate
PASS pm_starboard separation-only speed modifier cleared
PASS pm_starboard collision stays restored
PASS pm_transport overlapping core remains collision-free
PASS pm_transport overlapping remaining module remains collision-free
PASS pm_transport clear while still inside navigation field
PASS pm_transport collision restored immediately without timer or routing gate
PASS pm_transport separation-only speed modifier cleared
PASS pm_transport collision stays restored
PASS pm_transport_r overlapping core remains collision-free
PASS pm_transport_r overlapping remaining module remains collision-free
PASS pm_transport_r clear while still inside navigation field
PASS pm_transport_r collision restored immediately without timer or routing gate
PASS pm_transport_r separation-only speed modifier cleared
PASS pm_transport_r collision stays restored
PASS separation collision suite (30 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (55 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence

```

# V0.9.45 verification

Clean Java 8 source/target build with supplied dependencies. Same compiler limitation as v0.9.44: -source 8 -target 8 used in place of --release 8. All 238 headless assertions passed (63 new damaged-hull assertions). Tests include default and explicit D-hull identities, all five attached/released roles, sequential controller registration with simulated damaged variants, Guardian regroup, detachment listener registration, cannon recoil recognition, and damaged-ID cargo propulsion. The fixtures exercise recognition, not native D-mod acquisition or live combat. The user's v0.9.44 fighter layering confirmation is retained.

```text
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: /workspace/scratch/f54c82fdff08/pm45/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (31 source files)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 30 bug regression assertions passed
PASS ordinary core recognized
PASS default D-hull core recognized even without parent metadata
PASS repeated damaged suffix still recognized
PASS explicit D-parent core recognized
PASS D-hull base fallback recognized
PASS unrelated damaged cruiser not treated as core
PASS unrelated derivative not treated as core
PASS null ship is not a core
PASS pm_assault ordinary module recognized
PASS pm_assault damaged module recognized
PASS pm_assault damaged module resolves original release hull id
PASS pm_assault damaged released hull not mistaken for attached module
PASS pm_assault damaged released identity stays released
PASS pm_port ordinary module recognized
PASS pm_port damaged module recognized
PASS pm_port damaged module resolves original release hull id
PASS pm_port damaged released hull not mistaken for attached module
PASS pm_port damaged released identity stays released
PASS pm_starboard ordinary module recognized
PASS pm_starboard damaged module recognized
PASS pm_starboard damaged module resolves original release hull id
PASS pm_starboard damaged released hull not mistaken for attached module
PASS pm_starboard damaged released identity stays released
PASS pm_transport ordinary module recognized
PASS pm_transport damaged module recognized
PASS pm_transport damaged module resolves original release hull id
PASS pm_transport damaged released hull not mistaken for attached module
PASS pm_transport damaged released identity stays released
PASS pm_transport_r ordinary module recognized
PASS pm_transport_r damaged module recognized
PASS pm_transport_r damaged module resolves original release hull id
PASS pm_transport_r damaged released hull not mistaken for attached module
PASS pm_transport_r damaged released identity stays released
PASS 0 D-mods: exactly one controller of each kind registered
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 0 D-mods: Guardians locked in formation mode
PASS 0 D-mods: sacrificial architecture attaches module listener
PASS 0 D-mods: damage list untouched
PASS 0 D-mods: cannon recoil recognizes assault
PASS 1 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 1 D-mods: Guardians locked in formation mode
PASS 1 D-mods: sacrificial architecture attaches module listener
PASS 1 D-mods: damage list untouched
PASS 1 D-mods: cannon recoil recognizes assault
PASS 2 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 2 D-mods: Guardians locked in formation mode
PASS 2 D-mods: sacrificial architecture attaches module listener
PASS 2 D-mods: damage list untouched
PASS 2 D-mods: cannon recoil recognizes assault
PASS 3 D-mods: exactly one controller of each kind registered
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 3 D-mods: Guardians locked in formation mode
PASS 3 D-mods: sacrificial architecture attaches module listener
PASS 3 D-mods: damage list untouched
PASS 3 D-mods: cannon recoil recognizes assault
PASS 4 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 4 D-mods: Guardians locked in formation mode
PASS 4 D-mods: sacrificial architecture attaches module listener
PASS 4 D-mods: damage list untouched
PASS 4 D-mods: cannon recoil recognizes assault
PASS 5 D-mods: exactly one controller of each kind registered
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 5 D-mods: Guardians locked in formation mode
PASS 5 D-mods: sacrificial architecture attaches module listener
PASS 5 D-mods: damage list untouched
PASS 5 D-mods: cannon recoil recognizes assault
PASS damaged hull identity suite (63 assertions)
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS damaged-id and ordinary healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
21   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor and layer suite (4 assertions)
PASS pm_assault overlapping core remains collision-free
PASS pm_assault overlapping remaining module remains collision-free
PASS pm_assault clear while still inside navigation field
PASS pm_assault collision restored immediately without timer or routing gate
PASS pm_assault separation-only speed modifier cleared
PASS pm_assault collision stays restored
PASS pm_port overlapping core remains collision-free
PASS pm_port overlapping remaining module remains collision-free
PASS pm_port clear while still inside navigation field
PASS pm_port collision restored immediately without timer or routing gate
PASS pm_port separation-only speed modifier cleared
PASS pm_port collision stays restored
PASS pm_starboard overlapping core remains collision-free
PASS pm_starboard overlapping remaining module remains collision-free
PASS pm_starboard clear while still inside navigation field
PASS pm_starboard collision restored immediately without timer or routing gate
PASS pm_starboard separation-only speed modifier cleared
PASS pm_starboard collision stays restored
PASS pm_transport overlapping core remains collision-free
PASS pm_transport overlapping remaining module remains collision-free
PASS pm_transport clear while still inside navigation field
PASS pm_transport collision restored immediately without timer or routing gate
PASS pm_transport separation-only speed modifier cleared
PASS pm_transport collision stays restored
PASS pm_transport_r overlapping core remains collision-free
PASS pm_transport_r overlapping remaining module remains collision-free
PASS pm_transport_r clear while still inside navigation field
PASS pm_transport_r collision restored immediately without timer or routing gate
PASS pm_transport_r separation-only speed modifier cleared
PASS pm_transport_r collision stays restored
PASS separation collision suite (30 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (55 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence
```

# V0.9.44 verification

Clean Java 8 source/target build using the user-supplied Starsector development JARs and Nexerelin 0.12.3c. The available JDK compiler lacks its Java 8 ct.sym release image, so the local launcher used -source 8 -target 8 instead of --release 8. No new Java platform APIs were introduced. JAR bytecode version and class inventory verified. Full retained headless suite plus 30 new separation tests passed. Live Starsector was not run; visual layering and native collision behavior still require in-game testing.

```text
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: /workspace/scratch/f54c82fdff08/pm44/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (31 source files)
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
4 warnings
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 30 bug regression assertions passed
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS two healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
2    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
24   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor and layer suite (4 assertions)
PASS pm_assault overlapping core remains collision-free
PASS pm_assault overlapping remaining module remains collision-free
PASS pm_assault clear while still inside navigation field
PASS pm_assault collision restored immediately without timer or routing gate
PASS pm_assault separation-only speed modifier cleared
PASS pm_assault collision stays restored
PASS pm_port overlapping core remains collision-free
PASS pm_port overlapping remaining module remains collision-free
PASS pm_port clear while still inside navigation field
PASS pm_port collision restored immediately without timer or routing gate
PASS pm_port separation-only speed modifier cleared
PASS pm_port collision stays restored
PASS pm_starboard overlapping core remains collision-free
PASS pm_starboard overlapping remaining module remains collision-free
PASS pm_starboard clear while still inside navigation field
PASS pm_starboard collision restored immediately without timer or routing gate
PASS pm_starboard separation-only speed modifier cleared
PASS pm_starboard collision stays restored
PASS pm_transport overlapping core remains collision-free
PASS pm_transport overlapping remaining module remains collision-free
PASS pm_transport clear while still inside navigation field
PASS pm_transport collision restored immediately without timer or routing gate
PASS pm_transport separation-only speed modifier cleared
PASS pm_transport collision stays restored
PASS pm_transport_r overlapping core remains collision-free
PASS pm_transport_r overlapping remaining module remains collision-free
PASS pm_transport_r clear while still inside navigation field
PASS pm_transport_r collision restored immediately without timer or routing gate
PASS pm_transport_r separation-only speed modifier cleared
PASS pm_transport_r collision stays restored
PASS separation collision suite (30 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (55 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence
```

# V0.9.43 verification

Actual clean compilation and retained regression suite plus four new sensor/layer assertions. Native gameplay not run. The previous cannon test package's additional targeting test sources were not present; the retained targeting suite was executed against the new source.

```text
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: /tmp/pmrelease/repo/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
3 warnings
PASS compilation (31 source files)
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
3 warnings
PASS below-threshold hit cancels without healing
PASS crossing threshold clamps at 30 percent
PASS pending lethal hit cancels
PASS pending nonlethal hit allowed
PASS Breath trigger pm_starboard
PASS Breath trigger pm_starboard_released
PASS Breath trigger pm_trial_starboard_released
PASS port excluded
PASS point-blank inside active shield registers immediately
PASS outside shield intersects entry boundary
PASS lowered shield not intercepted
PASS overload occurs when flux demand exceeds room
PASS post-breach shell collides with second ship
PASS post-breach hull receives only surplus HE
PASS overloaded shield allows same target hull impact
PASS holding shield receives flux and schedules EMP barrage only
PASS guardian fallback sets upkeep, efficiency, arc in proper order
PASS guardian radius configured separately
PASS Prayers lost target cancels animation without reload
PASS failed-release helper clears all protection and removes ship
PASS routing allows clear near-carrier approach
PASS routing still detours through obstructed carrier path
PASS Breath shield callback applies 150 percent native damage
PASS Breath armor callback suppresses original hit to prevent double damage
PASS native replay armor multiplier
PASS native replay hull multiplier
PASS original callback damage combined into one native energy hit
PASS no direct armor write
PASS native replay clears temporary multipliers
PASS native replay does not repeat damage
TOTAL 30 bug regression assertions passed
PASS Path colony rate
PASS Church colony rate
PASS Player faction rate
PASS Player-owned market rate
PASS Other populated market rate
PASS Reputation below threshold
PASS Reputation exactly at threshold
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 10 recruitment assertions passed
PASS distance
PASS zero distance
PASS north angle
PASS south angle
PASS angle wrap positive
PASS angle wrap negative
PASS multi-turn aim error
PASS offset x
PASS offset y
PASS clamp positive
PASS clamp negative
PASS clamp within
TOTAL 12 assertions passed
PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)
PASS Guardian registration (3 assertions)
PASS redistribution eases in
PASS redistribution is monotonic and reaches its slot
PASS redistribution caps relative correction speed
PASS settled slot stays fixed relative to orbit
PASS redistribution chooses shorter wrapped route
PASS paused redistribution does not advance
PASS core locked to Regroup even before replacement launches
PASS Engage override is reset
PASS idle exhaust retained
PASS exhaust ramps up rather than jumping
PASS sustained acceleration reaches full exhaust
PASS exhaust fades gradually
PASS idle exhaust restored
PASS player detached craft becomes allied
PASS enemy craft does not become player ally
PASS allied parent retains allied designation
PASS Rammer charge cancellation removes +400 bonus and stops Burn Drive
PASS polish suite (17 assertions)
PASS pre-release personality and Reversal registration (8 assertions)
0    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=2.0; speed=72.0; acceleration=36.5
PASS two healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded
PASS healthy cargo maneuverability
PASS unchanged contribution does not stack
1    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.5; speed=59.5; acceleration=29.625
PASS damaged engines reduce only their own module's contribution
PASS damaged cargo maneuverability scales
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.5; speed=34.5; acceleration=15.875
PASS flamed-out module contributes no thrust
3    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=1.0; speed=47.0; acceleration=22.75
PASS removed module stops contributing immediately
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=9.0
PASS both cargo modules detached restores original core stats
PASS cargo modifier is removed rather than left at zero
PASS detachment restores maneuverability
PASS emergency bonus is +98 speed and +61 acceleration, does not stack
PASS emergency braking and turn bonuses retained
60   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
PASS activation orders retreat and boosts without native graphics or reflection
PASS aligned core commands backwards and blocks forward
PASS activation suppresses native rear engines and emits six front trails
PASS exhaust originates on unchanged nose
PASS activation preserves actual hull heading
PASS misaligned core turns and brakes instead of thrusting away from exit
PASS enemy core reverses toward opposite edge
PASS repeated advance does not stack boost
PASS no exit before reaching boundary envelope
PASS player stern-first exit qualifies at boundary
PASS inward travel cannot trigger exit
PASS uncommitted core cannot trigger exit
PASS dead core cannot escape
PASS hulk cannot escape
PASS enemy exit uses positive edge
PASS opposite boundary cannot trigger exit
PASS escape goal uses positive Y regardless of side
PASS pursuer retreats toward negative Y
PASS handoff sets native retreat and crosses RC10 exit margin
PASS handoff does not move an already farther-out ship inward
PASS positive edge handoff crosses native margin
PASS propulsion suite (33 assertions)
PASS Rammer 2400 hull retained
PASS identical armor grid preserves every damaged cell
PASS armor and decals synchronized
PASS released engine repaired to full health
PASS attached hull armor and engine state not changed
PASS Hunter rotated 90.0 armor position and total loss
PASS Hunter rotated -90.0 armor position and total loss
PASS changed grid size conserves total armor deficit
PASS manual or later detachment preserves actual hull, not threshold reset
PASS healthy retreat detach remains healthy
PASS grid capacity limit strips entire destination without negative armor
PASS sub-one hull retained without minimum healing
PASS different max hull retains absolute hull loss
PASS ReleasedDamage (13 assertions)
PASS matched weapon fully repaired and reactivated
PASS remaining ammunition retained
PASS cooldown and aim retained
PASS unmatched replacement weapon fully repaired
PASS attached weapon damage not modified
PASS ammunition capped to replacement maximum
PASS ReleasedWeapon (6 assertions)
PASS sensor profile base and effective value 150
PASS sensor strength base and effective value 150
PASS external sensor bonus applied to new base without stacking
PASS station weapons layer is above frigates and below fighters
PASS sensor and layer suite (4 assertions)
PASS Breath rejects fighter
PASS Breath retains hostile station module
PASS Answer selects intersected module instead of fighter or off-axis center
PASS Answer holds fire with friendly obstruction
PASS Answer holds fire when no in-range warship intersects
PASS targeting suite (5 assertions)
PASS clean package (55 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence

```

---

## V0.9.42 public alpha
PASS: 31 sources compiled, 147 headless assertions (141 existing plus six sensor and cannon angle checks), 55 production classes, clean JAR bytecode equivalence. Scoped configuration checks confirm hull changes are limited to engine slots and five module HUD tags. User reports lasers fixed and build mostly functioning in campaign testing. User reports remaining exhaust misalignment and sensor +60 display. Other native checks remain incomplete. Prior headless results retained; this release packaging does not rebuild the tested JAR. The six additional test assertions were reported in the local test results, but their source is not present in the supplied test ZIP; the repository retains the V0.9.41 test suite.

## V0.9.41 — Guardian defense and loadout
PASS: clean Java 8 compilation and all 141 existing headless regression assertions; Guardian native dissipation test updated to 65. Configuration diff confirms only approved Guardian stats, standard rear weapon and engine origin coordinates changed in game data. Nozzle origins checked against sprite pixels. Native exhaust appearance, AI facing and existing save loading remain unverified.

## V0.9.40 — refinement and polish
PASS: 31 production Java sources compiled to Java 8 against local Starsector and Nexerelin libraries; all 141 headless regression assertions pass (124 existing, 17 new). New tests cover smooth slot redistribution, Regroup command override, exhaust throttle interpolation, ally designation and Rammer charge cancellation. Production JAR contains 55 classes and matches the clean compile. CSV comparison against v0.9.39 confirms only approved weapon, released Rammer, hullmod and system description fields changed. No development missions or external libraries packaged.
Native verification: user confirmed Regroup in the isolated v0.9.39 experiment. Full v0.9.40 gameplay has not been run here. Verify Guardian replacement and repositioning, blue allied icons/non-commandability and original combat allegiance, native exhaust rendering, tooltip visibility, missile knockback/DPS, Rammer separation/charge and recovery, and normal campaign battle completion. Burn Drive and temporary separation can modify the nominal 200/600 Rammer speed. No claim of native speed cap. Campaign exhaust remains deferred.

## V0.9.39 — targeting patch
- PASS 31 Java sources compiled, 124 headless assertions (119 previous plus 5 targeting checks), clean JAR and bytecode equivalence.
- Targeting doubles verify fighter exclusion, station-module intersection, friendly obstruction and out-of-range/no-intersection rejection. Native autofire timing, moving targets and station combat still require gameplay verification.

## V0.9.38 — forward Breath coverage trial
- Both attached Breath arcs 200°, centers +75° port and -75° starboard; detached/trial centers -15° port and +15° starboard. No AI or weapon-stat changes.
- Static clearance FAIL: 61/801 port samples (-25° to -10°) and 58/801 starboard samples (+10.75° to +25°) intersect the core outline. No adjacent module intersections other than core. Retained requested geometry as a gameplay trial, not a clearance-certified release. Native combat verification required.
- PASS 47 Java sources, 121 headless assertions, clean JAR and bytecode equivalence.

## V0.9.37
- Updated Breath mount center angles: attached port/starboard to ±90°, detached/trial variants to 0°.
- Updated engagement personality override: timid->cautious, cautious->steady, default captain->aggressive while Hunters are attached.

## V0.9.36 — mirrored Hunter mounts
- Both Breath arcs 188 degrees, port -9 to 179, starboard -179 to 9; same released/trial transformations. The 20-degree damaging fan clears adjacent hull polygons at all 1,506 sampled aim angles (0.25-degree increments). Decorative smoke excluded. Recessed muzzle can cross its own Hunter outline locally, up to 35.6 units from the muzzle; complete self-clearance is not claimed. No nozzle relocation or weapon-stat changes.
- Both missile hardpoints on each Hunter point along its own nose: attached port +90, starboard -90, detached and trial 0 degrees. Mount locations and arcs unchanged.
- Static assembled sprite overlay visually inspected; native refit and combat not available here. Campaign exhaust deferred at user request.
- PASS clean compilation of 47 sources, 121 headless regression assertions, bytecode equivalence, static visual alignment and mirrored mount/damage fan checks. No gameplay changes outside the six Hunter hull definitions.

## V0.9.35 — Breath clearance
- Replace 260-degree arcs with port 137 degrees (26 to 163) and starboard 100 degrees (-125 to -25); matching released/trial rotations.
- Model 20-degree packet fan plus conservative smoke size, growth, jitter and drift against adjacent collision outlines. 6,650 sampled plume sectors passed. Existing recessed muzzle overlaps own hull at emission; rays must exit without re-entry. Static model cannot certify native visual clipping during motion.
- No Java, damage, muzzle, or unrelated gameplay changes. Campaign exhaust remains unresolved.

## V0.9.34
- PASS 47 Java sources compiled; 121 headless assertions (113 previous plus 8 Reversal/personality checks). Clean JAR contains 58 production classes and matches bytecode.
- PASS static configuration: core logistics/system reference, both 260-degree arcs and released/trial transforms; unchanged weapon damage values, Guardian configuration and original combat engine slots.
- Geometry diagnostic: port 2,372/10,941 and starboard 2,345/10,941 sampled rays intersect adjacent assembled outlines. This is not a clearance pass; wider arc is intentionally a gameplay test. Native effect, collision and targeting remain unverified.
- Native system loader, actual system state display, AI engagement, save compatibility, Guardian orbit and retreat require local gameplay. Campaign cargo exhaust remains unresolved; combat engine count preserved.

## V0.9.33 — description-only update
- PASS clean compilation, 113 headless assertions, existing production JAR bytecode equivalence. Initial dependency classpath lacked Nexerelin; rerun with supplied ExerelinCore.jar passed.
- PASS static description coverage: four weapon IDs and all 18 hull IDs; weapon fields unchanged except customPrimary; Faithful Flock mechanical text preserved. Other gameplay files byte-identical to V0.9.32.
- Native codex/refit text display and Guardian formation still require game verification. Ludd’s Reversal and other approved gameplay changes remain pending.

## V0.9.32
- Clean compilation and all existing headless tests passed; three new Guardian controller registration assertions passed (113 total).
- Built-in wing data and combat balance unchanged. Native campaign formation and replacement behavior await in-game verification.

## V0.9.31
- PASS compilation of 44 sources, 110 headless assertions and JAR bytecode equivalence. Native RC10 loader and variant bytecode confirm builtInWings support and variant wing indexing after built-ins. Static scoped diff verified. Refit lock and eight-fighter deployment require native testing.

## V0.9.30
- Static check: both core hulls changed only WS 110 arc, to 260°. Native firing coverage requires in-game verification. No Java changes.

## V0.9.29
- Updated WS 100 and WS 101 firing arcs on pm_pathmaker.ship and pm_trial_pathmaker.ship from 120° to 180°.
- No Java or weapon-stat changes required.

# V0.9.15 — test report (2026-12-14)

PASS: 36 Java production/mission source files compiled against the five supplied dependency JARs with Java 8 target. Only obsolete-target compiler warnings.
PASS: 33 bug regression assertions plus 12 geometry assertions (45 total). See TEST_OUTPUT.txt for exact assertions.
PASS: clean production JAR, 48 class files; exact bytecode equivalence to clean compilation; CRC verified. No game libraries or test classes distributed.

Coverage: guardian shield fallback arguments and radius, threshold clamp, Breath starboard IDs, direct armor spending and protection, shield callback multiplier, armor callback suppression and flush, idempotent initialization, Answer shield entry and point-blank contact, same-target breach and second-target collision, surplus HE, EMP scheduling, missing-target Prayer abort, failed-release cleanup helper, routing clearance and obstruction. Duplicate missile scan and unused custom-data report removed by source review.

Limitations: API doubles do not run native combat, collision resolution, shield flux/armor writes, actual EMP arcs, visual effects or audio. Release cleanup test is a helper-level test rather than complete fleet-manager failure injection. Carrier routing tests cover clear/blocked static paths, not dynamic pursuit. Breath shield callback, actual native hit registration, ray fade, armor grid lookup and direct writes still require native verification; direct cell erosion intentionally bypasses native armor rating/neighbor-cell damage resolution while respecting target armor damage taken multiplier. The 600/600/100 DPS figures are nominal budget maxima, not measured engine DPS. Earlier 0.9.12–0.9.14 art/mount changes were not ported without their source; no retreat/rammer changes in this pass. No full game installation used.

Native checks: run Shield/Armor Range, then Breath Range; log lines `[Pathmaker Answer]` report shield demand, room, BREACH/EMP, remaining HE and observed armor/hull loss. `[Pathmaker Breath]` lines report emitted packets, native on-hit callbacks, damage callbacks, shield/hull-side hits, invalid cells, actual armor removed, flux and hull. These are measurements, not automatic certification. Run detachment, guardian and Prayers ranges when validating the other fixes. Return relevant starsector.log lines, especially any exceptions.

## 0.9.16-test-c (current)
49/49 headless assertions passed; 36 Java sources compiled; 48 production classes packaged and verified. Callback damage positive with projectile damage zero removes armor; four high armor tests use callback 0.01 and projectile 100. Native Onslaught test remains pending. Mount and seam issues intentionally deferred. See TEST_OUTPUT.txt.

## 0.9.16-native-flame (current)
PASS: 32 bug regression assertions and 12 geometry assertions; all 36 sources compiled; 46 production classes packaged and bytecode verified. Restored V0.9.11 native damage replay, original projectile and listener installation; direct erosion tests are retired because that code was removed. Verified assembly-trial target setup does not reduce armor or hull damage taken. Native replay tests verify batching and multiplier cleanup, not actual armor loss. Assembly trial still holds shields off; use a separate shield test for flux. Original per-frame listener installation restored intentionally. Previous Breath diagnostic hooks removed with rollback; Answer diagnostics retained. Native combat and art/mount/seam work remain outstanding.

## V0.9.17 (current)
User reported V0.9.16 native flame works against Onslaught. Native shield and Answer tests remain open.
PASS: all 36 Java sources compile; 44/44 existing assertions pass; production JAR is byte-for-byte equivalent to clean compiled classes. No gameplay Java changes.
PASS: static asset validation on all 18 hull definitions, including 146 non-module weapon anchors and 41 exhaust positions. 20 Hunter released/trial slot transformations, five released/trial geometry pairs, both core retreat variants and six cannon recoil canvas sizes verified. Simple valid collision polygons and original collision-radius enclosure checked.
PASS: assembled six-part art has zero duplicate alpha ownership; visible RGBA pixels match V0.9.16 at rounded attachment positions. Ship stats, Java, mission code/config, weapon damage and variant files unchanged. Breath art and muzzle offset adjusted together (38 to 30); arcs unchanged.
Seam reconstruction uses pre-cut sprites, not original uncut master: returned carrier-side Hunter fragments and cargo shoulder strips to core; removed duplicate assault/core overlap. Padded core width by 32 with pivot shifted 16, preserving world coordinates. Rebuilt core/affected-module collision outlines from corrected alpha silhouettes, simplified and repaired self-intersections. Conventional slots retained at their established artwork positions; Prayers mirrored; Hunter exhaust moved to rear edge. Guardian artwork unmodified.
Limitations: no engine rendering, dynamic aim, shader/layer order, native module transform, native collision or retreat visual verification. Static checks do not establish correct in-game damage or appearance. Muzzle origin changes can affect the point of emission; verify in native assembly trial. Existing conventional housing anchor on the Hunter cap is retained and overlaps the hidden Breath pivot intentionally; the visible nozzle tip lies at the rim.

## V0.9.18 — annotated seam correction
All 44 Java regression assertions passed; 36 sources compiled, clean JAR verified. Static geometry tests passed for 18 hull definitions, 146 weapon anchors, 41 exhaust positions, all released/trial pairs, retreat textures and six recoil frames. Actual pixel ownership matches the traced annotated seam reference, all 180261 nontransparent pixels are assigned once, visible resting and recoil assemblies match V0.9.17, all weapon configuration files and Java sources are unchanged. User's V0.9.16 flame armor test remains the latest native verification; revised seam rendering and dynamic detachment require native testing.

## V0.9.19 — emergency propulsion (current)
PASS: 39 Java production/mission files compile; 74/74 regression assertions (32 previous bug, 12 geometry, 30 new retreat). Real RC10 slot cloning/computePosition/computeMidArcAngle, native aim tracker midpoint data, independent slot copies, full reversal and rollback transactions with headless weapon adapters, beam-refresh call, empty cover alignment, and bounds replacement checked. Clean JAR has 52 production class files and is byte-for-byte equivalent to clean compilation.
PASS: all 18 hull configs, 146 mount anchors, 41 configured exhaust anchors, all five release/trial pairs; annotated ownership and six recoil assemblies identical to 0.9.18; every weapon configuration byte-identical. Six scripted emergency exhaust origins checked against actual physical artwork and rotated texture. All 16 surviving core weapon anchors remain on exposed and reversed artwork (disabled Answer excluded). Exposed-core outlines contain the hardware and stay within existing collision radius. 1735 protruding shoulder pixels removed only in fully exposed art; assembled core art is unchanged. All other gameplay Java/config, missions, sprites and audio files are unchanged.
LIMITATION: the supplied obfuscated engine JAR cannot instantiate a complete Ship class in the available OpenJDK 21 headless environment (illegal obfuscated method name; retry with `-noverify` reaches missing `com.fs.graphics.LayeredRenderable`). Native slot and aim-tracker data classes can be tested, but native weapon field access/aim updates, actual texture rendering, combat collision, retreat AI and audio require the real engine. Do not claim in-game pass. The version-specific mount preflight/rollback safely preserves normal retreat if binding fails.


## V0.9.20 — cargo/retreat propulsion (current)
PASS: 39 sources compiled, 89 assertions (74 previous + 15 propulsion). Production controller tests use real MutableStat and simulated cargo entities: two banks, damaged nozzles, flameout, detachment, no stacking, modifier removal. Actual emergency activation fallback tested with unavailable settings; still orders retreat and applies +98 speed/+61 acceleration and existing other modifiers. Reversed engine-effect method tested after simulated success: native engines suppressed and six scripted exhaust origins emitted. Disabled Answer excluded from preflight. Clean package: 52 production classes.
PASS: static sprite/anchor/bounds, annotated seam ownership, recoil and retreat artwork tests. Compared exact V0.9.19 archive: only EmergencyRetreat.java, RetreatMounts.java and Martyrdom.java changed under src/data/graphics/sounds; all approved art and native Breath retained. One initial legacy visual test used V0.9.18 as a baseline for a check that requires byte-identical Java, so it correctly rejected the already-approved V0.9.19 WeaponHousings change. Reran the static geometry check without that incompatible legacy baseline, and exact source/asset comparison against V0.9.19; all intended checks pass.
LIMITATION: Native mount binding failure in V0.9.19 is not diagnosed without a game log. New fallback guarantees boosted ordinary retreat, not reverse exhaust; successful reversal path must be verified in game. Headless tests do not instantiate native combat ship or render textures. See TEST_OUTPUT.txt.


## V0.9.21 — Reflection-free emergency retreat
- V0.9.20 native log confirmed the script security manager rejects java.lang.reflect.Field during live mount rebinding. Removed RetreatMounts and its obsolete reflection tests. Hull, native weapon slots, fitted housings and collision geometry remain in the original coordinate system.
- Bare core retains native retreat flag and uses public ship movement commands: turn nose away from own exit (player negative Y, enemy positive Y), brake while misaligned, then accelerate backwards. Suppress original engines and emit six front-bank particle trails only while reverse thrust is commanded. The original retreat music lifecycle is unchanged.
- Existing emergency bonuses retained (+98 speed, +61 acceleration, +41 deceleration, +11 turn rate, +16 turn acceleration). Actual backward speed, steering authority over native retreat AI, exit completion and audio/rendering require native testing.
- Each healthy attached cargo bank adds +25 speed, +13.75 acceleration, +3 deceleration, +1 turn rate, +2 turn acceleration, scaled by operational engine fraction. Remove all contributions on detachment.
- No weapon damage, ship data, approved sprites, sound assets or unrelated gameplay changes. Updated retreat mission instructions only.
- Headless: 64 assertions (32 bug, 12 geometry, 20 propulsion); 38 source files compiled; 47 production classes; clean JAR. Removed obsolete reflection transaction tests rather than counting them as passes. All static visual, seam and nozzle checks passed. Native game execution not available here.

## V0.9.22 — Boundary handoff
- 77 headless assertions (32 bug, 12 geometry, 33 propulsion); 38 sources compiled, 47 production classes packaged. Static visual, annotated seam and retreat checks passed.
- Latest V0.9.21 user report: reverse movement and visuals work, but core oscillates at boundary. Log confirms velocity approximately -170 Y. RC10 manager checks a 500-unit outside-map margin. The first direct native-method approach was abandoned because the supplied development JARs lack com.fs.graphics.LayeredRenderable, a native Ship dependency. Final approach uses public ShipAPI location and retreat state, and leaves native accounting intact.
- New headless assertions cover edge envelope, direction, outward motion, dead/hulk/retreat state, pursuit goals and handoff coordinates; they do not execute the actual native boundary manager. Native completion and Guardian formation in Retreat Trial remain unverified.

## V0.9.23 — Initial ship balance
V0.9.22 successful retreat and existing weapons, mounts, Guardian formation/replacement confirmed by user. New build: 39 Java source files compiled; 81/81 headless assertions (32 bugs, 12 geometry, 4 Guardian flux, 33 propulsion); 48 production classes, clean JAR equivalence. All 18 hull size/stat rows and shield types verified. All other CSV fields, hull geometry, variants, missions, weapons, art, sounds and unrelated production source files unchanged. Static sprite, mount/exhaust anchor, annotated seam, recoil checks pass. Native hard flux dissipation uses a built-in fighter hullmod and standard hard flux fraction; headless tests prove modifier configuration/idempotence, not engine flux behavior or actual refit UI. Existing shield upkeep remains. Core is the actual parent ship, so cruiser class applies even when assembled. Existing released ship creation does not transfer hull/armor damage; no change in this build. Shield prohibition via hullmods deferred. See TEST_OUTPUT.txt.

## V0.9.24
40 sources compiled, 94 headless assertions passed (32 bug, 12 geometry, 4 Guardian, 33 propulsion, 13 ReleasedDamage). Clean JAR: 50 production classes. Damage-transfer tests cover absolute hull loss, armor deficits, rotated and resized grids, engine restoration and source preservation. Timed trial compiled but native mission timing and combat behavior are not exercised by the headless tests. See TEST_OUTPUT.txt.

## V0.9.25
User confirmed prior hull/armor transfer in-game. New weapon repair and manual retreat damage setup require native verification. Headless results: see TEST_OUTPUT.txt.

## V0.9.26
44 production/mission sources compile against supplied game libraries and Nexerelin 0.12.3c. All 100 existing combat assertions and 10 recruitment arithmetic assertions pass. Static campaign check verifies all 18 hull definitions, assigned hullmods, core base logistics, start metadata, standard weapon-slot references and Guardian wings. Visual, annotated seam and byte-for-byte preservation checks pass. Clean JAR contains 55 production classes. Actual OP computation, native hullmod effects/incompatibility, commission and start flow, logistics aggregation and time-based campaign recruitment require in-game testing. Historical version-specific comparison scripts are superseded for this update by check_campaign.py.

## V0.9.27
PASS: 44 production/mission sources compiled against supplied game and Nexerelin libraries; full existing Java regression suite rerun; 55 production classes packaged with exact bytecode equivalence. PASS scoped hotfix data checks (all 18 ship rows, Breath text only, standard groups and missile slot assignments, unchanged other source/assets), static visual alignment. See TEST_OUTPUT.txt. Initial strict text comparison caught newline normalization; restored baseline line endings and reran successfully. No Java gameplay changes. Native V0.9.26 crash stack shows String.format in CargoTooltipFactory; raw percent removal is a targeted candidate fix. Native HUD highlight, actual OP costs and fresh-start UI must be verified in Starsector. No vanilla weapon cost CSV supplied. No changes to prior saves are guaranteed.
