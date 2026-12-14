package pathmaker.weapons.stare;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;

// Autofire AI (AutofireAIPlugin) for one Stare, from StareModPlugin; Stares on a ship and its modules share locks.
public class StareAI implements AutofireAIPlugin {
    private static final String NETWORK_KEY = "pathmaker.stare.allocations";
    private static final float REALLOCATION_INTERVAL = 0.25f;
    private static final float MIN_LOCK_AGE_FOR_REBALANCE = 0.5f;
    private static final float AIM_TOLERANCE = 5f;
    private static final int MISSILE_PRIORITY = 0;
    private static final int FIGHTER_PRIORITY = 1;
    private static final int SHIP_PRIORITY = 2;

    private final WeaponAPI weapon;
    private CombatEntityAPI target;
    private boolean shouldFire;

    public StareAI(WeaponAPI weapon) {
        this.weapon = weapon;
    }

    // One weapon's claim on a target and when it was made.
    private static class Lock {
        final CombatEntityAPI lockedTarget;
        final float lockedSince;

        Lock(CombatEntityAPI lockedTarget, float lockedSince) {
            this.lockedTarget = lockedTarget;
            this.lockedSince = lockedSince;
        }
    }

    // Shared locks of all Stares on one ship and its modules.
    private static class WeaponGroup {
        float nextAllocationTime = -1;
        final Map<WeaponAPI, Lock> locks = new IdentityHashMap<>();
    }

    // All groups in the battle, kept in engine custom data.
    private static class Network {
        final Map<ShipAPI, WeaponGroup> groupsByRootShip = new IdentityHashMap<>();
    }

    private static class Option {
        final WeaponAPI optionWeapon;
        final CombatEntityAPI optionTarget;
        final float distanceSquared;

        Option(WeaponAPI optionWeapon, CombatEntityAPI optionTarget, float distanceSquared) {
            this.optionWeapon = optionWeapon;
            this.optionTarget = optionTarget;
            this.distanceSquared = distanceSquared;
        }
    }

    // Every frame while autofiring (amount = seconds): refreshes group locks when due and fires once aimed.
    @Override
    public void advance(float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isCombatOver() || !isActive(engine, weapon)) {
            target = null;
            shouldFire = false;
            return;
        }
        if (engine.isPaused()) return;

        float time = engine.getTotalElapsedTime(false);
        ShipAPI rootShip = rootShipOf(weapon.getShip());
        WeaponGroup group = groupFor(engine, rootShip);

        Lock lock = group.locks.get(weapon);
        if (time >= group.nextAllocationTime || (lock != null && !isEligible(engine, weapon, lock.lockedTarget))) {
            allocate(engine, rootShip, weapon, group, time);
        }
        lock = group.locks.get(weapon);
        if (lock != null && priorityOf(lock.lockedTarget) > MISSILE_PRIORITY && higherPriorityThreatInRange(engine, weapon, lock.lockedTarget)) {
            allocate(engine, rootShip, weapon, group, time);
            lock = group.locks.get(weapon);
        }

