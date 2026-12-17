package pathmaker.weapons.answer;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.Random;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;

// Ludd's Answer shell (OnFireEffectPlugin named in pm_ludds_answer_shot.proj): swaps the real projectile for a simulated flight.
public class LuddsAnswer implements OnFireEffectPlugin {
    private static final Color GOLD = new Color(255, 157, 45, 255);
    private static final Color WHITE = new Color(255, 240, 180, 255);
    private static final float FALLBACK_DAMAGE = 5000;
    private static final float FALLBACK_RANGE = 1800;
    private static final float SHELL_SPEED = 450;
    private static final float SHIELD_DAMAGE_MULT = 1.5f;
    private static final float OVERLOAD_DURATION = 5f;
    private static final float TRAIL_INTERVAL = .012f;
    private static final float HULL_PENETRATION_DEPTH = 8;

    public static void enableDiagnostics(CombatEngineAPI engine) {
        engine.getCustomData().put("pm_answer_range_diagnostics", true);
    }

    private static boolean diagnosticsEnabled(CombatEngineAPI engine) {
        return Boolean.TRUE.equals(engine.getCustomData().get("pm_answer_range_diagnostics"));
    }

    // Makes the real projectile harmless, starts a Flight and the barrel recoil.
    @Override
    public void onFire(DamagingProjectileAPI projectile, WeaponAPI weapon, CombatEngineAPI engine) {
        projectile.setCollisionClass(CollisionClass.NONE);
        float damage = projectile.getDamageAmount();
        if (damage <= 0) damage = FALLBACK_DAMAGE;
        engine.addPlugin(new Flight(engine, projectile, weapon, damage, Global.getSettings().getSprite("graphics/weapons/pathmaker/flaming_hammer.png")));
        CannonRecoil.start(engine, weapon);
    }


    // Flux the shield takes: damage x 1.5 times shield efficiency and the target's shield damage-taken stats.
    private static float shieldFlux(ShipAPI target, ShipAPI source, float damage) {
        MutableShipStatsAPI targetStats = target.getMutableStats();
        float flux = damage
                * SHIELD_DAMAGE_MULT
                * target.getShield().getFluxPerPointOfDamage()
                * targetStats.getShieldDamageTakenMult().getModifiedValue()
                * targetStats.getHighExplosiveShieldDamageTakenMult().getModifiedValue()
                * targetStats.getProjectileShieldDamageTakenMult().getModifiedValue();
        if (source != null) flux *= source.getMutableStats().getDamageToTargetShieldsMult().getModifiedValue();
        return Math.max(0, flux);
    }

    // Where the shell's path touches a ship's shield or hull.
    private static class Contact {
        final ShipAPI ship;
        final Vector2f point;
        final boolean onShield;
        final float distanceSquared;

        Contact(ShipAPI ship, Vector2f point, boolean onShield, Vector2f from) {
            this.ship = ship;
            this.point = point;
            this.onShield = onShield;
            distanceSquared = Vector2f.sub(point, from, null).lengthSquared();
        }
    }

    // The simulated shell, an EveryFrameCombatPlugin (runs every frame) added by onFire.
    private static class Flight extends BaseEveryFrameCombatPlugin {
        final CombatEngineAPI engine;
        final DamagingProjectileAPI nativeShot;
        final ShipAPI source;
        final float flightAngle;
        final float maxRange;
        final Vector2f shellVelocity;
        final SpriteAPI hammerSprite;
        Vector2f shellLocation;
        float remainingDamage;
        float distanceTravelled;
        float trailClock;
        boolean finished = false;
        final Set<ShipAPI> breachedShields = Collections.newSetFromMap(new IdentityHashMap<ShipAPI, Boolean>());

        Flight(CombatEngineAPI engine, DamagingProjectileAPI nativeShot, WeaponAPI weapon, float damage, SpriteAPI hammerSprite) {
            this.engine = engine;
            this.nativeShot = nativeShot;
            source = nativeShot.getSource();
            flightAngle = weapon == null ? nativeShot.getFacing() : weapon.getCurrAngle();
            shellLocation = new Vector2f(nativeShot.getLocation());
            remainingDamage = damage;
            maxRange = weapon == null ? FALLBACK_RANGE : weapon.getRange();
            shellVelocity = Geometry.offset(new Vector2f(), flightAngle, SHELL_SPEED);
            this.hammerSprite = hammerSprite;
        }

