package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.combat.WeaponGroupAPI;
import java.awt.Color;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;

// Custom ship AI for a released module, set with setShipAI so the game calls advance() every frame instead of its own AI.
// Assault modules ram, side modules flank and touch-detonate, transports fly into enemy clusters and blow up on a fuse.
final class Pursuit implements ShipAIPlugin {
    // Ids for the max speed modifiers.
    private static final String SEPARATION_SPEED_ID = "pm_separation_speed";
    private static final String RAM_CHARGE_SPEED_ID = "pm_ram_charge";
    // Times in seconds.
    private static final float PROTECTION_TIME = 3f;
    private static final float ARMING_TIME = 1.2f;
    private static final float MAX_LIFETIME = 100f;
    private static final float RETARGET_INTERVAL = .7f;
    private static final float RAM_CHARGE_SPEED_BONUS = 400f;
    // Degrees per second.
    private static final float RAM_MAX_TURN_RATE = 36f;
    // Speed lost per second while lining up.
    private static final float RAM_BRAKING = 450f;
    private static final float RAM_CHARGE_DISTANCE = 600f;
    private static final float RAM_FUSE = .15f;
    private static final float CARGO_FUSE = 1.25f;
    private static final float CARGO_FLASH_INTERVAL = .16f;
    private static final float CARGO_TRIGGER_DISTANCE = 180;
    private static final float CARGO_CLUSTER_RADIUS = 850f;
    // 6 units, squared to compare against squared distances.
    private static final float CONTACT_TOLERANCE_SQUARED = 36;

    final ShipAPI releasedShip;
    boolean finished = false;
    // The core this module came from.
    private final ShipAPI carrier;
    private final boolean rammer;
    private final boolean cargo;
    private final float launchAngle;
    // Shared AI state other game code may read; this AI sets none itself.
    private final ShipwideAIFlags flags = new ShipwideAIFlags();
    private final ShipAIConfig config = new ShipAIConfig();
    private float age = 0;
    private float retargetTimer = 0;
    private ShipAPI target;
    private boolean separated = false;
    // -1 or 1 for which side to flank, 0 until chosen.
    private float flankSide = 0;
    private boolean rearCommitted = false;
    // Seconds until detonation, or -1 while no fuse is lit.
    private float fuse = -1;
    private float flashClock = 0;
    private ShipAPI impactTarget;
    private boolean charging = false;
    private boolean ramAligned = false;

    // Picks the behaviour from the module's hull id.
    Pursuit(ShipAPI releasedShip, ShipAPI carrier, String hullId, float releaseAngle) {
        this.releasedShip = releasedShip;
        this.carrier = carrier;
        rammer = hullId.equals(PathmakerIds.ASSAULT_HULL);
        cargo = hullId.contains("transport");
        launchAngle = releaseAngle;
    }

    // Main AI step each frame (amount = seconds since last frame): separate from the core, tick fuses, pick a target, attack.
    @Override
    public void advance(float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || finished || !releasedShip.isAlive()) return;
        age += amount;
        flags.advance(amount);
        if (age >= PROTECTION_TIME) Martyrdom.setReleaseProtection(releasedShip, false);
        if (!separated) {
            if (!hasClearedCarrierHull()) {
                holdSeparation();
                return;
            }
            separated = true;
            releasedShip.getMutableStats().getMaxSpeed().unmodify(SEPARATION_SPEED_ID);
            releasedShip.setCollisionClass(CollisionClass.SHIP);
        }
        preventCarrierImpact(amount);
        if (fuse >= 0 && advanceFuse(engine, amount)) return;

