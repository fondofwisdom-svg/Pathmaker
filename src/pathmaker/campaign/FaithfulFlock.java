package pathmaker.campaign;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.ShipAPI;

/** Visible built-in marker; fleet-wide recruitment is handled by FlockRecruitment. */
public class FaithfulFlock extends BaseHullMod {
    @Override
    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    @Override
    public String getUnapplicableReason(ShipAPI ship) { return "Exclusive to the Pathmaker core"; }
}
