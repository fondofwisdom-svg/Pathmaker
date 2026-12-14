package pathmaker.weapons.prayers;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.FluxTrackerAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

// Prayer missile hit effect (OnHitEffectPlugin, called on each hit), named in pm_prayer_missile.proj.
public class PrayerImpact implements OnHitEffectPlugin {
    private static final Color GOLD = new Color(255, 210, 55, 255);
    private static final Color WHITE = new Color(255, 245, 170, 255);
    private static final float BASE_SHIELD_DAMAGE = 250f;
    private static final float OVERLOAD_DURATION = 3f;
    private static final float ARC_EMP_DAMAGE = 1000f;
    private static final float ARC_MAX_RANGE = 10000f;
    private static final float ARC_THICKNESS = 7f;

    // Missile damage is 0, so this applies everything: shield flux, then an EMP arc on hull hits, broken shields or a lucky roll.
    @Override
    public void onHit(DamagingProjectileAPI projectile, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI) || point == null) return;
        ShipAPI targetShip = (ShipAPI) target;
        ShipAPI sourceShip = projectile.getSource();
        if (!targetShip.isAlive() || targetShip.getOwner() == projectile.getOwner()) return;

        float hardFluxLevelBeforeHit = targetShip.getHardFluxLevel();
        boolean pierceWithArc = !shieldHit;
        if (shieldHit && targetShip.getShield() != null) {
            pierceWithArc = loadShieldAndCheckPierce(targetShip, sourceShip, hardFluxLevelBeforeHit);
        }

        engine.addHitParticle(point, new Vector2f(), 35f, 1f, .2f, GOLD);
        if (pierceWithArc) {
            engine.spawnEmpArcPierceShields(sourceShip, point, targetShip, targetShip, DamageType.ENERGY, 0f,
                    ARC_EMP_DAMAGE, ARC_MAX_RANGE, null, ARC_THICKNESS, GOLD, WHITE);
        }
    }

    // Adds hard flux; overflow overloads and pierces, else pierce chance equals the prior hard flux level.
    private static boolean loadShieldAndCheckPierce(ShipAPI targetShip, ShipAPI sourceShip, float hardFluxLevelBeforeHit) {
        float shieldFlux = shieldFlux(targetShip, sourceShip);
        FluxTrackerAPI fluxTracker = targetShip.getFluxTracker();
        float fluxRoom = Math.max(0, targetShip.getMaxFlux() - targetShip.getCurrFlux());
        fluxTracker.increaseFlux(Math.min(shieldFlux, fluxRoom), true);
        if (shieldFlux > fluxRoom) {
            if (!fluxTracker.isOverloaded()) fluxTracker.beginOverloadWithTotalBaseDuration(OVERLOAD_DURATION);
            targetShip.getShield().toggleOff();
            return true;
        }
        return Math.random() < hardFluxLevelBeforeHit;
    }

    private static float shieldFlux(ShipAPI targetShip, ShipAPI sourceShip) {
        MutableShipStatsAPI targetStats = targetShip.getMutableStats();
        float flux = BASE_SHIELD_DAMAGE
                * targetShip.getShield().getFluxPerPointOfDamage()
                * targetStats.getShieldDamageTakenMult().getModifiedValue()
                * targetStats.getEnergyShieldDamageTakenMult().getModifiedValue()
                * targetStats.getMissileShieldDamageTakenMult().getModifiedValue();
        if (sourceShip != null) flux *= sourceShip.getMutableStats().getDamageToTargetShieldsMult().getModifiedValue();
        return Math.max(0, flux);
    }
}
