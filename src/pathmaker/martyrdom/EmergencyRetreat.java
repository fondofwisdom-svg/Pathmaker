package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatFleetManagerAPI;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;

/** Bare core retreats stern-first using the public movement API; hull and mounts stay native. */
final class EmergencyRetreat {
    private static final String MODIFIER_ID = "pm_emergency_retreat";
    private static final String STATUS_ICON = "graphics/ships/pathmaker/pm2_core.png";
    // Allow for the collision envelope and a small boundary-clamp tolerance.
    private static final float EXIT_EDGE_TOLERANCE = 50f;
    private static final float NATIVE_EXIT_MARGIN = 550f;
    private static final float EXHAUST_INTERVAL = 0.035f;
    static final float NOZZLE_FORWARD_OFFSET = 122f;
    static final float[] NOZZLE_LATERAL_OFFSETS = {68f, 53f, 38f, -38f, -53f, -68f};
    private static final float EXHAUST_SPEED = 290f;
    private static final Color EXHAUST_COLOR = new Color(255,159,53,220);
    private static final Color EXHAUST_CORE_COLOR = new Color(255,239,182,255);
    private boolean active;
    private boolean exitAttempted;
    private FleetMemberAPI exitingMember;
    private CombatFleetManagerAPI exitingFleet;
    private float exhaustTimer;
    private float diagnosticTimer;
    private int diagnosticsRemaining = 3;

    void advance(CombatEngineAPI engine, ShipAPI core, float amount) {
        if (!active) {
            applyPropulsion(core.getMutableStats());
            ReversalSystem.showActive(core);
            core.setRetreating(true, true);
            active = true;
            engine.addFloatingText(core.getLocation(), "EMERGENCY PROPULSION", 28, Color.ORANGE, core, 1.5f, 1f);
            Global.getLogger(EmergencyRetreat.class).info("[Pathmaker Retreat] propulsion active; native reverse thrust; max speed="
                    + core.getMutableStats().getMaxSpeed().getModifiedValue() + "; acceleration="
                    + core.getMutableStats().getAcceleration().getModifiedValue());
        }
        if (!core.isRetreating() || !core.isDirectRetreat()) core.setRetreating(true, true);
        CombatFleetManagerAPI fleet = engine.getFleetManager(core.getOwner());
        CombatFleetManagerAPI opposingFleet = engine.getFleetManager(core.getOwner() == 0 ? 1 : 0);
        int exitDirection = exitDirection(core.getOwner(), fleet == null ? null : fleet.getGoal(),
                opposingFleet == null ? null : opposingFleet.getGoal());
        boolean thrusting = steerSternFirst(core, exitDirection);
        if ((exitAttempted || (thrusting && atExitEdge(core, engine.getMapHeight(), exitDirection)))
                && engine.isEntityInPlay(core) && fleet != null && fleet.getDeployedFleetMember(core) != null) {
            if (!exitAttempted) {
                exitAttempted = true;
                exitingMember = core.getFleetMember();
                exitingFleet = fleet;
                Global.getLogger(EmergencyRetreat.class).info("[Pathmaker Retreat] exit boundary reached at " + core.getLocation());
            }
            handOffAtExit(core, engine.getMapHeight(), exitDirection);
        }
        core.setRenderEngines(false);
        if (thrusting) {
            exhaustTimer += amount;
            if (exhaustTimer >= EXHAUST_INTERVAL) {
                exhaustTimer %= EXHAUST_INTERVAL;
                spawnExhaust(engine, core);
            }
            if (Global.getSoundPlayer() != null) Global.getSoundPlayer().playLoop("pm_retreat_thrust", core, .9f, .20f, core.getLocation(), core.getVelocity(), .15f, .25f);
        }
        if (engine.getPlayerShip() == core) engine.maintainStatusForPlayerShip(MODIFIER_ID, STATUS_ICON, "Ludd’s Reversal", "Stern-first retreat", false);
        if (diagnosticsRemaining > 0 && (diagnosticTimer += amount) >= 2f) {
            diagnosticTimer = 0f;
            diagnosticsRemaining--;
            Global.getLogger(EmergencyRetreat.class).info("[Pathmaker Retreat] facing=" + core.getFacing()
                    + "; velocity=" + core.getVelocity() + "; reverse command=" + thrusting + "; rear engines=" + core.isRenderEngines());
        }
    }

    // Match RC10's retreat direction for normal battles and pursuit/escape battles.
    static int exitDirection(int owner, FleetGoal ownGoal, FleetGoal opposingGoal) {
        if (ownGoal == FleetGoal.ESCAPE) return 1;
        if (opposingGoal == FleetGoal.ESCAPE) return -1;
        return owner == 0 ? -1 : 1;
    }