        target = lock == null ? null : lock.lockedTarget;
        shouldFire = false;
        if (isEligible(engine, weapon, target)) {
            float bearing = Geometry.angleTo(weapon.getLocation(), target.getLocation());
            shouldFire = Math.abs(Geometry.aimError(weapon.getCurrAngle(), bearing)) <= AIM_TOLERANCE;
        } else {
            target = null;
        }
    }

    // Gets or creates the ship's group in engine custom data (a per-battle map).
    private static WeaponGroup groupFor(CombatEngineAPI engine, ShipAPI rootShip) {
        Network network = (Network) engine.getCustomData().get(NETWORK_KEY);
        if (network == null) {
            network = new Network();
            engine.getCustomData().put(NETWORK_KEY, network);
        }
        WeaponGroup group = network.groupsByRootShip.get(rootShip);
        if (group == null) {
            group = new WeaponGroup();
            network.groupsByRootShip.put(rootShip, group);
        }
        return group;
    }

    private static boolean higherPriorityThreatInRange(CombatEngineAPI engine, WeaponAPI weapon, CombatEntityAPI currentTarget) {
        return isOutranked(optionsFor(engine, weapon), currentTarget);
    }

    // All options share one priority, so the first decides.
    private static boolean isOutranked(List<Option> options, CombatEntityAPI currentTarget) {
        return !options.isEmpty() && priorityOf(options.get(0).optionTarget) < priorityOf(currentTarget);
    }

    // Reassigns the group: keep good locks, spread doubled-up ones, then fill free weapons.
    private static void allocate(CombatEngineAPI engine, ShipAPI rootShip, WeaponAPI caller, WeaponGroup group, float time) {
        List<WeaponAPI> groupWeapons = activeStareWeapons(engine, rootShip, caller);
        group.locks.keySet().retainAll(groupWeapons);

        Map<WeaponAPI, List<Option>> optionsByWeapon = new IdentityHashMap<>();
        List<Option> allOptions = new ArrayList<>();
        for (WeaponAPI groupWeapon : groupWeapons) {
            List<Option> options = optionsFor(engine, groupWeapon);
            optionsByWeapon.put(groupWeapon, options);
            allOptions.addAll(options);
        }
        allOptions.sort(Comparator.comparingInt((Option option) -> priorityOf(option.optionTarget))
                .thenComparingDouble(option -> option.distanceSquared));

        Map<CombatEntityAPI, Integer> lockCounts = new IdentityHashMap<>();
        keepValidLocks(engine, group, groupWeapons, optionsByWeapon, lockCounts);
        spreadDuplicateLocks(group, groupWeapons, optionsByWeapon, lockCounts, time);
        assignFreeWeapons(group, groupWeapons, allOptions, lockCounts, time);
        group.nextAllocationTime = time + REALLOCATION_INTERVAL;
    }

    private static List<WeaponAPI> activeStareWeapons(CombatEngineAPI engine, ShipAPI rootShip, WeaponAPI caller) {
        List<ShipAPI> groupShips = new ArrayList<>();
        groupShips.add(rootShip);
        groupShips.addAll(rootShip.getChildModulesCopy());
        List<WeaponAPI> groupWeapons = new ArrayList<>();
        for (ShipAPI groupShip : groupShips) {
            if (rootShipOf(groupShip) != rootShip) continue;
            for (WeaponAPI candidate : groupShip.getAllWeapons()) {
                if (PathmakerIds.STARE_WEAPON.equals(candidate.getId()) && isActive(engine, candidate)) groupWeapons.add(candidate);
            }
        }
        if (!groupWeapons.contains(caller) && isActive(engine, caller)) groupWeapons.add(caller);
        return groupWeapons;
    }

    // Keeps valid, not-outranked locks and counts weapons per target.
    private static void keepValidLocks(CombatEngineAPI engine, WeaponGroup group, List<WeaponAPI> groupWeapons,
                                       Map<WeaponAPI, List<Option>> optionsByWeapon, Map<CombatEntityAPI, Integer> lockCounts) {
        for (WeaponAPI groupWeapon : groupWeapons) {
            Lock lock = group.locks.get(groupWeapon);
            if (lock == null) continue;
            if (!isEligible(engine, groupWeapon, lock.lockedTarget) || isOutranked(optionsByWeapon.get(groupWeapon), lock.lockedTarget)) {
                group.locks.remove(groupWeapon);
                continue;
            }
            lockCounts.put(lock.lockedTarget, lockCounts.getOrDefault(lock.lockedTarget, 0) + 1);
        }
    }

    // Moves weapons doubled up on a target (locked at least 0.5 s) to the closest uncovered target.
    private static void spreadDuplicateLocks(WeaponGroup group, List<WeaponAPI> groupWeapons, Map<WeaponAPI, List<Option>> optionsByWeapon,
                                             Map<CombatEntityAPI, Integer> lockCounts, float time) {
        for (WeaponAPI groupWeapon : groupWeapons) {
            Lock lock = group.locks.get(groupWeapon);
            if (lock == null || time - lock.lockedSince < MIN_LOCK_AGE_FOR_REBALANCE || lockCounts.getOrDefault(lock.lockedTarget, 0) < 2) {
                continue;
            }
            Option closestUncovered = null;
            for (Option option : optionsByWeapon.get(groupWeapon)) {
                if (lockCounts.getOrDefault(option.optionTarget, 0) == 0
                        && (closestUncovered == null || option.distanceSquared < closestUncovered.distanceSquared)) {
                    closestUncovered = option;
                }
            }
            if (closestUncovered == null) continue;
            lockCounts.put(lock.lockedTarget, lockCounts.get(lock.lockedTarget) - 1);
            group.locks.put(groupWeapon, new Lock(closestUncovered.optionTarget, time));
            lockCounts.put(closestUncovered.optionTarget, 1);
        }
    }

    // Gives free weapons targets: most urgent, then least covered, then closest.
    private static void assignFreeWeapons(WeaponGroup group, List<WeaponAPI> groupWeapons, List<Option> sortedOptions,
                                          Map<CombatEntityAPI, Integer> lockCounts, float time) {
        while (group.locks.size() < groupWeapons.size()) {
            Option bestOption = null;
            int bestPriority = SHIP_PRIORITY + 1;
            int fewestLocks = Integer.MAX_VALUE;
            for (Option option : sortedOptions) {
                if (group.locks.containsKey(option.optionWeapon)) continue;
                int priority = priorityOf(option.optionTarget);
                int existingLocks = lockCounts.getOrDefault(option.optionTarget, 0);
                if (priority < bestPriority || (priority == bestPriority && existingLocks < fewestLocks)) {
                    bestOption = option;
                    bestPriority = priority;
                    fewestLocks = existingLocks;
                }
            }
            if (bestOption == null) break;
            group.locks.put(bestOption.optionWeapon, new Lock(bestOption.optionTarget, time));
            lockCounts.put(bestOption.optionTarget, fewestLocks + 1);
        }
    }

    // In-range targets of the most urgent kind present. Note: unlike isEligible, doesn't skip 0-hitpoint missiles.
    private static List<Option> optionsFor(CombatEngineAPI engine, WeaponAPI weapon) {
        List<Option> options = new ArrayList<>();
        float rangeSquared = weapon.getRange() * weapon.getRange();
        for (MissileAPI missile : engine.getMissiles()) {
            if (!isHostileAndInPlay(engine, weapon, missile) || missile.isExpired() || !isTargetableMissile(missile)) continue;
            float distanceSquared = distanceSquared(weapon, missile);
            if (distanceSquared <= rangeSquared) options.add(new Option(weapon, missile, distanceSquared));
        }
        if (!options.isEmpty()) return options;

        int bestPriority = Integer.MAX_VALUE;
        for (ShipAPI ship : engine.getShips()) {
            if (!isHostileAndInPlay(engine, weapon, ship) || !isTargetableShip(ship)) continue;
            int priority = priorityOf(ship);
            float distanceSquared = distanceSquared(weapon, ship);
            if (distanceSquared > rangeSquared || priority > bestPriority) continue;
            if (priority < bestPriority) {
                options.clear();
                bestPriority = priority;
            }
            options.add(new Option(weapon, ship, distanceSquared));
        }
        return options;
    }

    private static boolean isEligible(CombatEngineAPI engine, WeaponAPI weapon, CombatEntityAPI candidate) {
        if (candidate == null || !isHostileAndInPlay(engine, weapon, candidate) || candidate.isExpired()
                || candidate.getHitpoints() <= 0 || distanceSquared(weapon, candidate) > weapon.getRange() * weapon.getRange()) {
            return false;
        }
        if (candidate instanceof MissileAPI) return isTargetableMissile((MissileAPI) candidate);
        if (candidate instanceof ShipAPI) return isTargetableShip((ShipAPI) candidate);
        return false;
    }

    // Owner is the side number: 0 player, 1 enemy, 100 neutral.
    private static boolean isHostileAndInPlay(CombatEngineAPI engine, WeaponAPI weapon, CombatEntityAPI candidate) {
        return candidate.getOwner() != weapon.getShip().getOwner()
                && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                && engine.isEntityInPlay(candidate)
                && candidate.getCollisionClass() != CollisionClass.NONE;
    }

    private static boolean isTargetableMissile(MissileAPI missile) {
        return !missile.isFizzling() && !missile.isFading() && !missile.didDamage() && !missile.isFlare() && !missile.isDecoyFlare();
    }

    private static boolean isTargetableShip(ShipAPI ship) {
        return ship.isAlive() && !ship.isHulk() && !ship.isPhased() && ship.isTargetable();
    }

    private static int priorityOf(CombatEntityAPI candidate) {
        if (candidate instanceof MissileAPI) return MISSILE_PRIORITY;
        return ((ShipAPI) candidate).isFighter() ? FIGHTER_PRIORITY : SHIP_PRIORITY;
    }

    private static boolean isActive(CombatEngineAPI engine, WeaponAPI weapon) {
        ShipAPI ship = weapon.getShip();
        return ship.isAlive() && !ship.isHulk() && engine.isEntityInPlay(ship)
                && !weapon.isDisabled() && !weapon.isForceDisabled() && !weapon.isPermanentlyDisabled();
    }

    // The parent ship of a module, or the ship itself.
    private static ShipAPI rootShipOf(ShipAPI ship) {
        ShipAPI parent = ship.getParentStation();
        return parent != null && parent.isAlive() ? parent : ship;
    }

    private static float distanceSquared(WeaponAPI weapon, CombatEntityAPI entity) {
        Vector2f weaponLocation = weapon.getLocation();
        Vector2f entityLocation = entity.getLocation();
        float dx = entityLocation.x - weaponLocation.x;
        float dy = entityLocation.y - weaponLocation.y;
        return dx * dx + dy * dy;
    }

    @Override
    public boolean shouldFire() {
        return shouldFire;
    }

    // Called when the weapon group is toggled.
    @Override
    public void forceOff() {
        shouldFire = false;
    }

    @Override
    public Vector2f getTarget() {
        return target == null ? null : target.getLocation();
    }

    @Override
    public ShipAPI getTargetShip() {
        return target instanceof ShipAPI ? (ShipAPI) target : null;
    }

    @Override
    public MissileAPI getTargetMissile() {
        return target instanceof MissileAPI ? (MissileAPI) target : null;
    }

    @Override
    public WeaponAPI getWeapon() {
        return weapon;
    }
}
