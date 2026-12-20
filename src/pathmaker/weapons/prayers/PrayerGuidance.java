package pathmaker.weapons.prayers;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.GuidedMissileAI;
import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;

// Missile AI (MissileAIPlugin) steering one Prayer missile; PrayerLauncher attaches one to each missile it launches.
public class PrayerGuidance implements MissileAIPlugin, GuidedMissileAI {
    private static final float EJECTION_TIME = .65f;
    private static final float TRAIL_INTERVAL = .035f;
    private static final float RETARGET_INTERVAL = .3f;
    private static final float RETARGET_RANGE = 5000;
    private static final float MAX_LEAD_TIME = 2f;
    private static final float TURN_GAIN = 5;
    private static final float AIM_TOLERANCE = 1f;
    private static final Color TRAIL_COLOR = new Color(255, 205, 65, 105);

    private final MissileAPI missile;
    private ShipAPI target;
    private float flightTime;
    private float retargetCooldown;
    private float trailCooldown;

    public PrayerGuidance(MissileAPI missile, ShipAPI target) {
        this.missile = missile;
        this.target = target;
    }

    @Override
    public CombatEntityAPI getTarget() {
        return target;
    }

    // GuidedMissileAI hook the game uses to redirect missiles; non-ships are ignored.
    // Note: flares are missiles, so they can't distract these missiles.
    @Override
    public void setTarget(CombatEntityAPI newTarget) {
        if (newTarget instanceof ShipAPI) {
            ShipAPI ship = (ShipAPI) newTarget;
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine != null && PrayerLauncher.isValidTarget(engine, missile.getOwner(), ship)) {
                target = ship;
            }
        }
    }

    // Every frame (amount = seconds): thrust, fly straight while ejecting, then retarget if needed and steer at the lead point.
    @Override
    public void advance(float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || amount <= 0 || missile.isFizzling() || missile.isFading()) return;
        flightTime += amount;
        emitTrail(engine, amount);
        missile.giveCommand(ShipCommand.ACCELERATE);
        if (flightTime < EJECTION_TIME) return;

        retargetCooldown -= amount;
        if (!PrayerLauncher.isValidTarget(engine, missile.getOwner(), target) && retargetCooldown <= 0) {
            target = PrayerLauncher.findNearestTarget(engine, missile.getOwner(), missile.getLocation(), RETARGET_RANGE);
            retargetCooldown = RETARGET_INTERVAL;
        }
        if (!PrayerLauncher.isValidTarget(engine, missile.getOwner(), target)) return;
        steerTowards(leadAngle(), amount);
    }

    private void emitTrail(CombatEngineAPI engine, float amount) {
        trailCooldown -= amount;
        if (trailCooldown > 0) return;
        engine.addSmoothParticle(new Vector2f(missile.getLocation()), new Vector2f(missile.getVelocity()), 22f, .42f, .075f, TRAIL_COLOR);
        trailCooldown = TRAIL_INTERVAL;
    }

    // Angle in degrees to where the target will be after the missile's travel time (capped at MAX_LEAD_TIME).
    private float leadAngle() {
        Vector2f targetLocation = target.getLocation();
        Vector2f targetVelocity = target.getVelocity();
        Vector2f missileLocation = missile.getLocation();
        float dx = targetLocation.x - missileLocation.x;
        float dy = targetLocation.y - missileLocation.y;
        float leadTime = Math.min(MAX_LEAD_TIME, (float) Math.sqrt(dx * dx + dy * dy) / Math.max(1, missile.getMaxSpeed()));
        return (float) Math.toDegrees(Math.atan2(dy + targetVelocity.y * leadTime, dx + targetVelocity.x * leadTime));
    }

    // Ask the native missile engine to turn; compensate for its current angular momentum.
    // Native steering respects the projectile engine specification instead of writing spin directly.
    private void steerTowards(float desiredFacing, float amount) {
        float facingError = Geometry.aimError(missile.getFacing(), desiredFacing);
        float turnRate = missile.getMaxTurnRate();
        float turnAcceleration = missile.getTurnAcceleration();
        if (turnRate <= 0 || turnAcceleration <= 0) return;
        float desiredTurnRate = Math.abs(facingError) <= AIM_TOLERANCE ? 0f
                : Geometry.clamp(facingError * TURN_GAIN, turnRate);
        float rateError = desiredTurnRate - missile.getAngularVelocity();
        // Half a frame's acceleration is a small deadband to avoid alternating turn commands.
        float tolerance = Math.max(.1f, turnAcceleration * amount * .5f);
        if (rateError > tolerance) missile.giveCommand(ShipCommand.TURN_LEFT);
        else if (rateError < -tolerance) missile.giveCommand(ShipCommand.TURN_RIGHT);
    }
}