    static boolean atExitEdge(ShipAPI core, float mapHeight, int exitDirection) {
        if (!(mapHeight > 0f) || !core.isAlive() || core.isHulk()) return false;
        if (!core.isRetreating() && !core.isDirectRetreat()) return false;
        return exitDirection * core.getLocation().y >= mapHeight * .5f - core.getCollisionRadius() - EXIT_EDGE_TOLERANCE
                && exitDirection * core.getVelocity().y > 0f;
    }

    // The RC10 fleet manager recognizes retreat only when the center is more than
    // 500 units beyond the correct map edge. Reverse thrust can be clamped at the
    // visible boundary. Hand off there to native exit processing; never delete the
    // ship or alter the fleet roster ourselves. Reassert until the manager polls.
    static void handOffAtExit(ShipAPI core, float mapHeight, int exitDirection) {
        core.setRetreating(true, true);
        float outside = mapHeight * .5f + NATIVE_EXIT_MARGIN;
        if (exitDirection * core.getLocation().y < outside) core.getLocation().y = exitDirection * outside;
    }

    void reportDeparture() {
        if (exitAttempted && exitingFleet != null) {
            Global.getLogger(EmergencyRetreat.class).info("[Pathmaker Retreat] native exit registered="
                    + (exitingMember != null && exitingFleet.getRetreatedCopy().contains(exitingMember)));
        }
    }

    // Keep native retreat state, but override contradictory movement commands.
    static boolean steerSternFirst(ShipAPI core, int exitDirection) {
        float desiredNose = exitDirection < 0 ? 90f : 270f;
        float headingError = Geometry.aimError(core.getFacing(), desiredNose);
        float turnAcceleration = Math.max(1f, core.getMutableStats().getTurnAcceleration().getModifiedValue());
        float angularVelocity = core.getAngularVelocity();
        float brakingAngle = angularVelocity * Math.abs(angularVelocity) / (2f * turnAcceleration);
        float steeringError = headingError - brakingAngle;
        core.blockCommandForOneFrame(ShipCommand.ACCELERATE);
        core.blockCommandForOneFrame(ShipCommand.STRAFE_LEFT);
        core.blockCommandForOneFrame(ShipCommand.STRAFE_RIGHT);
        if (Math.abs(steeringError) > 1f) {
            ShipCommand turn = steeringError > 0 ? ShipCommand.TURN_LEFT : ShipCommand.TURN_RIGHT;
            core.blockCommandForOneFrame(turn == ShipCommand.TURN_LEFT ? ShipCommand.TURN_RIGHT : ShipCommand.TURN_LEFT);
            core.giveCommand(turn, null, 0);
        } else {
            core.blockCommandForOneFrame(ShipCommand.TURN_LEFT);
            core.blockCommandForOneFrame(ShipCommand.TURN_RIGHT);
        }
        boolean aligned = Math.abs(headingError) <= 20f;
        if (aligned) {
            core.blockCommandForOneFrame(ShipCommand.DECELERATE);
            core.giveCommand(ShipCommand.ACCELERATE_BACKWARDS, null, 0);
        } else {
            core.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
            core.giveCommand(ShipCommand.DECELERATE, null, 0);
        }
        return aligned;
    }

    static void applyPropulsion(MutableShipStatsAPI stats) {
        stats.getMaxSpeed().modifyFlat(MODIFIER_ID, 98f);
        stats.getAcceleration().modifyFlat(MODIFIER_ID, 61f);
        stats.getDeceleration().modifyFlat(MODIFIER_ID, 41f);
        stats.getMaxTurnRate().modifyFlat(MODIFIER_ID, 11f);
        stats.getTurnAcceleration().modifyFlat(MODIFIER_ID, 16f);
    }

    private static void spawnExhaust(CombatEngineAPI engine, ShipAPI core) {
        float visibleNoseAngle = core.getFacing();
        for (float lateralOffset : NOZZLE_LATERAL_OFFSETS) {
            Vector2f nozzle = Geometry.offset(Geometry.offset(core.getLocation(), visibleNoseAngle, NOZZLE_FORWARD_OFFSET), visibleNoseAngle + 90f, lateralOffset);
            Vector2f velocity = Geometry.offset(core.getVelocity(), visibleNoseAngle, EXHAUST_SPEED);
            engine.addSmoothParticle(nozzle, velocity, 26f, .85f, .20f, EXHAUST_COLOR);
            engine.addHitParticle(nozzle, velocity, 11f, 1f, .11f, EXHAUST_CORE_COLOR);
        }
    }
}
