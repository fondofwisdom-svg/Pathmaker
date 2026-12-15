package pathmaker.weapons.breath;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;

// Autofire AI for Ludd's Breath (an AutofireAIPlugin picks targets and fire timing for one weapon);
// StareModPlugin.pickWeaponAutofireAI hands one to each Breath weapon.
public class BreathAI implements AutofireAIPlugin {
    private static final float AIM_TOLERANCE = 5f;
    private static final float ARC_TOLERANCE = 0.5f;
    private static final float FIGHTER_SCORE_PENALTY = 10000;

    private final WeaponAPI weapon;
    private ShipAPI target;
    private boolean shouldFire;

    public BreathAI(WeaponAPI weapon) {
        this.weapon = weapon;
    }

    // Called every frame while the weapon group is on autofire (amount = seconds since last frame);
    // keeps a valid target and decides whether to fire.
    @Override
    public void advance(float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        ShipAPI ownerShip = weapon.getShip();
        if (engine == null || engine.isCombatOver() || !ownerShip.isAlive() || ownerShip.isHulk()
                || !engine.isEntityInPlay(ownerShip) || weapon.isDisabled() || weapon.isForceDisabled()
                || weapon.isPermanentlyDisabled()) {
            target = null;
            shouldFire = false;
            return;
        }
        if (engine.isPaused()) return;

        if (!isValidTarget(engine, target)) target = findBestTarget(engine);
        shouldFire = target != null
                && Math.abs(Geometry.aimError(weapon.getCurrAngle(), Geometry.angleTo(weapon.getLocation(), target.getLocation()))) <= AIM_TOLERANCE
                && !ownerShip.getFluxTracker().isOverloadedOrVenting()
                && !ownerShip.isHoldFire();
        if (shouldFire && isStarboardBreathHull(ownerShip.getHullSpec().getHullId())) {
            weapon.setForceFireOneFrame(true);
        }
    }

    static boolean isStarboardBreathHull(String hullId) {
        return PathmakerIds.STARBOARD_HULL.equals(hullId)
                || (PathmakerIds.STARBOARD_HULL + PathmakerIds.RELEASED_SUFFIX).equals(hullId)
                || "pm_trial_starboard_released".equals(hullId);
    }

    // Returns the nearest valid enemy, with fighters only chosen when no ship is in reach.
    private ShipAPI findBestTarget(CombatEngineAPI engine) {
        ShipAPI bestTarget = null;
        float bestScore = Float.MAX_VALUE;
        for (ShipAPI candidate : engine.getShips()) {
            if (!isValidTarget(engine, candidate)) continue;
            float score = distanceTo(candidate) + (candidate.isFighter() ? FIGHTER_SCORE_PENALTY : 0);
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
            }
        }
        return bestTarget;
    }

    // True for a live, hostile, unphased ship within range and inside the turret's arc.
    private boolean isValidTarget(CombatEngineAPI engine, ShipAPI candidate) {
        return candidate != null
                && candidate.getOwner() != weapon.getShip().getOwner()
                && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                && candidate.isAlive()
                && !candidate.isHulk()
                && !candidate.isPhased()
                && candidate.isTargetable()
                && engine.isEntityInPlay(candidate)
                && distanceTo(candidate) <= weapon.getRange() + candidate.getCollisionRadius()
                && weapon.distanceFromArc(candidate.getLocation()) <= ARC_TOLERANCE;
    }

    private float distanceTo(ShipAPI ship) {
        return Geometry.distance(weapon.getLocation(), ship.getLocation());
    }

    @Override
    public boolean shouldFire() {
        return shouldFire;
    }

    // Called when the weapon group is toggled; stops firing until advance decides again.
    @Override
    public void forceOff() {
        shouldFire = false;
    }

    // Point the game turns the turret towards (the target's centre, no leading).
    @Override
    public Vector2f getTarget() {
        return target == null ? null : target.getLocation();
    }

    @Override
    public ShipAPI getTargetShip() {
        return target;
    }

    @Override
    public MissileAPI getTargetMissile() {
        return null;
    }

    @Override
    public WeaponAPI getWeapon() {
        return weapon;
    }
}
