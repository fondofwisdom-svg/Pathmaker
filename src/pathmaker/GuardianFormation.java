package pathmaker;

import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.FighterWingAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShieldAPI.ShieldType;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;

/**
 * Experimental Ludd's Grace controller. Each custom fighter carries one native
 * 45-degree shield arc. The shield pivot is offset back to the Pathmaker so
 * eight fighters create a single circular defensive envelope.
 */
public class GuardianFormation extends BaseEveryFrameCombatPlugin {
    private static final String WING_ID = "pm_guardian_wing";
    private static final String CONFIGURED = "pm_guardian_configured";
    private static final float ORBIT_RADIUS = 392f;
    private static final float SHIELD_RADIUS = 410f;
    private static final float SHIELD_ARC = 45f;
    private static final float ORBIT_RATE = 10f; // degrees per second
    private static final float FORMATION_RATE = 120f; // degrees per second when redistributing
    private static final Color SHIELD_INNER = new Color(92, 174, 98, 55);
    private static final Color SHIELD_RING = new Color(143, 224, 145, 220);

    private final Map<ShipAPI, Float> angles = new IdentityHashMap<ShipAPI, Float>();
    private final Map<ShipAPI, Float> unfold = new IdentityHashMap<ShipAPI, Float>();
    private static final float UNFOLD_TIME = 0.8f;
    private static final float LAUNCH_TIME = 2.5f;
    private static class Launch {
        float age, angle, radius, delta = Float.NaN;
        Launch(float angle, float radius) { this.angle = angle; this.radius = radius; }
    }
    private final Map<ShipAPI, Launch> launches = new IdentityHashMap<ShipAPI, Launch>();
    private final Set<ShipAPI> liveThisFrame = Collections.newSetFromMap(new IdentityHashMap<ShipAPI, Boolean>());

    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = com.fs.starfarer.api.Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;

        List<ShipAPI> cores = new ArrayList<ShipAPI>();
        for (ShipAPI ship : engine.getShips()) {
            if (ship != null && ship.isAlive() && !ship.isHulk()
                    && "pm_pathmaker".equals(ship.getHullSpec().getHullId())) {
                cores.add(ship);
            }
        }
        if (cores.isEmpty()) {
            angles.clear();
            launches.clear();
            unfold.clear();
            return;
        }

