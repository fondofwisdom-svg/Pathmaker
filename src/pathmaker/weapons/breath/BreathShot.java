package pathmaker.weapons.breath;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.util.Random;
import org.lwjgl.util.vector.Vector2f;

// Splits each Ludd's Breath shot into a fan of packets; an OnFireEffectPlugin runs once per
// fired projectile, and pm_breath_plasma.proj names this class in "onFireEffect".
public final class BreathShot implements OnFireEffectPlugin {
    private static final float[] LANE_ANGLE_OFFSETS = {-9f, -6f, -3f, 3f, 6f, 9f};
    static final float[] RELIABLE_AIM_LANES = {0f, -3f, 3f, -6f, 6f};
    private static final float PACKETS_PER_SHOT = 6f;
    private static final float LANE_ANGLE_JITTER = 2f;
    private static final Random RANDOM = new Random();
    private static boolean spawningPackets;

    static String lastFiredKey(WeaponAPI weapon) {
        return "pm_breath_fired_" + weapon.getSlot().getId();
    }

    // Called when a packet is fired: records the time, shrinks the shot to one packet's damage
    // and spawns the other lanes.
    @Override
    public void onFire(DamagingProjectileAPI projectile, WeaponAPI weapon, CombatEngineAPI engine) {
        if (spawningPackets || weapon == null) return;
        BreathDamage.install(engine);
        weapon.getShip().setCustomData(lastFiredKey(weapon), engine.getTotalElapsedTime(false));

        float packetDamage = projectile.getDamageAmount() / PACKETS_PER_SHOT;
        makePacket(projectile, packetDamage);
        Vector2f spawnLocation = new Vector2f(projectile.getLocation());
        // Note: one outer lane is dropped at random each volley (1 original + 5 lanes = 6 packets).
        int skippedOuterLane = RANDOM.nextBoolean() ? 0 : LANE_ANGLE_OFFSETS.length - 1;

        spawningPackets = true;
        try {
            for (int lane = 0; lane < LANE_ANGLE_OFFSETS.length; lane++) {
                if (lane == skippedOuterLane) continue;
                float angle = weapon.getCurrAngle() + LANE_ANGLE_OFFSETS[lane] + (RANDOM.nextFloat() - .5f) * LANE_ANGLE_JITTER;
                CombatEntityAPI spawned = engine.spawnProjectile(weapon.getShip(), weapon, weapon.getId(), spawnLocation, angle,
                        new Vector2f(weapon.getShip().getVelocity()));
                if (spawned instanceof DamagingProjectileAPI) makePacket((DamagingProjectileAPI) spawned, packetDamage);
            }
        } finally {
            spawningPackets = false;
        }
    }

    // Sets each packet's damage and explicitly forces hard flux on shields.
    private static void makePacket(DamagingProjectileAPI projectile, float packetDamage) {
        projectile.setDamageAmount(packetDamage);
        projectile.getDamage().setSoftFlux(false);
        projectile.getDamage().setForceHardFlux(true);
    }
}
