package pathmaker.weapons.answer;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;

/** Autofire for the fixed siege cannon. Aim along the actual barrel, not a station's center. */
public final class AnswerAI implements AutofireAIPlugin {
    private final WeaponAPI weapon;
    private ShipAPI target;
    private Vector2f aimPoint;
    private boolean shouldFire;

    public AnswerAI(WeaponAPI weapon) { this.weapon = weapon; }

    @Override public void advance(float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isCombatOver()) { forceOff(); return; }
        if (engine.isPaused()) return;
        forceOff();
        ShipAPI source = weapon.getShip();
        if (!source.isAlive() || source.isHulk() || !engine.isEntityInPlay(source)
                || source.isRetreating() || source.isHoldFire() || source.isHoldFireOneFrame()
                || source.getFluxTracker().isOverloadedOrVenting()
                || weapon.isDisabled() || weapon.isForceDisabled() || weapon.isPermanentlyDisabled()) return;
        selectTarget(engine, source);
    }

    // Evaluate the current firing line independently of native center-point targeting.
    void selectTarget(CombatEngineAPI engine, ShipAPI source) {
        forceOff();
        Vector2f from = weapon.getFirePoint(0);
        if (from == null) from = weapon.getLocation();
        Vector2f to = Geometry.offset(from, weapon.getCurrAngle(), weapon.getRange());
        float nearest = Float.POSITIVE_INFINITY;
        for (ShipAPI candidate : engine.getShips()) {
            if (!isSolidTarget(engine, source, candidate)) continue;
            if (candidate.getOwner() != source.getOwner() && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                    && !candidate.isTargetable()) continue;
            Vector2f hit = firstContact(candidate, from, to);
            if (hit == null) continue;
            float distance = Geometry.distance(from, hit);
            if (distance < nearest) {
                nearest = distance;
                target = candidate;
                aimPoint = hit;
            }
        }
        // Do not shoot through friendly or neutral warships. The projectile itself ignores friendlies.
        if (target == null || target.getOwner() == source.getOwner()
                || target.getOwner() == PathmakerIds.NEUTRAL_OWNER || !target.isTargetable()) {
            forceOff();
            return;
        }
        shouldFire = true;
    }

    static boolean isSolidTarget(CombatEngineAPI engine, ShipAPI source, ShipAPI candidate) {
        return candidate != source && candidate.getParentStation() != source
                && candidate.isAlive() && !candidate.isHulk() && !candidate.isPhased()
                && !candidate.isFighter() && !candidate.isDrone()
                && candidate.getCollisionClass() != CollisionClass.NONE && engine.isEntityInPlay(candidate);
    }

    // Use the same hull and shield intersection math as the simulated projectile.
    static Vector2f firstContact(ShipAPI ship, Vector2f from, Vector2f to) {
        Vector2f hull = ship.isPointInBounds(from) ? new Vector2f(from) : LuddsAnswer.hullIntersection(ship, from, to);
        Vector2f shield = LuddsAnswer.shieldIntersection(ship, from, to);
        if (hull == null) return shield;
        if (shield == null) return hull;
        return Geometry.distance(from, shield) <= Geometry.distance(from, hull) ? shield : hull;
    }

    @Override public boolean shouldFire() { return shouldFire; }
    @Override public void forceOff() { shouldFire = false; target = null; aimPoint = null; }
    @Override public Vector2f getTarget() { return aimPoint; }
    @Override public ShipAPI getTargetShip() { return target; }
    @Override public MissileAPI getTargetMissile() { return null; }
    @Override public WeaponAPI getWeapon() { return weapon; }
}