        @Override
        public void renderInWorldCoords(ViewportAPI viewport) {
            if (finished) return;
            hammerSprite.setNormalBlend();
            hammerSprite.setColor(Color.WHITE);
            hammerSprite.setAlphaMult(1);
            hammerSprite.setSize(30, 65);
            hammerSprite.setAngle(flightAngle - 90);
            hammerSprite.renderAtCenter(shellLocation.x, shellLocation.y);
        }

        // Every frame (amount = seconds): removes the real projectile and moves the shell; errors end the shell.
        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            if (finished) return;
            if (engine.isCombatOver()) {
                finish();
                return;
            }
            if (engine.isPaused() || amount <= 0) return;
            if (engine.isEntityInPlay(nativeShot)) engine.removeEntity(nativeShot);
            try {
                advanceShell(amount);
            } catch (RuntimeException ex) {
                Global.getLogger(LuddsAnswer.class).error("Custom collision error", ex);
                finish();
            }
        }

        // Moves the shell one step, handling the first shield or hull it meets.
        private void advanceShell(float amount) {
            float step = Math.min(SHELL_SPEED * amount, Math.max(0, maxRange - distanceTravelled));
            if (step <= 0) {
                finish();
                return;
            }
            Vector2f nextLocation = Geometry.offset(shellLocation, flightAngle, step);
            Contact contact = findFirstContact(shellLocation, nextLocation);
            while (contact != null) {
                if (!contact.onShield) {
                    hitHull(contact);
                    return;
                }
                if (!hitShield(contact)) return;
                shellLocation = contact.point;
                contact = findFirstContact(shellLocation, nextLocation);
            }
            shellLocation = nextLocation;
            distanceTravelled += step;
            trailClock += amount;
            if (trailClock >= TRAIL_INTERVAL) {
                trailClock = 0;
                spawnTrail(engine, shellLocation, flightAngle, shellVelocity);
            }
            if (distanceTravelled >= maxRange) {
                finish();
            }
        }

        // Adds the damage as hard flux; returns true if the shield broke and the shell flies on, else 20 EMP arcs follow.
        private boolean hitShield(Contact contact) {
            ShipAPI target = contact.ship;
            float fluxDemand = shieldFlux(target, source, remainingDamage);
            float fluxRoom = Math.max(0, target.getMaxFlux() - target.getCurrFlux());
            float excessFraction = fluxDemand > 0 ? Math.max(0, (fluxDemand - fluxRoom) / fluxDemand) : 0;
            target.getFluxTracker().increaseFlux(Math.min(fluxDemand, fluxRoom), true);
            engine.addHitParticle(contact.point, new Vector2f(), 140, 1, .35f, GOLD);
            if (diagnosticsEnabled(engine)) Global.getLogger(LuddsAnswer.class).info("[Pathmaker Answer] shield target=" + target.getId()
                    + " demand=" + fluxDemand + " room=" + fluxRoom + " outcome=" + (fluxDemand > fluxRoom ? "BREACH" : "EMP"));
            if (fluxDemand > fluxRoom) return breakShield(contact, excessFraction);
            spawnEmpArcs(engine, target, source, contact.point);
            finish();
            return false;
        }

        // Overloads the target, keeps the leftover damage share and checks the rest of the step for its hull.
        private boolean breakShield(Contact contact, float excessFraction) {
            ShipAPI target = contact.ship;
            if (!target.getFluxTracker().isOverloaded()) target.getFluxTracker().beginOverloadWithTotalBaseDuration(OVERLOAD_DURATION);
            target.getShield().toggleOff();
            remainingDamage *= excessFraction;
            breachedShields.add(target);
            return true;
        }

