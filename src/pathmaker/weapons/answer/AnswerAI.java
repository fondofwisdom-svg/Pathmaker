package pathmaker.weapons.answer;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.BoundsAPI;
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
        float obstruction = Float.POSITIVE_INFINITY;
        float duration = weapon.getRange() / LuddsAnswer.SHELL_SPEED;
        if (duration <= 0) return;
        for (ShipAPI candidate : engine.getShips()) {
            if (!isSolidTarget(engine, source, candidate)) continue;
            boolean friendly = candidate.getOwner() == source.getOwner()
                    || candidate.getOwner() == PathmakerIds.NEUTRAL_OWNER;
            if (!friendly && (!candidate.isTargetable()
                    || !isHullInRange(candidate, from, weapon.getRange()))) continue;
            Vector2f relativeEnd = new Vector2f(to);
            Vector2f velocity = candidate.getVelocity();
            if (velocity != null) {
                relativeEnd.x -= velocity.x * duration;
                relativeEnd.y -= velocity.y * duration;
            }
            if (friendly) {
                obstruction = Math.min(obstruction, Math.min(contactFraction(candidate, from, relativeEnd, false),
                        contactFraction(candidate, from, to, false)));
                continue;
            }
            // A shield-only intersection is not a valid aim solution. Shields still absorb actual shots.
            float fraction = contactFraction(candidate, from, relativeEnd, true);
            if (fraction >= nearest || !hasClearance(candidate, from, relativeEnd)) continue;
            nearest = fraction;
            target = candidate;
            aimPoint = new Vector2f(from.x + (to.x - from.x) * fraction,
                    from.y + (to.y - from.y) * fraction);
        }
        if (target == null || obstruction <= nearest) { forceOff(); return; }
        shouldFire = true;
    }

    // Require the present hull, not its shield or future position, to be within muzzle range.
    static boolean isHullInRange(ShipAPI ship, Vector2f from, float range) {
        if (ship.isPointInBounds(from)) return true;
        BoundsAPI bounds = ship.getExactBounds();
        if (bounds == null) return Geometry.distance(from, ship.getLocation()) <= range;
        bounds.update(ship.getLocation(), ship.getFacing());
        float rangeSq = range * range;
        for (BoundsAPI.SegmentAPI segment : bounds.getSegments()) {
            Vector2f a = segment.getP1(), b = segment.getP2();
            float dx = b.x - a.x, dy = b.y - a.y;
            float lengthSq = dx * dx + dy * dy;
            float t = lengthSq > 0 ? Math.max(0f, Math.min(1f,
                    ((from.x - a.x) * dx + (from.y - a.y) * dy) / lengthSq)) : 0f;
            float x = a.x + t * dx - from.x, y = a.y + t * dy - from.y;
            if (x * x + y * y <= rangeSq) return true;
        }
        return false;
    }

    private static float contactFraction(ShipAPI ship, Vector2f from, Vector2f to, boolean hullOnly) {
        Vector2f hit = hullOnly ? (ship.isPointInBounds(from) ? new Vector2f(from)
                : LuddsAnswer.hullIntersection(ship, from, to)) : firstContact(ship, from, to);
        if (hit == null) return Float.POSITIVE_INFINITY;
        float dx = to.x - from.x, dy = to.y - from.y;
        float lengthSq = dx * dx + dy * dy;
        if (lengthSq < .000001f) return ship.isPointInBounds(from) ? 0 : Float.POSITIVE_INFINITY;
        float fraction = ((hit.x - from.x) * dx + (hit.y - from.y) * dy) / lengthSq;
        return fraction >= 0 && fraction <= 1 ? fraction : Float.POSITIVE_INFINITY;
    }

    private static boolean hasClearance(ShipAPI ship, Vector2f from, Vector2f to) {
        float dx = to.x - from.x, dy = to.y - from.y;
        float length = (float) Math.hypot(dx, dy);
        if (length < .001f) return false;
        float ox = -dy * 6f / length, oy = dx * 6f / length;
        return contactFraction(ship, new Vector2f(from.x + ox, from.y + oy),
                new Vector2f(to.x + ox, to.y + oy), true) < Float.POSITIVE_INFINITY
                && contactFraction(ship, new Vector2f(from.x - ox, from.y - oy),
                new Vector2f(to.x - ox, to.y - oy), true) < Float.POSITIVE_INFINITY;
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
