package pathmaker;

import com.fs.starfarer.api.combat.ShipAPI;

// Shared checks on combat ships (ShipAPI: one ship, module or fighter in combat).
public final class PathmakerShips {
    // Private: static helpers only, never instantiated.
    private PathmakerShips() {
    }

    // True for a Pathmaker core hull, whatever its variant (loadout).
    public static boolean isCore(ShipAPI ship) {
        return PathmakerIds.CORE_HULL.equals(ship.getHullSpec().getHullId());
    }

    // True for one of the five still-attached modules; released ones have a "_released" hull id and don't match.
    public static boolean isDetachableModule(ShipAPI ship) {
        String hullId = ship.getHullSpec().getHullId();
        return hullId.equals(PathmakerIds.ASSAULT_HULL)
                || hullId.equals(PathmakerIds.PORT_HULL)
                || hullId.equals(PathmakerIds.STARBOARD_HULL)
                || hullId.equals(PathmakerIds.TRANSPORT_HULL)
                || hullId.equals(PathmakerIds.STARBOARD_TRANSPORT_HULL);
    }

    // Total armor left, summed over the ship's armor grid (armor is stored per cell across the sprite).
    public static float totalArmor(ShipAPI ship) {
        float total = 0;
        for (float[] column : ship.getArmorGrid().getGrid()) {
            for (float cellArmor : column) total += cellArmor;
        }
        return total;
    }
}