        liveThisFrame.clear();
        for (ShipAPI core : cores) {
            core.setPullBackFighters(false);
            List<ShipAPI> guardians = findGuardians(engine, core);
            if (guardians.isEmpty()) continue;
            Collections.sort(guardians, new Comparator<ShipAPI>() {
                @Override public int compare(ShipAPI a, ShipAPI b) {
                    return a.getId().compareTo(b.getId());
                }
            });

            liveThisFrame.addAll(guardians);

            int count = guardians.size();
            float elapsed = engine.getTotalElapsedTime(false);
            float phase = normalize(core.getFacing() + elapsed * ORBIT_RATE);
            float omega = (float) Math.toRadians(ORBIT_RATE + core.getAngularVelocity());

            for (int i = 0; i < count; i++) {
                ShipAPI guardian = guardians.get(i);
                float target = normalize(phase + i * (360f / count));
                Float current = angles.get(guardian);
                if (current == null) {
                    current = target;
                    Vector2f start = guardian.getLocation();
                    FighterWingAPI w = guardian.getWing();
                    if (w != null && w.getSource() != null && w.getSource().getWeaponSlot() != null) {
                        // Native bay coordinates include a forward launch offset. The scripted
                        // flight instead starts inside the painted hangar opening.
                        start = new Vector2f(w.getSource().getWeaponSlot().computePosition(core));
                        double heading = Math.toRadians(core.getFacing());
                        start.translate(-24f * (float)Math.cos(heading), -24f * (float)Math.sin(heading));
                    }
                    float dx = start.x - core.getLocation().x;
                    float dy = start.y - core.getLocation().y;
                    launches.put(guardian, new Launch(normalize((float)Math.toDegrees(Math.atan2(dy, dx)) - core.getFacing()),
                            (float)Math.sqrt(dx*dx + dy*dy)));
                }
                else current = moveAngle(current, target, FORMATION_RATE * amount);
                angles.put(guardian, current);

                Launch launch = launches.get(guardian);
                boolean joining = launch != null;
                float radius = ORBIT_RADIUS;
                float actual = current;
                if (joining) {
                    launch.age += amount;
                    float t = Math.min(1f, launch.age / LAUNCH_TIME);
                    float eased = t*t*(3f-2f*t);
                    float startAngle = normalize(core.getFacing() + launch.angle);
                    float delta = ((current - startAngle + 540f) % 360f) - 180f;
                    if (!Float.isNaN(launch.delta)) {
                        while (delta - launch.delta > 180f) delta -= 360f;
                        while (delta - launch.delta < -180f) delta += 360f;
                    }
                    launch.delta = delta;
                    actual = normalize(startAngle + delta * eased);
                    radius = launch.radius + (ORBIT_RADIUS-launch.radius)*eased;
                    if (t >= 1f) { launches.remove(guardian); joining = false; }
                }
                double rad = Math.toRadians(actual);
                float cos = (float) Math.cos(rad);
                float sin = (float) Math.sin(rad);
                Vector2f coreLoc = core.getLocation();
                Vector2f coreVel = core.getVelocity();

                guardian.getLocation().set(coreLoc.x + cos * radius,
                                           coreLoc.y + sin * radius);
                guardian.getVelocity().set(coreVel.x - sin * ORBIT_RADIUS * omega,
                                           coreVel.y + cos * ORBIT_RADIUS * omega);
                guardian.setFacing(actual);
                guardian.setAngularVelocity(0f);
                guardian.setCollisionClass(CollisionClass.FIGHTER);
                guardian.setOwner(core.getOwner());
                guardian.setAlly(core.isAlly());
                guardian.setHoldFire(true);

                FighterWingAPI wing = guardian.getWing();
                if (wing != null) wing.stopReturning(guardian);

                // Script-driven movement bypasses normal fighter thrust commands.
                if (!guardian.getEngineController().isFlamedOut() && !guardian.getEngineController().isDisabled()) {
                    com.fs.starfarer.api.Global.getSoundPlayer().playLoop("pm_guardian_thrust", guardian, 1f, joining ? .10f : .045f, guardian.getLocation(), guardian.getVelocity(), .12f, .2f);
                }
                configureGuardianShield(guardian, actual, radius, joining, amount);
            }
        }
        angles.keySet().retainAll(liveThisFrame);
        launches.keySet().retainAll(liveThisFrame);
        unfold.keySet().retainAll(liveThisFrame);
    }

    private List<ShipAPI> findGuardians(CombatEngineAPI engine, ShipAPI core) {
        List<ShipAPI> result = new ArrayList<ShipAPI>();
        for (ShipAPI ship : engine.getShips()) {
            if (ship == null || !ship.isAlive() || ship.isHulk() || !ship.isFighter()) continue;
            FighterWingAPI wing = ship.getWing();
            if (wing == null || !WING_ID.equals(wing.getWingId())) continue;
            if (wing.getSourceShip() != core) continue;
            result.add(ship);
        }
        return result;
    }

    private void configureGuardianShield(ShipAPI guardian, float facing, float radius, boolean joining, float amount) {
        if (!(guardian.getShipAI() instanceof GuardianAI)) {
            guardian.setShipAI(new GuardianAI());
        }
        if (guardian.getShield() == null) {
            guardian.setShield(ShieldType.OMNI, SHIELD_ARC, SHIELD_RADIUS, 0.6f);
        }
        ShieldAPI shield = guardian.getShield();
        if (shield == null) return;

        if (!Boolean.TRUE.equals(guardian.getCustomData().get(CONFIGURED))) {
            shield.setType(ShieldType.OMNI);
            shield.setArc(SHIELD_ARC);
            shield.setActiveArc(0f);
            shield.setRadius(SHIELD_RADIUS);
            shield.setInnerColor(SHIELD_INNER);
            shield.setRingColor(SHIELD_RING);
            guardian.getCustomData().put(CONFIGURED, Boolean.TRUE);
        }

        // The fighter faces radially outward, so a local -X offset places its
        // shield center at the Pathmaker's center. The 45-degree arc then
        // occupies the fighter's own quadrant of the common shield ring.
        shield.setCenter(-radius, 0f);
        shield.forceFacing(facing);
        if (joining || guardian.getFluxTracker().isOverloadedOrVenting()) {
            if (shield.isOn()) shield.toggleOff();
            shield.setActiveArc(0f);
            unfold.remove(guardian);
            return;
        }
        if (!shield.isOn()) {
            shield.toggleOn();
            shield.setActiveArc(0f);
            unfold.put(guardian, 0f);
        }
        Float age = unfold.get(guardian);
        float t = Math.min(UNFOLD_TIME, (age == null ? 0f : age) + amount);
        unfold.put(guardian, t);
        // Native shield collision and rendering share the same growing active arc.
        shield.setActiveArc(SHIELD_ARC * t / UNFOLD_TIME);

    }

    private static float normalize(float angle) {
        angle %= 360f;
        if (angle < 0f) angle += 360f;
        return angle;
    }

    private static float moveAngle(float from, float to, float maxStep) {
        float delta = ((to - from + 540f) % 360f) - 180f;
        if (delta > maxStep) delta = maxStep;
        if (delta < -maxStep) delta = -maxStep;
        return normalize(from + delta);
    }

    /** Prevents ordinary fighter AI from sending the shield bearers on attack runs. */
    public static class GuardianAI implements ShipAIPlugin {
        private final ShipwideAIFlags flags = new ShipwideAIFlags();
        private final ShipAIConfig config = new ShipAIConfig();
        @Override public void setDoNotFireDelay(float delay) { }
        @Override public void forceCircumstanceEvaluation() { }
        @Override public void advance(float amount) { }
        @Override public boolean needsRefit() { return false; }
        @Override public ShipwideAIFlags getAIFlags() { return flags; }
        @Override public void cancelCurrentManeuver() { }
        @Override public ShipAIConfig getConfig() { return config; }
    }
}