        retargetTimer -= amount;
        if (!isValidTarget(target) || retargetTimer <= 0) reconsiderTarget(engine);
        if (fuse < 0 && age > MAX_LIFETIME) {
            detonate(engine, null, false);
            return;
        }
        if (!isValidTarget(target)) {
            ramAligned = false;
            if (charging) cancelCharge();
            target = chooseTarget(engine);
            if (!isValidTarget(target)) {
                releasedShip.giveCommand(ShipCommand.DECELERATE, null, 0);
                return;
            }
        }
        releasedShip.setShipTarget(target);
        for (WeaponGroupAPI group : releasedShip.getWeaponGroupsCopy()) {
            if (!group.isAutofiring()) group.toggleOn();
        }
        if (rammer) {
            advanceRammer(engine, amount);
            return;
        }
        steerTowardsAttackPosition(amount);
        if (fuse < 0 && age > ARMING_TIME && isClearOfCarrier()) triggerOnProximity(engine);
    }

    // Keeps drifting straight out from the core with collisions and guns off until clear.
    private void holdSeparation() {
        releasedShip.setCollisionClass(CollisionClass.NONE);
        releasedShip.blockCommandForOneFrame(ShipCommand.DECELERATE);
        releasedShip.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
        releasedShip.setShipTarget(null);
        pushAway();
        releasedShip.setHoldFireOneFrame(true);
    }

    // Counts the fuse down and detonates at zero; returns true when the rest of this frame's AI should be skipped.
    private boolean advanceFuse(CombatEngineAPI engine, float amount) {
        fuse -= amount;
        if (rammer) {
            releasedShip.giveCommand(ShipCommand.ACCELERATE, null, 0);
            if (charging) releasedShip.getMutableStats().getMaxSpeed().modifyFlat(RAM_CHARGE_SPEED_ID, RAM_CHARGE_SPEED_BONUS);
        }
        if (cargo) {
            flashClock -= amount;
            if (flashClock <= 0) {
                flashClock = CARGO_FLASH_INTERVAL;
                engine.addHitParticle(new Vector2f(releasedShip.getLocation()), new Vector2f(releasedShip.getVelocity()),
                        releasedShip.getCollisionRadius() * 2.2f, 1f, .13f, new Color(255, 60, 25));
            }
            // Jitter on and off about six times a second.
            if (((int) (fuse * 12)) % 2 == 0) releasedShip.setJitter(this, new Color(255, 65, 20, 180), 1f, 5, 5f);
        }
        if (fuse <= 0) {
            detonate(engine, rammer ? impactTarget : null, true);
            return true;
        }
        return rammer;
    }

    // Periodically switches to a better target, unless already close to the current one or charging.
    private void reconsiderTarget(CombatEngineAPI engine) {
        retargetTimer = RETARGET_INTERVAL;
        boolean committed = isValidTarget(target)
                && Geometry.distance(releasedShip.getLocation(), target.getLocation())
                <= releasedShip.getCollisionRadius() + target.getCollisionRadius() + (cargo ? 260f : 180f);
        if (committed || charging) return;
        ShipAPI bestTarget = chooseTarget(engine);
        if (bestTarget == target) return;
        target = bestTarget;
        flankSide = 0;
        rearCommitted = false;
        ramAligned = false;
    }

    // Rammer: stop and turn to face the target, then burn drive straight in; contact lights a short fuse.
    private void advanceRammer(CombatEngineAPI engine, float amount) {
        float distanceToTarget = Geometry.distance(releasedShip.getLocation(), target.getLocation());
        float contactDistance = releasedShip.getCollisionRadius() + target.getCollisionRadius();
        if (age > ARMING_TIME && isClearOfCarrier() && detectRamContact(engine)) return;

        Vector2f goal = avoidCarrier(target.getLocation());
        // avoidCarrier returns the same object when no detour is needed.
        boolean directPath = goal == target.getLocation() || Geometry.distance(goal, target.getLocation()) < 1f;
        float aimAngle = Geometry.angleTo(releasedShip.getLocation(), goal);
        float aimError = Geometry.angleDelta(releasedShip.getFacing(), aimAngle);
        Vector2f velocity = releasedShip.getVelocity();
        float maxTurnRate = Math.max(0f, Math.min(RAM_MAX_TURN_RATE, releasedShip.getMutableStats().getMaxTurnRate().getModifiedValue()));
        float turn = Geometry.clamp(aimError, maxTurnRate * amount);
        // Turns by setting facing directly rather than through the ship's own turning.
        releasedShip.setAngularVelocity(0f);
        releasedShip.setFacing(releasedShip.getFacing() + turn);
        aimError = Geometry.angleDelta(releasedShip.getFacing(), aimAngle);
        float gap = distanceToTarget - contactDistance;

        if (Math.abs(aimError) > 7f || (charging && !directPath)) ramAligned = false;
        if (!ramAligned) {
            if (charging) cancelCharge();
            releasedShip.blockCommandForOneFrame(ShipCommand.ACCELERATE);
            releasedShip.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
            // Brake by shrinking the velocity vector directly.
            float speed = velocity.length();
            float brakedSpeed = Math.max(0f, speed - RAM_BRAKING * amount);
            if (speed > 0f) velocity.scale(brakedSpeed / speed);
            if (Math.abs(aimError) <= 2f && brakedSpeed <= 12f) {
                ramAligned = true;
                velocity.set(0f, 0f);
            } else {
                preventCarrierImpact(amount);
                return;
            }
        }
        if (!charging && directPath && gap < RAM_CHARGE_DISTANCE && Math.abs(aimError) <= 2f && (isOutsideRoutingField() || clearApproachTo(target.getLocation()))) {
            charging = true;
            releasedShip.useSystem();
            engine.addFloatingText(releasedShip.getLocation(), "BURN DRIVE", 24, Color.ORANGE, releasedShip, 1, 1);
        }
        if (charging) releasedShip.getMutableStats().getMaxSpeed().modifyFlat(RAM_CHARGE_SPEED_ID, RAM_CHARGE_SPEED_BONUS);
        releasedShip.giveCommand(ShipCommand.ACCELERATE, null, 0);
        preventCarrierImpact(amount);
        if (charging) {
            Vector2f nozzle = Geometry.offset(releasedShip.getLocation(), releasedShip.getFacing() + 180, 64);
            engine.addHitParticle(nozzle, Geometry.offset(new Vector2f(velocity), releasedShip.getFacing() + 180, 500), 65, 1f, .15f,
                    new Color(255, 180, 90));
        }
    }

    // Ends a ram charge: removes the speed bonus and switches off the burn drive.
    private void cancelCharge() {
        charging = false;
        releasedShip.getMutableStats().getMaxSpeed().unmodify(RAM_CHARGE_SPEED_ID);
        if (releasedShip.getSystem() != null && releasedShip.getSystem().isActive()) releasedShip.getSystem().deactivate();
    }

    // Side modules head for the target's flank or rear; transports head straight in. Both route around the core.
    private void steerTowardsAttackPosition(float amount) {
        Vector2f goal = target.getLocation();
        float angleFromTargetRear = Geometry.angleDelta(target.getFacing() + 180, Geometry.angleTo(target.getLocation(), releasedShip.getLocation()));
        if (!cargo && Math.abs(angleFromTargetRear) < 65) rearCommitted = true;
        boolean targetNearCarrier = carrier.isAlive() && Geometry.distance(carrier.getLocation(), target.getLocation()) < routingRadius();
        if (!cargo && !rearCommitted && !targetNearCarrier) goal = flankApproachPoint();
        goal = avoidCarrier(goal);
        float bearing = Geometry.angleTo(releasedShip.getLocation(), goal);
        float headingError = Geometry.angleDelta(releasedShip.getFacing(), bearing);
        if (cargo) {
            steerCargo(headingError);
        } else {
            steerHunter(headingError, amount);
        }
    }

    // A waypoint behind the target if already roughly behind it, otherwise off its flank on our side.
    private Vector2f flankApproachPoint() {
        float angleToSelf = Geometry.angleTo(target.getLocation(), releasedShip.getLocation());
        if (flankSide == 0) flankSide = Geometry.angleDelta(target.getFacing(), angleToSelf) >= 0 ? 1 : -1;
        float flankDistance = target.getCollisionRadius() + releasedShip.getCollisionRadius() + 180;
        if (Math.abs(Geometry.angleDelta(target.getFacing() + 180, angleToSelf)) < 100) {
            return Geometry.offset(target.getLocation(), target.getFacing() + 180, target.getCollisionRadius() + releasedShip.getCollisionRadius() + 130);
        }
        return Geometry.offset(target.getLocation(), target.getFacing() + flankSide * 120, flankDistance);
    }

    // Agile steering for side modules: turns by setting angular velocity and damps sideways drift.
    private void steerHunter(float headingError, float amount) {
        // Turn rate proportional to the heading error, capped at 220 deg/s and 600 deg/s^2.
        float desiredTurnRate = Geometry.clamp(headingError * 5f, 220f);
        float currentTurnRate = releasedShip.getAngularVelocity();
        float maxChange = 600f * amount;
        releasedShip.setAngularVelocity(currentTurnRate + Geometry.clamp(desiredTurnRate - currentTurnRate, maxChange));
        if (Math.abs(headingError) < 25f) releasedShip.giveCommand(ShipCommand.ACCELERATE, null, 0);
        else releasedShip.giveCommand(ShipCommand.DECELERATE, null, 0);

        // Remove part of the velocity pointing sideways (perpendicular to facing) so it flies where it points.
        Vector2f velocity = releasedShip.getVelocity();
        float facingRadians = (float) Math.toRadians(releasedShip.getFacing());
        float sidewaysX = -(float) Math.sin(facingRadians);
        float sidewaysY = (float) Math.cos(facingRadians);
        float lateralSpeed = velocity.x * sidewaysX + velocity.y * sidewaysY;
        float damping = Math.min(1f, amount * 4f);
        velocity.x -= sidewaysX * lateralSpeed * damping;
        velocity.y -= sidewaysY * lateralSpeed * damping;
        preventCarrierImpact(amount);
    }

    // Plain steering for transports using the normal turn and thrust commands.
    private void steerCargo(float headingError) {
        if (headingError > 2) releasedShip.giveCommand(ShipCommand.TURN_LEFT, null, 0);
        else if (headingError < -2) releasedShip.giveCommand(ShipCommand.TURN_RIGHT, null, 0);
        if (Math.abs(headingError) < 65) releasedShip.giveCommand(ShipCommand.ACCELERATE, null, 0);
        else releasedShip.giveCommand(ShipCommand.DECELERATE, null, 0);
    }

    // Transports light their fuse near any enemy; side modules detonate on touching an enemy hull or shield.
    private void triggerOnProximity(CombatEngineAPI engine) {
        for (ShipAPI enemy : new ArrayList<>(engine.getShips())) {
            if (!isValidTarget(enemy)) continue;
            if (cargo) {
                float contactRadius = releasedShip.getCollisionRadius() + enemy.getCollisionRadius();
                if (Geometry.distance(releasedShip.getLocation(), enemy.getLocation()) <= contactRadius + CARGO_TRIGGER_DISTANCE) {
                    impactTarget = enemy;
                    fuse = CARGO_FUSE;
                    flashClock = 0;
                    return;
                }
            } else if (isTouchingShield(enemy) || isTouchingHull(enemy)) {
                detonate(engine, enemy, true);
                return;
            }
        }
    }

    // Sets velocity to the core's velocity plus an outward push, raising max speed so the engine does not clamp it.
    void pushAway() {
        float outwardAngle = Geometry.distance(carrier.getLocation(), releasedShip.getLocation()) > 1
                ? Geometry.angleTo(carrier.getLocation(), releasedShip.getLocation())
                : launchAngle;
        float separationSpeed = cargo ? 145 : rammer ? 245 : 220;
        Vector2f velocity = Geometry.offset(new Vector2f(carrier.getVelocity()), outwardAngle, separationSpeed);
        MutableStat maxSpeed = releasedShip.getMutableStats().getMaxSpeed();
        maxSpeed.unmodify(SEPARATION_SPEED_ID);
        maxSpeed.modifyFlat(SEPARATION_SPEED_ID, Math.max(0f, velocity.length() + 25f - maxSpeed.getModifiedValue()));
        releasedShip.getVelocity().set(velocity);
    }

    // Rough ship radius: the larger of the collision radius and half the sprite's diagonal.
    private static float extent(ShipAPI ship) {
        return Math.max(ship.getCollisionRadius(), .5f * (float) Math.hypot(ship.getSpriteAPI().getWidth(), ship.getSpriteAPI().getHeight()));
    }

    // The living core and its remaining modules, excluding this ship.
    private List<ShipAPI> carrierPieces() {
        List<ShipAPI> pieces = new ArrayList<>();
        if (carrier.isAlive()) pieces.add(carrier);
        for (ShipAPI module : carrier.getChildModulesCopy()) {
            if (module.isAlive() && module != releasedShip) pieces.add(module);
        }
        return pieces;
    }

    // How far the core and its modules reach from the core's centre.
    private float carrierEnvelope() {
        float envelope = 0;
        for (ShipAPI piece : carrierPieces()) {
            envelope = Math.max(envelope, Geometry.distance(carrier.getLocation(), piece.getLocation()) + extent(piece));
        }
        return envelope;
    }

    // Collision immunity is only needed while the actual hull outlines overlap.
    // The larger navigation circle is for steering, not collision immunity.
    private boolean hasClearedCarrierHull() {
        for (ShipAPI piece : carrierPieces()) {
            if (isTouchingHull(piece)) return false;
        }
        return true;
    }

    // True if this ship is at least 35 units clear of every carrier piece.
    private boolean isClearOfCarrier() {
        for (ShipAPI piece : carrierPieces()) {
            if (Geometry.distance(releasedShip.getLocation(), piece.getLocation()) < extent(releasedShip) + extent(piece) + 35f) return false;
        }
        return true;
    }

    // Radius of the circle around the core that this ship routes around.
    private float routingRadius() {
        return carrierEnvelope() + extent(releasedShip) + 65f;
    }

    // True once this ship is well outside the routing circle (or the core is dead).
    private boolean isOutsideRoutingField() {
        return !carrier.isAlive() || Geometry.distance(carrier.getLocation(), releasedShip.getLocation()) >= routingRadius() + 110f;
    }

    // Returns the goal unchanged if the straight path misses the core, otherwise a waypoint that circles around it.
    // For nearby enemies, allow an approach when the individual carrier pieces are clear.
    private Vector2f avoidCarrier(Vector2f goal) {
        if (!carrier.isAlive()) return goal;
        Vector2f carrierCenter = carrier.getLocation();
        Vector2f position = releasedShip.getLocation();
        float radius = routingRadius();
        float distanceFromCenter = Geometry.distance(carrierCenter, position);
        float bearingFromCenter = Geometry.angleTo(carrierCenter, position);
        float goalBearing = Geometry.angleTo(carrierCenter, goal);
        // Closest point on the straight path to the core's centre (projection clamped to the segment).
        float pathX = goal.x - position.x;
        float pathY = goal.y - position.y;
        float pathLengthSquared = pathX * pathX + pathY * pathY;
        float closestFraction = pathLengthSquared > 0
                ? Math.max(0, Math.min(1, ((carrierCenter.x - position.x) * pathX + (carrierCenter.y - position.y) * pathY) / pathLengthSquared))
                : 0;
        float closestApproach = Geometry.distance(carrierCenter, new Vector2f(position.x + closestFraction * pathX, position.y + closestFraction * pathY));
        if (distanceFromCenter >= radius && closestApproach >= radius) return goal;
        if (Geometry.distance(carrierCenter, goal) < radius && clearApproachTo(goal)) return goal;
        // Deep inside the circle: head straight out first.
        if (distanceFromCenter < radius - 15f) return Geometry.offset(carrierCenter, bearingFromCenter, radius + 110f);
        // Otherwise step 45 degrees (70 when nearly lined up) around the circle towards the goal's side.
        float turnToGoal = Geometry.angleDelta(bearingFromCenter, goalBearing);
        float detourStep = turnToGoal >= 0 ? 45f : -45f;
        if (Math.abs(turnToGoal) < 20f) detourStep = turnToGoal >= 0 ? 70f : -70f;
        return Geometry.offset(carrierCenter, bearingFromCenter + detourStep, radius + 125f);
    }

    private boolean clearApproachTo(Vector2f goal) {
        Vector2f start = releasedShip.getLocation();
        float dx = goal.x - start.x, dy = goal.y - start.y;
        float lengthSquared = dx * dx + dy * dy;
        if (lengthSquared <= 0) return true;
        if (target != null && goal == target.getLocation()) {
            float distance = (float)Math.sqrt(lengthSquared);
            float contactRadius = target.getCollisionRadius() + releasedShip.getCollisionRadius() + (cargo ? CARGO_TRIGGER_DISTANCE : 0f);
            float approachFraction = Math.max(0f, 1f - contactRadius / distance);
            dx *= approachFraction;
            dy *= approachFraction;
            lengthSquared = dx * dx + dy * dy;
            if (lengthSquared <= 0) return isClearOfCarrier();
        }
        for (ShipAPI piece : carrierPieces()) {
            Vector2f center = piece.getLocation();
            float fraction = Math.max(0f, Math.min(1f, ((center.x-start.x)*dx + (center.y-start.y)*dy)/lengthSquared));
            float clearance = extent(piece) + extent(releasedShip) + 25f;
            if (Geometry.distance(center, new Vector2f(start.x+fraction*dx, start.y+fraction*dy)) < clearance) return false;
        }
        return true;
    }

    // Cancels any velocity towards a carrier piece that is close or would be close within about 0.35 s.
    private void preventCarrierImpact(float amount) {
        for (ShipAPI piece : carrierPieces()) {
            Vector2f position = releasedShip.getLocation();
            Vector2f pieceCenter = piece.getLocation();
            Vector2f velocity = releasedShip.getVelocity();
            Vector2f pieceVelocity = piece.getVelocity();
            float dx = position.x - pieceCenter.x;
            float dy = position.y - pieceCenter.y;
            float distance = (float) Math.hypot(dx, dy);
            if (distance < .01f) continue;
            float normalX = dx / distance;
            float normalY = dy / distance;
            float relativeVelocityX = velocity.x - pieceVelocity.x;
            float relativeVelocityY = velocity.y - pieceVelocity.y;
            float safeDistance = extent(releasedShip) + extent(piece) + 25f;
            // Negative inwardSpeed means closing in on the piece.
            float inwardSpeed = relativeVelocityX * normalX + relativeVelocityY * normalY;
            float horizon = Math.max(.35f, amount * 2f);
            float predictedDistance = (float) Math.hypot(dx + relativeVelocityX * horizon, dy + relativeVelocityY * horizon);
            if (inwardSpeed < 0 && (distance < safeDistance + 25f || predictedDistance < safeDistance)) {
                velocity.x -= inwardSpeed * normalX;
                velocity.y -= inwardSpeed * normalY;
            }
        }
    }

    // Exact hull contact: compares both ships' collision outlines (bounds), after a cheap distance check.
    private boolean isTouchingHull(ShipAPI enemy) {
        Vector2f position = releasedShip.getLocation();
        if (Geometry.distance(position, enemy.getLocation()) > extent(releasedShip) + extent(enemy) + 12f) return false;
        BoundsAPI ownBounds = releasedShip.getExactBounds();
        BoundsAPI enemyBounds = enemy.getExactBounds();
        if (ownBounds == null || enemyBounds == null) {
            return Geometry.distance(position, enemy.getLocation()) <= releasedShip.getCollisionRadius() + enemy.getCollisionRadius() + 2f;
        }
        // update() moves the outline segments to the ship's current world position and facing.
        ownBounds.update(position, releasedShip.getFacing());
        enemyBounds.update(enemy.getLocation(), enemy.getFacing());
        if (ownBounds.getSegments().isEmpty() || enemyBounds.getSegments().isEmpty()) {
            return Geometry.distance(position, enemy.getLocation()) <= releasedShip.getCollisionRadius() + enemy.getCollisionRadius() + 2f;
        }
        for (BoundsAPI.SegmentAPI ownSegment : ownBounds.getSegments()) {
            for (BoundsAPI.SegmentAPI enemySegment : enemyBounds.getSegments()) {
                if (segmentsTouch(ownSegment, enemySegment)) return true;
            }
        }
        // No edges cross, but one outline may sit entirely inside the other.
        return containsPoint(ownBounds.getSegments(), enemyBounds.getSegments().get(0).getP1())
                || containsPoint(enemyBounds.getSegments(), ownBounds.getSegments().get(0).getP1());
    }

    // True if two line segments cross or come within 6 units of each other at an endpoint.
    private static boolean segmentsTouch(BoundsAPI.SegmentAPI first, BoundsAPI.SegmentAPI second) {
        Vector2f a = first.getP1();
        Vector2f b = first.getP2();
        Vector2f c = second.getP1();
        Vector2f d = second.getP2();
        if (Line2D.linesIntersect(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y)) return true;
        return Line2D.ptSegDistSq(a.x, a.y, b.x, b.y, c.x, c.y) <= CONTACT_TOLERANCE_SQUARED
                || Line2D.ptSegDistSq(a.x, a.y, b.x, b.y, d.x, d.y) <= CONTACT_TOLERANCE_SQUARED
                || Line2D.ptSegDistSq(c.x, c.y, d.x, d.y, a.x, a.y) <= CONTACT_TOLERANCE_SQUARED
                || Line2D.ptSegDistSq(c.x, c.y, d.x, d.y, b.x, b.y) <= CONTACT_TOLERANCE_SQUARED;
    }

    // Point-in-polygon test: a ray from the point crosses the outline an odd number of times if the point is inside.
    private static boolean containsPoint(List<BoundsAPI.SegmentAPI> polygon, Vector2f point) {
        boolean inside = false;
        for (BoundsAPI.SegmentAPI segment : polygon) {
            Vector2f start = segment.getP1();
            Vector2f end = segment.getP2();
            if ((start.y > point.y) != (end.y > point.y)
                    && point.x < (end.x - start.x) * (point.y - start.y) / (end.y - start.y) + start.x) {
                inside = !inside;
            }
        }
        return inside;
    }

    // Rammer: lights the fuse on the first enemy it touches.
    private boolean detectRamContact(CombatEngineAPI engine) {
        for (ShipAPI enemy : engine.getShips()) {
            if (isValidTarget(enemy) && (isTouchingHull(enemy) || isTouchingShield(enemy))) {
                startRamFuse(engine, enemy);
                return true;
            }
        }
        return false;
    }

    // True if any edge of this ship's outline touches the raised part of the enemy's shield circle.
    private boolean isTouchingShield(ShipAPI enemy) {
        ShieldAPI shield = enemy.getShield();
        if (shield == null || !shield.isOn()) return false;
        Vector2f shieldCenter = shield.getLocation();
        float shieldRadius = shield.getRadius();
        if (Geometry.distance(shieldCenter, releasedShip.getLocation()) > shieldRadius + extent(releasedShip) + 8f) return false;
        BoundsAPI bounds = releasedShip.getExactBounds();
        if (bounds == null) return false;
        bounds.update(releasedShip.getLocation(), releasedShip.getFacing());
        for (BoundsAPI.SegmentAPI segment : bounds.getSegments()) {
            Vector2f start = segment.getP1();
            Vector2f end = segment.getP2();
            float dx = end.x - start.x;
            float dy = end.y - start.y;
            float lengthSquared = dx * dx + dy * dy;
            float fraction = lengthSquared > 0
                    ? Math.max(0f, Math.min(1f, ((shieldCenter.x - start.x) * dx + (shieldCenter.y - start.y) * dy) / lengthSquared))
                    : 0f;
            Vector2f closestPoint = new Vector2f(start.x + fraction * dx, start.y + fraction * dy);
            // isWithinArc is checked just inside the shield edge, so a gap in the shield's arc does not count.
            if (Geometry.distance(shieldCenter, closestPoint) <= shieldRadius + 6f
                    && shield.isWithinArc(Geometry.offset(shieldCenter, Geometry.angleTo(shieldCenter, closestPoint), Math.max(1f, shieldRadius - 1f)))) {
                return true;
            }
        }
        return false;
    }

    // Where the blast hits an enemy: its shield if raised towards the blast, else its hull edge facing the blast.
    private static Vector2f damagePoint(ShipAPI enemy, Vector2f blastCenter) {
        ShieldAPI shield = enemy.getShield();
        if (shield != null && shield.isOn()) {
            Vector2f shieldPoint = Geometry.offset(shield.getLocation(), Geometry.angleTo(shield.getLocation(), blastCenter),
                    Math.max(0, shield.getRadius() - 2));
            if (shield.isWithinArc(shieldPoint)) return shieldPoint;
        }
        // Cast a ray from outside the ship towards its centre to find the hull edge, then step 5 units inside.
        Vector2f rayStart = Geometry.offset(enemy.getLocation(), Geometry.angleTo(enemy.getLocation(), blastCenter), enemy.getCollisionRadius() + 100f);
        Vector2f hullPoint = enemy.checkCollisionVsRay(rayStart, enemy.getLocation());
        if (hullPoint != null) return Geometry.offset(hullPoint, Geometry.angleTo(hullPoint, enemy.getLocation()), 5f);
        return new Vector2f(enemy.getLocation());
    }

    // Lights the rammer's short fuse once.
    private void startRamFuse(CombatEngineAPI engine, ShipAPI enemy) {
        if (fuse >= 0) return;
        impactTarget = enemy;
        fuse = RAM_FUSE;
        engine.addFloatingText(releasedShip.getLocation(), "CONTACT - 0.15s", 20, Color.ORANGE, releasedShip, 1, 1);
    }

    // A living enemy ship (not fighter, drone, neutral or phased). Owner is the side: 0 player, 1 enemy, 100 neutral.
    private boolean isValidTarget(ShipAPI candidate) {
        return candidate != null
                && candidate.isAlive()
                && !candidate.isFighter()
                && !candidate.isDrone()
                && candidate.getOwner() != releasedShip.getOwner()
                && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                && !candidate.isPhased();
    }

    // Hull size as a number for comparing, capital = 4 down to frigate = 1.
    private static int sizeRank(ShipAPI ship) {
        ShipAPI.HullSize hullSize = ship.getHullSize();
        if (hullSize == ShipAPI.HullSize.CAPITAL_SHIP) return 4;
        if (hullSize == ShipAPI.HullSize.CRUISER) return 3;
        if (hullSize == ShipAPI.HullSize.DESTROYER) return 2;
        return 1;
    }

    // Rammers pick the biggest ship, transports the biggest cluster, side modules the nearest; ties go to the nearest.
    private ShipAPI chooseTarget(CombatEngineAPI engine) {
        List<ShipAPI> candidates = new ArrayList<>();
        for (ShipAPI candidate : engine.getShips()) {
            if (isValidTarget(candidate)) candidates.add(candidate);
        }
        ShipAPI best = null;
        int bestClusterSize = -1;
        float bestDistance = Float.MAX_VALUE;
        for (ShipAPI candidate : candidates) {
            float distance = Math.max(0, Geometry.distance(releasedShip.getLocation(), candidate.getLocation()) - candidate.getCollisionRadius());
            boolean better;
            if (rammer) {
                better = best == null
                        || sizeRank(candidate) > sizeRank(best)
                        || (sizeRank(candidate) == sizeRank(best)
                        && (candidate.getMaxHitpoints() > best.getMaxHitpoints()
                        || (candidate.getMaxHitpoints() == best.getMaxHitpoints() && distance < bestDistance)));
            } else if (cargo) {
                int clusterSize = clusterSizeNear(candidate, candidates);
                better = best == null || clusterSize > bestClusterSize || (clusterSize == bestClusterSize && distance < bestDistance);
                if (better) bestClusterSize = clusterSize;
            } else {
                better = best == null || distance < bestDistance;
            }
            if (better) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    // Counts enemies within blast range of where this transport would explode next to the candidate.
    private int clusterSizeNear(ShipAPI candidate, List<ShipAPI> candidates) {
        float bearing = Geometry.angleTo(candidate.getLocation(), releasedShip.getLocation());
        Vector2f blastCenter = Geometry.offset(candidate.getLocation(), bearing,
                candidate.getCollisionRadius() + releasedShip.getCollisionRadius() + 180f);
        int clusterSize = 0;
        for (ShipAPI other : candidates) {
            if (Math.max(0, Geometry.distance(blastCenter, other.getLocation()) - other.getCollisionRadius()) <= CARGO_CLUSTER_RADIUS) clusterSize++;
        }
        return clusterSize;
    }

    // Explosion damage to every enemy in range (allies are never hit); weaker when it did not detonate on contact.
    void blast(CombatEngineAPI engine, ShipAPI directHit, boolean contact) {
        if (finished) return;
        finished = true;
        Martyrdom.setReleaseProtection(releasedShip, false);
        Vector2f blastCenter = new Vector2f(releasedShip.getLocation());
        float blastRadius = cargo ? 850 : rammer ? 400 : 275;
        float blastDamage = cargo ? 20000 : rammer ? 12500 : 7500;
        if (!contact) blastDamage *= cargo ? .75f : rammer ? .4f : .6f;
        spawnBlastVisuals(engine, blastCenter, blastRadius);
        engine.playShipExplosionSound(releasedShip);
        for (ShipAPI enemy : new ArrayList<>(engine.getShips())) {
            if (!isValidTarget(enemy)) continue;
            float distance = Math.max(0, Geometry.distance(blastCenter, enemy.getLocation()) - enemy.getCollisionRadius());
            if (enemy != directHit && distance > blastRadius) continue;
            Vector2f hitPoint = damagePoint(enemy, blastCenter);
            // Full damage in the inner 40% of the radius, falling linearly to 35% at the edge.
            float falloff = distance <= blastRadius * .4f ? 1f : 1f - .65f * Math.min(1f, (distance - blastRadius * .4f) / (blastRadius * .6f));
            engine.applyDamage(enemy, hitPoint, blastDamage * falloff, DamageType.HIGH_EXPLOSIVE, 0, false, false, releasedShip);
        }
    }

    // Main fireball, a flash, and fragment explosions with smoke spread around the centre.
    private void spawnBlastVisuals(CombatEngineAPI engine, Vector2f blastCenter, float blastRadius) {
        engine.spawnExplosion(blastCenter, new Vector2f(), new Color(255, 145, 55), blastRadius * 2, cargo ? 1.4f : .9f);
        engine.addHitParticle(blastCenter, new Vector2f(), blastRadius * 1.3f, 1f, .35f, new Color(255, 235, 175));
        int fragmentCount = cargo ? 24 : 12;
        for (int fragment = 0; fragment < fragmentCount; fragment++) {
            // 137.5 degrees (the golden angle) spreads the fragments evenly without lining them up.
            float fragmentAngle = fragment * 137.5f;
            Vector2f fragmentCenter = Geometry.offset(blastCenter, fragmentAngle, blastRadius * (.18f + (fragment % 5) * .10f));
            engine.spawnExplosion(fragmentCenter, Geometry.offset(new Vector2f(), fragmentAngle, 35f), new Color(255, 110 + (fragment % 4) * 25, 40),
                    blastRadius * (cargo ? .55f : .4f), .55f + (fragment % 4) * .18f);
            engine.addSmokeParticle(fragmentCenter, Geometry.offset(new Vector2f(), fragmentAngle, 45f), blastRadius * .3f, .65f, 1.6f,
                    new Color(95, 75, 65, 150));
        }
    }

    // Blasts, then destroys this ship with overwhelming damage that ignores shields.
    private void detonate(CombatEngineAPI engine, ShipAPI directHit, boolean contact) {
        if (finished) return;
        blast(engine, directHit, contact);
        releasedShip.setExplosionScale(.35f);
        releasedShip.setHitpoints(1);
        engine.applyDamage(releasedShip, new Vector2f(releasedShip.getLocation()), 1000000, DamageType.ENERGY, 0, true, false, null);
        if (releasedShip.isAlive()) releasedShip.setHitpoints(0);
    }

    // ShipAIPlugin method; this AI never delays firing, so it does nothing.
    @Override
    public void setDoNotFireDelay(float amount) {
    }

    // Asked to re-evaluate right away: retarget on the next frame.
    @Override
    public void forceCircumstanceEvaluation() {
        retargetTimer = 0;
    }

    // Only used for fighters; never needs a refit.
    @Override
    public boolean needsRefit() {
        return false;
    }

    // Returns the flags object the game expects every ship AI to have.
    @Override
    public ShipwideAIFlags getAIFlags() {
        return flags;
    }

    // No multi-step manoeuvres to cancel.
    @Override
    public void cancelCurrentManeuver() {
    }

    // Default AI settings.
    @Override
    public ShipAIConfig getConfig() {
        return config;
    }
}