        // Nearest shield or hull crossing, excluding only previously breached shields.
        private Contact findFirstContact(Vector2f from, Vector2f to) {
            Contact closest = null;
            for (ShipAPI ship : engine.getShips()) {
                if (ship == source || !ship.isAlive() || ship.isPhased() || ship.isFighter() || ship.isDrone()
                        || ship.getCollisionClass() == CollisionClass.NONE || !engine.isEntityInPlay(ship)) {
                    continue;
                }
                if (source != null && ship.getOwner() == source.getOwner()) continue;
                Vector2f hullPoint = ship.isPointInBounds(from) ? new Vector2f(from) : hullIntersection(ship, from, to);
                Vector2f shieldPoint = !breachedShields.contains(ship) ? shieldIntersection(ship, from, to) : null;
                if (hullPoint != null) {
                    Contact contact = new Contact(ship, hullPoint, false, from);
                    if (closest == null || contact.distanceSquared < closest.distanceSquared) closest = contact;
                }
                if (shieldPoint != null) {
                    Contact contact = new Contact(ship, shieldPoint, true, from);
                    if (closest == null || contact.distanceSquared <= closest.distanceSquared) closest = contact;
                }
            }
            return closest;
        }

        // Deals the remaining damage as HE (strong vs armour) just inside the hit point, then ends the shell.
        private void hitHull(Contact contact) {
            ShipAPI target = contact.ship;
            Vector2f damagePoint = Geometry.offset(contact.point, flightAngle, HULL_PENETRATION_DEPTH);
            if (!target.isPointInBounds(damagePoint)) {
                damagePoint = Geometry.offset(contact.point, Geometry.angleTo(contact.point, target.getLocation()), HULL_PENETRATION_DEPTH);
            }
            if (!target.isPointInBounds(damagePoint)) damagePoint = new Vector2f(target.getLocation());
            float hullBefore = diagnosticsEnabled(engine) ? target.getHitpoints() : 0f;
            float armorBefore = diagnosticsEnabled(engine) ? pathmaker.PathmakerShips.totalArmor(target) : 0f;
            engine.applyDamage(target, damagePoint, remainingDamage, DamageType.HIGH_EXPLOSIVE, 0, true, false, source);
            if (diagnosticsEnabled(engine)) Global.getLogger(LuddsAnswer.class).info("[Pathmaker Answer] hull target=" + target.getId()
                    + " remainingHE=" + remainingDamage + " hullLoss=" + (hullBefore-target.getHitpoints())
                    + " armorLoss=" + (armorBefore-pathmaker.PathmakerShips.totalArmor(target)));
            engine.addHitParticle(contact.point, new Vector2f(), 200, 1, .45f, GOLD);
            finish();
        }

