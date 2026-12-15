package pathmaker.guardians;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.FighterWingAPI;
import com.fs.starfarer.api.combat.ShieldAPI.ShieldType;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.PathmakerIds;

// Combat plugin that holds Guardian fighters in a shield ring around each Pathmaker.
// Installed once per battle by the core hullmod, in campaign and missions alike.
public class GuardianFormation extends BaseEveryFrameCombatPlugin {
    private static final String CONTROLLER_KEY = "pm_guardian_formation_controller";

    public static void install(CombatEngineAPI engine) {
        if (engine == null || engine.getCustomData().containsKey(CONTROLLER_KEY)) return;
        GuardianFormation formation = new GuardianFormation();
        engine.getCustomData().put(CONTROLLER_KEY, formation);
        engine.addPlugin(formation);
    }

    private static final String WING_ID = "pm_guardian_wing";
    // Key in the ship's custom data (a per-ship map mods can store values in) marking a shield already set up.
    private static final String CONFIGURED_KEY = "pm_guardian_configured";
    private static final float ORBIT_RADIUS = 392f;
    private static final float SHIELD_RADIUS = 410f;
    private static final float SHIELD_ARC = 45f;
    private static final float ORBIT_DEGREES_PER_SECOND = 10f;
    private static final float REDISTRIBUTE_DEGREES_PER_SECOND = 45f;
    private static final float MIN_REDISTRIBUTE_TIME = 1.2f;
    private static final float UNFOLD_TIME = 0.8f;
    private static final float LAUNCH_TIME = 2.5f;
    // How far aft of the launch slot the scripted launch starts (the painted bay centre).
    private static final float HANGAR_DEPTH = 24f;
    private static final Color SHIELD_INNER = new Color(92, 174, 98, 55);
    private static final Color SHIELD_RING = new Color(143, 224, 145, 220);

    // Per-guardian state: current angle around the core, shield unfold time, launch in progress.
    private final Map<ShipAPI, OrbitSlot> formationAngles = new IdentityHashMap<>();
    private final Map<ShipAPI, Float> unfoldTimes = new IdentityHashMap<>();
    private final Map<ShipAPI, Launch> launches = new IdentityHashMap<>();
    private final Set<ShipAPI> liveThisFrame = Collections.newSetFromMap(new IdentityHashMap<>());

    // One guardian's flight from its bay out to the orbit: start point (relative to the core) and time so far.
    private static class Launch {
        float age;
        final float relativeAngle;
        final float startRadius;
        float lastSweep = Float.NaN;

        // Stores the start angle (relative to the core's facing) and start distance from the core.
        Launch(float relativeAngle, float startRadius) {
            this.relativeAngle = relativeAngle;
            this.startRadius = startRadius;
        }
    }

    // Each unpaused frame (amount = seconds since last frame): place every core's guardians, then forget dead ones.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;

        List<ShipAPI> cores = findCores(engine);
        if (cores.isEmpty()) {
            formationAngles.clear();
            launches.clear();
            unfoldTimes.clear();
            return;
        }

