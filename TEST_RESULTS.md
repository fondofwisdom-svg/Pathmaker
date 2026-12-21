# V1.0.0 release verification

The complete headless regression suite passed. The rebuilt JAR contains 63 production classes with identical class bytes to v0.9.54. All source, data, graphics and sounds match that build exactly. Player confirmed refit-panel slot indicators and discovery during the test cycle; no full-game test was run for this metadata-only release. Live TriOS downloads depend on publishing the correct release asset.

```
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: Pathmaker/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (35 source files)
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
PASS pending nonlethal hit cancels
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
4    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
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
5    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 3 D-mods: Guardians locked in formation mode
PASS 3 D-mods: sacrificial architecture attaches module listener
PASS 3 D-mods: damage list untouched
PASS 3 D-mods: cannon recoil recognizes assault
PASS 4 D-mods: exactly one controller of each kind registered
5    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
PASS 4 D-mods: Guardians locked in formation mode
PASS 4 D-mods: sacrificial architecture attaches module listener
PASS 4 D-mods: damage list untouched
PASS 4 D-mods: cannon recoil recognizes assault
PASS 5 D-mods: exactly one controller of each kind registered
6    [main] INFO  pathmaker.martyrdom.Martyrdom  - [Pathmaker Propulsion] cargo contribution=0.0; speed=22.0; acceleration=22.0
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
PASS Hostile reputation
PASS Exactly hostile threshold
PASS Just above hostile threshold
PASS Neutral reputation
PASS Positive reputation
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 13 recruitment assertions passed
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
PASS uninhabited planet eligible
PASS condition-only planet eligible
PASS colonized planet rejected
PASS unsuitable planet rejected 3
PASS unsuitable planet rejected 4
PASS unsuitable planet rejected 5
PASS unsuitable planet rejected 6
PASS remote reachable system eligible
PASS system exclusion: theme_core
PASS system exclusion: theme_core_populated
PASS system exclusion: theme_core_unpopulated
PASS system exclusion: theme_hidden
PASS system exclusion: system_cut_off_from_hyper
PASS system exclusion: star_hidden_on_map
PASS unreachable system rejected
PASS pulsar system rejected
PASS black hole system rejected
PASS populated system rejected entirely
PASS selection contains only eligible planets
PASS seed is deterministic
PASS different seeds can select either planet
PASS new sector eligible
PASS persistent state blocks repeat: placed
PASS persistent state blocks repeat: custom_start
PASS persistent state blocks repeat: already_present
PASS custom start writes persistent exclusion
PASS no story point required
PASS leave without consuming wreck
PASS old wreck gets guaranteed standard recovery
PASS old wreck can be left intact
PASS explicit recoverable tags
PASS wreck does not expire
PASS exclude random mission reuse
PASS unique wreck identity preserved
PASS migration preserves exactly one existing recovery entry
PASS native recovery implementation retained
PASS approved discovery motto
TOTAL 37 discovery assertions passed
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
29   [main] INFO  pathmaker.martyrdom.EmergencyRetreat  - [Pathmaker Retreat] propulsion active; native reverse thrust; max speed=120.0; acceleration=70.0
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
PASS pm_assault selected module gets overlay
PASS pm_assault damaged module gets overlay
PASS pm_assault unselected module unaffected
PASS pm_assault released module unaffected
PASS pm_port selected module gets overlay
PASS pm_port damaged module gets overlay
PASS pm_port unselected module unaffected
PASS pm_port released module unaffected
PASS pm_starboard selected module gets overlay
PASS pm_starboard damaged module gets overlay
PASS pm_starboard unselected module unaffected
PASS pm_starboard released module unaffected
PASS pm_transport selected module gets overlay
PASS pm_transport damaged module gets overlay
PASS pm_transport unselected module unaffected
PASS pm_transport released module unaffected
PASS pm_transport_r selected module gets overlay
PASS pm_transport_r damaged module gets overlay
PASS pm_transport_r unselected module unaffected
PASS pm_transport_r released module unaffected
PASS core unaffected
PASS other mods unaffected
PASS null hull safe
PASS RC10 enabled
PASS other release disabled
PASS unknown release disabled
PASS refit overlay policy (26 assertions)
PASS rammer normal damage before trigger
PASS rammer lethal crossing clamps to 30%
PASS rammer repeated nearly lethal and lethal hits cannot erode locked hull
PASS rammer spent listener no longer blocks damage
PASS port hunter normal damage before trigger
PASS port hunter lethal crossing clamps to 30%
PASS port hunter repeated nearly lethal and lethal hits cannot erode locked hull
PASS port hunter spent listener no longer blocks damage
PASS starboard hunter normal damage before trigger
PASS starboard hunter lethal crossing clamps to 30%
PASS starboard hunter repeated nearly lethal and lethal hits cannot erode locked hull
PASS starboard hunter spent listener no longer blocks damage
PASS port cargo normal damage before trigger
PASS port cargo lethal crossing clamps to 30%
PASS port cargo repeated nearly lethal and lethal hits cannot erode locked hull
PASS port cargo spent listener no longer blocks damage
PASS starboard cargo normal damage before trigger
PASS starboard cargo lethal crossing clamps to 30%
PASS starboard cargo repeated nearly lethal and lethal hits cannot erode locked hull
PASS starboard cargo spent listener no longer blocks damage
PASS retreat locks actual hull without clamping to 30%
PASS retreat listener unlocks after completion
PASS already low hull is never healed
PASS normal warning duration stays 0.8 seconds
PASS retreat warning duration stays 0.12 seconds
PASS controller records damage release cause
PASS pending release cause remains latched when retreat is active
PASS controller records retreat release cause
PASS pending release cause remains latched when retreat is active
PASS released damage reduction duration stays 3 seconds
PASS ReleaseLock (30 assertions)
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
PASS different max hull retains absolute current HP on retreat
PASS rammer boosted attached maximum cannot kill replacement
PASS rammer damage release preserves stripped and damaged armor cells
PASS rammer damage release uses replacement maximum, even when boosted
PASS rammer retreat current HP capped at replacement maximum
PASS port hunter boosted attached maximum cannot kill replacement
PASS port hunter damage release preserves stripped and damaged armor cells
PASS port hunter damage release uses replacement maximum, even when boosted
PASS port hunter retreat current HP capped at replacement maximum
PASS starboard hunter boosted attached maximum cannot kill replacement
PASS starboard hunter damage release preserves stripped and damaged armor cells
PASS starboard hunter damage release uses replacement maximum, even when boosted
PASS starboard hunter retreat current HP capped at replacement maximum
PASS port cargo boosted attached maximum cannot kill replacement
PASS port cargo damage release preserves stripped and damaged armor cells
PASS port cargo damage release uses replacement maximum, even when boosted
PASS port cargo retreat current HP capped at replacement maximum
PASS starboard cargo boosted attached maximum cannot kill replacement
PASS starboard cargo damage release preserves stripped and damaged armor cells
PASS starboard cargo damage release uses replacement maximum, even when boosted
PASS starboard cargo retreat current HP capped at replacement maximum
PASS damage release always starts at 30% even when attached HP was below threshold
PASS ReleasedDamage (34 assertions)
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
PASS Pathmaker native deployment cost is 80 DP after repeated stat application
PASS recovery supply cost remains 65
PASS non-core hull size does not receive deployment surcharge
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor, deployment cost and layer suite (7 assertions)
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
PASS clean package (63 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence
```

