package pathmaker.weapons.breath;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.awt.Color;
import java.util.Random;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.PathmakerIds;

// Flame particles and roar sound for Ludd's Breath; an EveryFrameWeaponEffectPlugin runs every
// frame for one weapon, and pm_ludds_breath.wpn names this class in "everyFrameEffect".
public class BreathEffect implements EveryFrameWeaponEffectPlugin {
    private static final float ROAR_WINDOW = .12f;
    private static final float PARTICLE_INTERVAL = .035f;
    private static final float PARTICLE_CHANCE = .28f;
    private static final Color SMOKE_COLOR = new Color(112, 93, 66, 105);

    private final Random random = new Random();
    private float particleClock;

    // Called every frame; amount is the seconds since the last frame. Plays the roar and adds flame puffs.
    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine == null || engine.isPaused() || engine.isCombatOver() || amount <= 0) return;
        // Note: runs every frame and loops over every ship to check for the damage listener.
        BreathDamage.install(engine);
        if (firedRecently(engine, weapon)) {
            Global.getSoundPlayer().playLoop("pm_breath_roar", weapon, .85f, .55f, weapon.getFirePoint(0),
                    weapon.getShip().getVelocity(), .10f, .18f);
        }

        particleClock += amount;
        if (particleClock < PARTICLE_INTERVAL) return;
        particleClock %= PARTICLE_INTERVAL;
        for (DamagingProjectileAPI projectile : engine.getProjectiles()) {
            if (projectile.getWeapon() != weapon
                    || !PathmakerIds.BREATH_PROJECTILE.equals(projectile.getProjectileSpecId())
                    || projectile.didDamage()
                    || projectile.isFading()
                    || random.nextFloat() > PARTICLE_CHANCE) {
                continue;
            }
            spawnPlume(engine, projectile);
        }
    }

    private static boolean firedRecently(CombatEngineAPI engine, WeaponAPI weapon) {
        Object lastFiredTime = weapon.getShip().getCustomData().get(BreathShot.lastFiredKey(weapon));
        return weapon.getShip().isAlive()
                && !weapon.isDisabled()
                && !weapon.isPermanentlyDisabled()
                && lastFiredTime instanceof Number
                && engine.getTotalElapsedTime(false) - ((Number) lastFiredTime).floatValue() < ROAR_WINDOW;
    }

    // Adds one puff of flame and smoke particles (visual only, no collision) at a packet's position.
    private void spawnPlume(CombatEngineAPI engine, DamagingProjectileAPI projectile) {
        float growth = Math.min(1f, projectile.getElapsed());
        Vector2f particleLocation = new Vector2f(projectile.getLocation());
        Vector2f particleVelocity = new Vector2f(projectile.getVelocity());
        particleVelocity.scale(.20f);
        float plumeSize = 36 + 64 * growth;
        float jitter = 5 + 10 * growth;
        particleLocation.translate((random.nextFloat() - .5f) * jitter, (random.nextFloat() - .5f) * jitter);

        engine.addNebulaParticle(particleLocation, particleVelocity, plumeSize, 1.45f, .05f, .45f,
                .22f + random.nextFloat() * .15f, new Color(255, 155 + random.nextInt(75), 35, 155));
        engine.addSmoothParticle(particleLocation, particleVelocity, plumeSize * .75f, .78f,
                .15f + random.nextFloat() * .08f, new Color(255, 224 + random.nextInt(24), 115, 185));
        if (random.nextFloat() < .65f) {
            engine.addNebulaSmokeParticle(particleLocation, particleVelocity, plumeSize * 1.25f, 1.5f, .08f, .5f, .36f, SMOKE_COLOR);
        }
    }
}
