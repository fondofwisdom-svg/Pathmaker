package pathmaker.weapons.breath;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

// Autofire AI for Ludd's Breath (an AutofireAIPlugin picks targets and fire timing for one weapon);
// StareModPlugin.pickWeaponAutofireAI hands one to each Breath weapon.
public class BreathAI implements AutofireAIPlugin {
    private static final float RETARGET_INTERVAL = .15f;
    private static final float AIM_UPDATE_INTERVAL = .10f;
    private static final int FULL_COVERAGE = 12;

    private final WeaponAPI weapon;
    private ShipAPI target;
    private Vector2f aimPoint;
    private float retargetTimer;
    private float aimTimer;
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
            aimPoint = null;
            shouldFire = false;
            return;
        }
        if (engine.isPaused()) return;

        retargetTimer -= amount;
        aimTimer -= amount;
        if (!isValidTarget(engine, target)) aimPoint = null;
        else if (aimTimer <= 0f || aimPoint == null) {
            aimPoint = findAimPoint(target);
            aimTimer = AIM_UPDATE_INTERVAL;
        }
        if (aimPoint == null) {
            target = null;
            if (retargetTimer <= 0f) {
                target = findBestTarget(engine);
                retargetTimer = RETARGET_INTERVAL;
                aimTimer = AIM_UPDATE_INTERVAL;
            }
        }
        shouldFire = target != null && aimPoint != null
                && coneHits(target, muzzle(), weapon.getCurrAngle(), weapon.getRange())
                && !ownerShip.getFluxTracker().isOverloadedOrVenting()
                && !ownerShip.isHoldFire() && !ownerShip.isHoldFireOneFrame();
        if (shouldFire && isStarboardBreathHull(PathmakerShips.hullIdentity(ownerShip))) {
            weapon.setForceFireOneFrame(true);
        }
    }

    static boolean isStarboardBreathHull(String hullId) {
        return PathmakerIds.STARBOARD_HULL.equals(hullId)
                || (PathmakerIds.STARBOARD_HULL + PathmakerIds.RELEASED_SUFFIX).equals(hullId)
                || "pm_trial_starboard_released".equals(hullId);
    }

    // Returns the nearest valid enemy warship.
    private ShipAPI findBestTarget(CombatEngineAPI engine) {
        ShipAPI bestTarget = null;
        float bestScore = Float.MAX_VALUE;
        for (ShipAPI candidate : engine.getShips()) {
            if (!isValidTarget(engine, candidate)) continue;
            Vector2f point = findAimPoint(candidate);
            if (point == null) continue;
            float score = distanceTo(candidate);
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
                aimPoint = point;
            }
        }
        return bestTarget;
    }

    // Target eligibility is separate from the exact range and cone checks.
    private boolean isValidTarget(CombatEngineAPI engine, ShipAPI candidate) {
        return candidate != null
                && candidate.getOwner() != weapon.getShip().getOwner()
                && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                && candidate.isAlive()
                && !candidate.isHulk()
                && !candidate.isFighter()
                && !candidate.isPhased()
                && candidate.isTargetable()
                && engine.isEntityInPlay(candidate)
                && candidate.getCollisionClass() != CollisionClass.NONE;
    }

    private Vector2f muzzle() {
        Vector2f point = weapon.getFirePoint(0);
        return point == null ? weapon.getLocation() : point;
    }

    // Maximize actual spray coverage. The centre is a cheap first candidate,
    // not a requirement: search reachable hull edges and active shield arcs when
    // it is not a full hit. Only refresh this more expensive aim search periodically.
    private Vector2f findAimPoint(ShipAPI ship) {
        Vector2f pivot = weapon.getLocation();
        Vector2f from = muzzle();
        float muzzleOffset = Geometry.distance(pivot, from);
        Vector2f centre = ship.getLocation();
        // Broad phase only: use the actual outline extent when a ship has a large/irregular hull.
        BoundsAPI bounds = ship.getExactBounds();
        if (bounds != null) bounds.update(centre, ship.getFacing());
        float range = weapon.getRange();
        float reach = range + muzzleOffset;
        ShieldAPI shield = ship.getShield();
        boolean shieldInReach = shield != null && shield.isOn()
                && Geometry.distance(pivot, shield.getLocation()) <= reach + shield.getRadius();
        boolean hullInReach = ship.isPointInBounds(pivot);
        if (bounds != null) {
            for (BoundsAPI.SegmentAPI edge : bounds.getSegments()) {
                if (Geometry.distance(pivot, closestPoint(pivot, edge)) <= reach) {
                    hullInReach = true;
                    break;
                }
            }
        } else {
            // No bounds: allow the native ray query to decide rather than assuming a hit.
            hullInReach = Geometry.distance(pivot, centre) <= reach + ship.getCollisionRadius();
        }
        if (!hullInReach && !shieldInReach) return null;

        Aim best = new Aim();
        considerAim(best, ship, pivot, from, centre, range);
        if (best.coverage == FULL_COVERAGE) return best.point;
        if (bounds != null && hullInReach) {
            for (BoundsAPI.SegmentAPI edge : bounds.getSegments()) {
                Vector2f near = closestPoint(pivot, edge);
                if (Geometry.distance(pivot, near) > reach) continue;
                considerAim(best, ship, pivot, from, near, range);
                considerAim(best, ship, pivot, from, edge.getP1(), range);
                // A midpoint can centre the spray across a long, narrow hull edge.
                considerAim(best, ship, pivot, from, new Vector2f(
                        (edge.getP1().x + edge.getP2().x) * .5f,
                        (edge.getP1().y + edge.getP2().y) * .5f), range);
                if (best.coverage == FULL_COVERAGE) return best.point;
            }
        }
        if (shieldInReach) {
            Vector2f shieldCentre = shield.getLocation();
            considerAim(best, ship, pivot, from, shieldCentre, range);
            // Try the active shield arc's centre and both edges, not its entire circle.
            for (float factor : new float[]{0f, -.49f, .49f}) {
                Vector2f point = Geometry.offset(shieldCentre,
                        shield.getFacing() + factor * shield.getActiveArc(), shield.getRadius());
                considerAim(best, ship, pivot, from, point, range);
                if (best.coverage == FULL_COVERAGE) break;
            }
        }
        return best.point;
    }

    private static final class Aim {
        Vector2f point;
        int coverage;
        float turn = Float.POSITIVE_INFINITY;
        // Quantized half-degree bearings avoid repeating the same cone tests on
        // neighboring vertices (especially on irregular station collision outlines).
        final java.util.Set<Integer> tested = new java.util.HashSet<>();
    }

    private void considerAim(Aim best, ShipAPI ship, Vector2f pivot, Vector2f from, Vector2f point, float range) {
        // WeaponAPI.getArcFacing() returns the slot's local angle, not its
        // current world facing. Native slot arc checks add the owner's facing.
        float arcFacing = weapon.getShip().getFacing() + weapon.getArcFacing();
        float relativeAngle = Geometry.clamp(
                Geometry.aimError(arcFacing, Geometry.angleTo(pivot, point)), weapon.getArc() * .5f);
        if (!best.tested.add(Math.round(relativeAngle * 2f))) return;
        float angle = arcFacing + relativeAngle;
        // Rotate the real muzzle offset with the projected turret bearing.
        float muzzleBearing = Geometry.angleTo(pivot, from) + Geometry.aimError(weapon.getCurrAngle(), angle);
        Vector2f projectedMuzzle = Geometry.offset(pivot, muzzleBearing, Geometry.distance(pivot, from));
        int coverage = coneCoverage(ship, projectedMuzzle, angle, range);
        float turn = Math.abs(Geometry.aimError(weapon.getCurrAngle(), angle));
        if (coverage > 0 && (coverage > best.coverage || (coverage == best.coverage && turn < best.turn))) {
            best.coverage = coverage;
            best.turn = turn;
            best.point = Geometry.offset(pivot, angle, Math.max(1f, Geometry.distance(pivot, point)));
        }
    }

    private static Vector2f closestPoint(Vector2f point, BoundsAPI.SegmentAPI edge) {
        Vector2f a = edge.getP1(), b = edge.getP2();
        float dx = b.x - a.x, dy = b.y - a.y;
        float lengthSq = dx * dx + dy * dy;
        float t = lengthSq > 0 ? Math.max(0f, Math.min(1f,
                ((point.x - a.x) * dx + (point.y - a.y) * dy) / lengthSq)) : 0f;
        return new Vector2f(a.x + dx * t, a.y + dy * t);
    }

    // The centre and four inner lanes are always emitted; the two outer lanes
    // alternate randomly. Reject an empty bounding circle and a lone outer-lane
    // graze, but do not require centre-line contact for a wide spray.
    static boolean coneHits(ShipAPI ship, Vector2f from, float angle, float range) {
        if (range <= 0f) return false;
        if (ship.isPointInBounds(from)) return true;
        for (float offset : BreathShot.RELIABLE_AIM_LANES) {
            if (rayHits(ship, from, Geometry.offset(from, angle + offset, range))) return true;
        }
        return rayHits(ship, from, Geometry.offset(from, angle - 9f, range))
                && rayHits(ship, from, Geometry.offset(from, angle + 9f, range));
    }

    // Two points for each certain lane, one for each randomly selected outer
    // lane. A single outer-only graze is deliberately not a valid solution.
    static int coneCoverage(ShipAPI ship, Vector2f from, float angle, float range) {
        if (range <= 0f) return 0;
        if (ship.isPointInBounds(from)) return FULL_COVERAGE;
        int inner = 0;
        for (float offset : BreathShot.RELIABLE_AIM_LANES) {
            if (rayHits(ship, from, Geometry.offset(from, angle + offset, range))) inner += 2;
        }
        int outer = 0;
        if (rayHits(ship, from, Geometry.offset(from, angle - 9f, range))) outer++;
        if (rayHits(ship, from, Geometry.offset(from, angle + 9f, range))) outer++;
        return inner == 0 && outer < 2 ? 0 : inner + outer;
    }

    private static boolean rayHits(ShipAPI ship, Vector2f from, Vector2f to) {
        // Native checkCollisionVsRay updates and queries the real hull polygon.
        if (ship.checkCollisionVsRay(from, to) != null) return true;
        ShieldAPI shield = ship.getShield();
        if (shield == null || !shield.isOn()) return false;
        if (ship.getFluxTracker() != null && ship.getFluxTracker().isOverloadedOrVenting()) return false;
        Vector2f centre = shield.getLocation();
        float dx = to.x - from.x, dy = to.y - from.y;
        float x = from.x - centre.x, y = from.y - centre.y;
        float a = dx * dx + dy * dy, b = 2f * (x * dx + y * dy);
        float c = x * x + y * y - shield.getRadius() * shield.getRadius();
        if (c <= 0 && shield.isWithinArc(from)) return true;
        float discriminant = b * b - 4f * a * c;
        if (a <= 0 || c < 0 || discriminant < 0) return false;
        float t = (-b - (float)Math.sqrt(discriminant)) / (2f * a);
        return t >= 0 && t <= 1 && shield.isWithinArc(new Vector2f(from.x + dx * t, from.y + dy * t));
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

    // Reachable aim point, which can be an exposed edge instead of the ship centre.
    @Override
    public Vector2f getTarget() {
        return aimPoint;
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