        liveThisFrame.clear();
        for (ShipAPI core : cores) {
            // Keep native fighter commands in Regroup; our controller independently maintains orbit.
            core.setPullBackFighters(true);
            List<ShipAPI> guardians = findGuardians(engine, core);
            if (guardians.isEmpty()) continue;
            // Stable order, so each guardian keeps its slot from frame to frame.
            guardians.sort(Comparator.comparing(ShipAPI::getId));
            liveThisFrame.addAll(guardians);
            positionGuardians(engine, core, guardians, amount);
        }
        // Drop state for guardians that died or left this frame.
        formationAngles.keySet().retainAll(liveThisFrame);
        launches.keySet().retainAll(liveThisFrame);
        unfoldTimes.keySet().retainAll(liveThisFrame);
    }

    // All living Pathmaker cores on the battlefield, either side.
    private static List<ShipAPI> findCores(CombatEngineAPI engine) {
        List<ShipAPI> cores = new ArrayList<>();
        for (ShipAPI ship : engine.getShips()) {
            if (ship != null && ship.isAlive() && !ship.isHulk() && PathmakerIds.CORE_HULL.equals(ship.getHullSpec().getHullId())) {
                cores.add(ship);
            }
        }
        return cores;
    }

    // Living guardian fighters launched by this core (wing id matches and the wing's source ship is the core).
    private static List<ShipAPI> findGuardians(CombatEngineAPI engine, ShipAPI core) {
        List<ShipAPI> guardians = new ArrayList<>();
        for (ShipAPI ship : engine.getShips()) {
            if (ship == null || !ship.isAlive() || ship.isHulk() || !ship.isFighter()) continue;
            FighterWingAPI wing = ship.getWing();
            if (wing == null || !WING_ID.equals(wing.getWingId())) continue;
            if (wing.getSourceShip() != core) continue;
            guardians.add(ship);
        }
        return guardians;
    }

    // Spaces one core's guardians evenly on a slowly turning ring, flies new ones out from the bay, and updates their shields and sound.
    private void positionGuardians(CombatEngineAPI engine, ShipAPI core, List<ShipAPI> guardians, float amount) {
        int guardianCount = guardians.size();
        // false = don't count paused time.
        float elapsed = engine.getTotalElapsedTime(false);
        // The ring turns with the core's facing plus a slow constant orbit.
        float orbitPhase = normalize(core.getFacing() + elapsed * ORBIT_DEGREES_PER_SECOND);
        float orbitAngularSpeed = (float) Math.toRadians(ORBIT_DEGREES_PER_SECOND + core.getAngularVelocity());

        for (int slot = 0; slot < guardianCount; slot++) {
            ShipAPI guardian = guardians.get(slot);
            float slotAngle = slot * (360f / guardianCount);
            OrbitSlot formation = formationAngles.get(guardian);
            // The slot is relative to the rotating ring, so the regular orbit never slows down.
            if (formation == null) {
                formation = new OrbitSlot(slotAngle);
                formationAngles.put(guardian, formation);
                launches.put(guardian, launchFromHangar(core, guardian));
            }
            float formationAngle = normalize(orbitPhase + formation.advance(slotAngle, amount));

            Launch launch = launches.get(guardian);
            boolean joining = launch != null;
            float radius = ORBIT_RADIUS;
            float angle = formationAngle;
            if (joining) {
                launch.age += amount;
                float progress = Math.min(1f, launch.age / LAUNCH_TIME);
                // Smoothstep: 0 to 1 that starts and ends slowly.
                float eased = progress * progress * (3f - 2f * progress);
                float startAngle = normalize(core.getFacing() + launch.relativeAngle);
                float sweep = ((formationAngle - startAngle + 540f) % 360f) - 180f;
                // Keep the sweep continuous with last frame so it can't flip between turning left and right near 180.
                if (!Float.isNaN(launch.lastSweep)) {
                    while (sweep - launch.lastSweep > 180f) sweep -= 360f;
                    while (sweep - launch.lastSweep < -180f) sweep += 360f;
                }
                launch.lastSweep = sweep;
                angle = normalize(startAngle + sweep * eased);
                radius = launch.startRadius + (ORBIT_RADIUS - launch.startRadius) * eased;
                if (progress >= 1f) {
                    launches.remove(guardian);
                    joining = false;
                }
            }

            placeGuardian(core, guardian, angle, radius, orbitAngularSpeed);
            // playLoop must be called every frame to keep a looping sound going; louder while launching.
            if (!guardian.getEngineController().isFlamedOut() && !guardian.getEngineController().isDisabled()) {
                Global.getSoundPlayer().playLoop("pm_guardian_thrust", guardian, 1f, joining ? .10f : .045f,
                        guardian.getLocation(), guardian.getVelocity(), .12f, .2f);
            }
            configureGuardianShield(guardian, angle, radius, joining, amount);
        }
    }

    // Works out where a new guardian's launch starts: its bay (launch slot moved aft), or its current spot if the bay is unknown.
    private static Launch launchFromHangar(ShipAPI core, ShipAPI guardian) {
        Vector2f start = guardian.getLocation();
        FighterWingAPI wing = guardian.getWing();
        if (wing != null && wing.getSource() != null && wing.getSource().getWeaponSlot() != null) {
            start = new Vector2f(wing.getSource().getWeaponSlot().computePosition(core));
            double heading = Math.toRadians(core.getFacing());
            start.translate(-HANGAR_DEPTH * (float) Math.cos(heading), -HANGAR_DEPTH * (float) Math.sin(heading));
        }
        // Store the start as angle relative to the core's facing plus distance, so it follows the core as it turns.
        float dx = start.x - core.getLocation().x;
        float dy = start.y - core.getLocation().y;
        return new Launch(normalize((float) Math.toDegrees(Math.atan2(dy, dx)) - core.getFacing()), (float) Math.sqrt(dx * dx + dy * dy));
    }

    // Sets the guardian's position, velocity and facing directly (facing outwards from the core) and keeps it unarmed, on the core's side and out of ship collisions.
    private static void placeGuardian(ShipAPI core, ShipAPI guardian, float angle, float radius, float orbitAngularSpeed) {
        double angleRadians = Math.toRadians(angle);
        float cos = (float) Math.cos(angleRadians);
        float sin = (float) Math.sin(angleRadians);
        Vector2f coreLocation = core.getLocation();
        Vector2f coreVelocity = core.getVelocity();
        guardian.getLocation().set(coreLocation.x + cos * radius, coreLocation.y + sin * radius);
        // Core's velocity plus the sideways speed of circling; mainly so the game sees a matching velocity, since position is set each frame anyway.
        guardian.getVelocity().set(coreVelocity.x - sin * ORBIT_RADIUS * orbitAngularSpeed,
                coreVelocity.y + cos * ORBIT_RADIUS * orbitAngularSpeed);
        guardian.setFacing(angle);
        guardian.setAngularVelocity(0f);
        guardian.setCollisionClass(CollisionClass.FIGHTER);
        guardian.setOwner(core.getOwner());
        guardian.setAlly(core.isAlly());
        guardian.setHoldFire(true);
        // Cancel any "return to carrier" order so the guardian stays out.
        FighterWingAPI wing = guardian.getWing();
        if (wing != null) wing.stopReturning(guardian);
    }

    // Gives the guardian an idle AI and a shield arc centred on the core; the shield is off while launching or overloaded and unfolds over UNFOLD_TIME when it comes back.
    private void configureGuardianShield(ShipAPI guardian, float facing, float radius, boolean joining, float amount) {
        if (!(guardian.getShipAI() instanceof GuardianAI)) guardian.setShipAI(new GuardianAI());
        if (guardian.getShield() == null) guardian.setShield(ShieldType.OMNI, 0.6f, 0.75f, SHIELD_ARC);
        ShieldAPI shield = guardian.getShield();
        if (shield == null) return;

        // One-time shield setup per guardian.
        if (!Boolean.TRUE.equals(guardian.getCustomData().get(CONFIGURED_KEY))) {
            shield.setType(ShieldType.OMNI);
            shield.setArc(SHIELD_ARC);
            shield.setActiveArc(0f);
            shield.setRadius(SHIELD_RADIUS);
            shield.setInnerColor(SHIELD_INNER);
            shield.setRingColor(SHIELD_RING);
            guardian.getCustomData().put(CONFIGURED_KEY, Boolean.TRUE);
        }

        // Shield centre is in the guardian's own coordinates (x = forward); -radius puts it back at the core's centre.
        shield.setCenter(-radius, 0f);
        shield.forceFacing(facing);
        if (joining || guardian.getFluxTracker().isOverloadedOrVenting()) {
            if (shield.isOn()) shield.toggleOff();
            shield.setActiveArc(0f);
            unfoldTimes.remove(guardian);
            return;
        }
        if (!shield.isOn()) {
            shield.toggleOn();
            shield.setActiveArc(0f);
            unfoldTimes.put(guardian, 0f);
        }
        Float unfoldTime = unfoldTimes.get(guardian);
        float unfolded = Math.min(UNFOLD_TIME, (unfoldTime == null ? 0f : unfoldTime) + amount);
        unfoldTimes.put(guardian, unfolded);
        shield.setActiveArc(SHIELD_ARC * unfolded / UNFOLD_TIME);
    }

    // Wraps an angle into 0..360, e.g. -30 becomes 330.
    private static float normalize(float angle) {
        angle %= 360f;
        if (angle < 0f) angle += 360f;
        return angle;
    }

    // Smoothstep redistribution begins and ends at rest relative to the rotating ring.
    // Its peak correction rate is bounded independently of the normal orbit speed.
    static final class OrbitSlot {
        private float angle, start, target, sweep, age, duration;

        OrbitSlot(float initialAngle) {
            angle = target = normalize(initialAngle);
        }

        float advance(float requestedAngle, float amount) {
            requestedAngle = normalize(requestedAngle);
            if (Float.compare(requestedAngle, target) != 0) {
                start = angle;
                target = requestedAngle;
                sweep = ((target - start + 540f) % 360f) - 180f;
                duration = Math.max(MIN_REDISTRIBUTE_TIME,
                        1.5f * Math.abs(sweep) / REDISTRIBUTE_DEGREES_PER_SECOND);
                age = 0f;
            }
            if (age >= duration) return angle = target;
            age = Math.min(duration, age + Math.max(0f, amount));
            float progress = age / duration;
            float eased = progress * progress * (3f - 2f * progress);
            return angle = normalize(start + sweep * eased);
        }
    }

    // Do-nothing ship AI given to guardians so the normal fighter AI doesn't fight the formation code.
    public static class GuardianAI implements ShipAIPlugin {
        private final ShipwideAIFlags flags = new ShipwideAIFlags();
        private final ShipAIConfig config = new ShipAIConfig();

        // Required by ShipAIPlugin; ignored.
        @Override
        public void setDoNotFireDelay(float delay) {
        }

        // Required by ShipAIPlugin; ignored.
        @Override
        public void forceCircumstanceEvaluation() {
        }

        // Called every frame by the engine; does nothing, since GuardianFormation moves the guardian.
        @Override
        public void advance(float amount) {
        }

        // Never asks to fly back to the carrier for rearming.
        @Override
        public boolean needsRefit() {
            return false;
        }

        // Empty flag set other code may read or write.
        @Override
        public ShipwideAIFlags getAIFlags() {
            return flags;
        }

        // Required by ShipAIPlugin; ignored.
        @Override
        public void cancelCurrentManeuver() {
        }

        // Default AI settings, returned because the interface requires them.
        @Override
        public ShipAIConfig getConfig() {
            return config;
        }
    }
}