        private void finish() {
            finished = true;
            if (engine.isEntityInPlay(nativeShot)) engine.removeEntity(nativeShot);
            engine.removePlugin(this);
        }
    }

    private static void spawnTrail(CombatEngineAPI engine, Vector2f shellLocation, float flightAngle, Vector2f shellVelocity) {
        Vector2f trailLocation = Geometry.offset(shellLocation, flightAngle + 180, 30);
        Vector2f jetVelocity = Geometry.offset(new Vector2f(shellVelocity), flightAngle + 180, 620);
        engine.addSmoothParticle(trailLocation, jetVelocity, 32, 1f, .32f, new Color(255, 105, 20, 230));
        engine.addHitParticle(trailLocation, jetVelocity, 15, 1f, .20f, WHITE);
        engine.addSmoothParticle(trailLocation, Geometry.offset(jetVelocity, flightAngle + 180, 100), 48, .65f, .40f, GOLD);
    }

    // Active shield contact, including a shell starting inside its protected sector.
    static Vector2f shieldIntersection(ShipAPI ship, Vector2f from, Vector2f to) {
        ShieldAPI shield = ship.getShield();
        if (shield == null || shield.isOff() || ship.getFluxTracker().isOverloadedOrVenting()) return null;
        Vector2f shieldCenter = shield.getLocation();
        float dx = to.x - from.x;
        float dy = to.y - from.y;
        float relativeX = from.x - shieldCenter.x;
        float relativeY = from.y - shieldCenter.y;
        float quadraticA = dx * dx + dy * dy;
        if (quadraticA < .000001f) return null;
        float quadraticB = 2 * (relativeX * dx + relativeY * dy);
        float quadraticC = relativeX * relativeX + relativeY * relativeY - shield.getRadius() * shield.getRadius();
        float discriminant = quadraticB * quadraticB - 4 * quadraticA * quadraticC;
        if (quadraticC <= 0 && shield.isWithinArc(from)) return new Vector2f(from);
        if (discriminant < 0 || quadraticC < 0) return null;
        float entryFraction = (-quadraticB - (float) Math.sqrt(discriminant)) / (2 * quadraticA);
        if (entryFraction < 0 || entryFraction > 1) return null;
        Vector2f entryPoint = new Vector2f(from.x + dx * entryFraction, from.y + dy * entryFraction);
        return shield.isWithinArc(entryPoint) ? entryPoint : null;
    }

    // First crossing of from -> to with any segment of the ship's hull outline.
    static Vector2f hullIntersection(ShipAPI ship, Vector2f from, Vector2f to) {
        BoundsAPI bounds = ship.getExactBounds();
        if (bounds == null) return ship.checkCollisionVsRay(from, to);
        bounds.update(ship.getLocation(), ship.getFacing());
        float dx = to.x - from.x;
        float dy = to.y - from.y;
        float closestFraction = Float.POSITIVE_INFINITY;
        for (BoundsAPI.SegmentAPI segment : bounds.getSegments()) {
            Vector2f segmentStart = segment.getP1();
            Vector2f segmentEnd = segment.getP2();
            float segmentDx = segmentEnd.x - segmentStart.x;
            float segmentDy = segmentEnd.y - segmentStart.y;
            float denominator = dx * segmentDy - dy * segmentDx;
            if (Math.abs(denominator) < .00001f) continue;
            float offsetX = segmentStart.x - from.x;
            float offsetY = segmentStart.y - from.y;
            float rayFraction = (offsetX * segmentDy - offsetY * segmentDx) / denominator;
            float segmentFraction = (offsetX * dy - offsetY * dx) / denominator;
            if (rayFraction >= 0 && rayFraction <= 1 && segmentFraction >= 0 && segmentFraction <= 1 && rayFraction < closestFraction) {
                closestFraction = rayFraction;
            }
        }
        return closestFraction == Float.POSITIVE_INFINITY ? null : new Vector2f(from.x + dx * closestFraction, from.y + dy * closestFraction);
    }

    private static void spawnEmpArcs(CombatEngineAPI engine, ShipAPI target, ShipAPI source, Vector2f point) {
        engine.addPlugin(new EmpArcBarrage(engine, target, source, new Vector2f(point)));
    }

    // EMP arcs (disable weapons and engines) at random components after a shield held; added by spawnEmpArcs.
    private static final class EmpArcBarrage extends BaseEveryFrameCombatPlugin {
        private static final int ARC_COUNT = 20;
        private static final float ARC_INTERVAL = .025f;
        private static final float ARC_EMP_DAMAGE = 100;

        private final CombatEngineAPI engine;
        private final ShipAPI target;
        private final ShipAPI source;
        private final Vector2f arcOrigin;
        private final Random random = new Random();
        private int arcsSpawned = 0;
        private float arcTimer = 0;

        EmpArcBarrage(CombatEngineAPI engine, ShipAPI target, ShipAPI source, Vector2f arcOrigin) {
            this.engine = engine;
            this.target = target;
            this.source = source;
            this.arcOrigin = arcOrigin;
        }

        // Every frame: spawns the arcs that are due, removing itself after the last.
        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            if (engine.isPaused()) return;
            if (!target.isAlive() || !engine.isEntityInPlay(target)) {
                engine.removePlugin(this);
                return;
            }
            arcTimer += amount;
            while (arcTimer >= ARC_INTERVAL && arcsSpawned < ARC_COUNT) {
                arcTimer -= ARC_INTERVAL;
                arcsSpawned++;
                Vector2f destination = randomComponentLocation();
                engine.spawnEmpArcVisual(arcOrigin, target, destination, target, 5f, GOLD, WHITE);
                engine.applyDamage(target, new Vector2f(destination), 0, DamageType.ENERGY, ARC_EMP_DAMAGE, true, false, source);
            }
            if (arcsSpawned >= ARC_COUNT) engine.removePlugin(this);
        }

        private Vector2f randomComponentLocation() {
            List<Vector2f> componentLocations = new ArrayList<>();
            for (WeaponAPI weapon : target.getAllWeapons()) {
                if (!weapon.isDecorative()) componentLocations.add(weapon.getLocation());
            }
            for (ShipEngineControllerAPI.ShipEngineAPI shipEngine : target.getEngineController().getShipEngines()) {
                componentLocations.add(shipEngine.getLocation());
            }
            return componentLocations.isEmpty() ? target.getLocation() : componentLocations.get(random.nextInt(componentLocations.size()));
        }
    }
}
