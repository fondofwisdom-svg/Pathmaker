package pathmaker.martyrdom;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;

/** The retreat controller owns propulsion. The system is its non-manual status display. */
public class ReversalSystem extends BaseShipSystemScript {
    public static final String ID = "pm_ludds_reversal";

    @Override public boolean isUsable(ShipSystemAPI system, ShipAPI ownerShip) {
        return false;
    }

    @Override public String getInfoText(ShipSystemAPI system, ShipAPI ownerShip) {
        return system.isActive() ? "REVERSING" : "RETREAT ORDER ONLY";
    }

    static void showActive(ShipAPI ownerShip) {
        ShipSystemAPI system = ownerShip.getSystem();
        if (system != null && ID.equals(system.getId()) && !system.isActive()) {
            system.forceState(ShipSystemAPI.SystemState.ACTIVE, 9999f);
        }
    }
}