# V0.9.54 verification

Full headless suite and clean compilation passed, including 26 refit scope/version checks. All data, graphics and sound assets are byte-identical to v0.9.53. Native refit-pane rendering is not available in this environment.

```
warning: [options] bootstrap class path not set in conjunction with -source 8
warning: [options] source value 8 is obsolete and will be removed in a future release
warning: [options] target value 8 is obsolete and will be removed in a future release
warning: [options] To suppress warnings about obsolete options, use -Xlint:-options.
Note: /workspace/scratch/f54c82fdff08/pm54/src/pathmaker/nex/PathmakerStart.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
4 warnings
PASS compilation (35 source files)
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
PASS pending nonlethal hit cancels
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
PASS Hostile reputation
PASS Exactly hostile threshold
PASS Just above hostile threshold
PASS Neutral reputation
PASS Positive reputation
PASS Empty system rate
PASS Crew capacity clamp
PASS Full fleet capacity
TOTAL 13 recruitment assertions passed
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
PASS uninhabited planet eligible
PASS condition-only planet eligible
PASS colonized planet rejected
PASS unsuitable planet rejected 3
PASS unsuitable planet rejected 4
PASS unsuitable planet rejected 5
PASS unsuitable planet rejected 6
PASS remote reachable system eligible
PASS system exclusion: theme_core
PASS system exclusion: theme_core_populated
PASS system exclusion: theme_core_unpopulated
PASS system exclusion: theme_hidden
PASS system exclusion: system_cut_off_from_hyper
PASS system exclusion: star_hidden_on_map
PASS unreachable system rejected
PASS pulsar system rejected
PASS black hole system rejected
PASS populated system rejected entirely
PASS selection contains only eligible planets
PASS seed is deterministic
PASS different seeds can select either planet
PASS new sector eligible
PASS persistent state blocks repeat: placed
PASS persistent state blocks repeat: custom_start
PASS persistent state blocks repeat: already_present
PASS custom start writes persistent exclusion
PASS no story point required
PASS leave without consuming wreck
PASS old wreck gets guaranteed standard recovery
PASS old wreck can be left intact
PASS explicit recoverable tags
PASS wreck does not expire
PASS exclude random mission reuse
PASS unique wreck identity preserved
PASS migration preserves exactly one existing recovery entry
PASS native recovery implementation retained
PASS approved discovery motto
TOTAL 37 discovery assertions passed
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
PASS pm_assault selected module gets overlay
PASS pm_assault damaged module gets overlay
PASS pm_assault unselected module unaffected
PASS pm_assault released module unaffected
PASS pm_port selected module gets overlay
PASS pm_port damaged module gets overlay
PASS pm_port unselected module unaffected
PASS pm_port released module unaffected
PASS pm_starboard selected module gets overlay
PASS pm_starboard damaged module gets overlay
PASS pm_starboard unselected module unaffected
PASS pm_starboard released module unaffected
PASS pm_transport selected module gets overlay
PASS pm_transport damaged module gets overlay
PASS pm_transport unselected module unaffected
PASS pm_transport released module unaffected
PASS pm_transport_r selected module gets overlay
PASS pm_transport_r damaged module gets overlay
PASS pm_transport_r unselected module unaffected
PASS pm_transport_r released module unaffected
PASS core unaffected
PASS other mods unaffected
PASS null hull safe
PASS RC10 enabled
PASS other release disabled
PASS unknown release disabled
PASS refit overlay policy (26 assertions)
PASS rammer normal damage before trigger
PASS rammer lethal crossing clamps to 30%
PASS rammer repeated nearly lethal and lethal hits cannot erode locked hull
PASS rammer spent listener no longer blocks damage
PASS port hunter normal damage before trigger
PASS port hunter lethal crossing clamps to 30%
PASS port hunter repeated nearly lethal and lethal hits cannot erode locked hull
PASS port hunter spent listener no longer blocks damage
PASS starboard hunter normal damage before trigger
PASS starboard hunter lethal crossing clamps to 30%
PASS starboard hunter repeated nearly lethal and lethal hits cannot erode locked hull
PASS starboard hunter spent listener no longer blocks damage
PASS port cargo normal damage before trigger
PASS port cargo lethal crossing clamps to 30%
PASS port cargo repeated nearly lethal and lethal hits cannot erode locked hull
PASS port cargo spent listener no longer blocks damage
PASS starboard cargo normal damage before trigger
PASS starboard cargo lethal crossing clamps to 30%
PASS starboard cargo repeated nearly lethal and lethal hits cannot erode locked hull
PASS starboard cargo spent listener no longer blocks damage
PASS retreat locks actual hull without clamping to 30%
PASS retreat listener unlocks after completion
PASS already low hull is never healed
PASS normal warning duration stays 0.8 seconds
PASS retreat warning duration stays 0.12 seconds
PASS controller records damage release cause
PASS pending release cause remains latched when retreat is active
PASS controller records retreat release cause
PASS pending release cause remains latched when retreat is active
PASS released damage reduction duration stays 3 seconds
PASS ReleaseLock (30 assertions)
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
PASS different max hull retains absolute current HP on retreat
PASS rammer boosted attached maximum cannot kill replacement
PASS rammer damage release preserves stripped and damaged armor cells
PASS rammer damage release uses replacement maximum, even when boosted
PASS rammer retreat current HP capped at replacement maximum
PASS port hunter boosted attached maximum cannot kill replacement
PASS port hunter damage release preserves stripped and damaged armor cells
PASS port hunter damage release uses replacement maximum, even when boosted
PASS port hunter retreat current HP capped at replacement maximum
PASS starboard hunter boosted attached maximum cannot kill replacement
PASS starboard hunter damage release preserves stripped and damaged armor cells
PASS starboard hunter damage release uses replacement maximum, even when boosted
PASS starboard hunter retreat current HP capped at replacement maximum
PASS port cargo boosted attached maximum cannot kill replacement
PASS port cargo damage release preserves stripped and damaged armor cells
PASS port cargo damage release uses replacement maximum, even when boosted
PASS port cargo retreat current HP capped at replacement maximum
PASS starboard cargo boosted attached maximum cannot kill replacement
PASS starboard cargo damage release preserves stripped and damaged armor cells
PASS starboard cargo damage release uses replacement maximum, even when boosted
PASS starboard cargo retreat current HP capped at replacement maximum
PASS damage release always starts at 30% even when attached HP was below threshold
PASS ReleasedDamage (34 assertions)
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
PASS Pathmaker native deployment cost is 80 DP after repeated stat application
PASS recovery supply cost remains 65
PASS non-core hull size does not receive deployment surcharge
PASS housing layer is before station weapons and fighters, after normal hulls
PASS sensor, deployment cost and layer suite (7 assertions)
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
PASS clean package (63 production classes, no tests or game libraries)
PASS JAR integrity, class inventory and bytecode equivalence

```
