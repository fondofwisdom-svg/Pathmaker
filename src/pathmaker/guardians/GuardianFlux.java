package pathmaker.guardians;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

/** Guardians use their normal dissipation budget even while their shields remain raised. */
public final class GuardianFlux extends BaseHullMod {
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        if (hullSize == HullSize.FIGHTER) {
            stats.getHardFluxDissipationFraction().modifyFlat(id, 1f);
        }
    }
}
