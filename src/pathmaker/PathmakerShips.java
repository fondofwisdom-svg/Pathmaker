package pathmaker;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;

// Shared checks on combat ships (ShipAPI: one ship, module or fighter in combat).
public final class PathmakerShips {
    // Private: static helpers only, never instantiated.
    private PathmakerShips() {
    }

    private static final String DEFAULT_D_SUFFIX = "_default_D";

    // Native D-mod/spec conversion can change the current hull id. Resolve identity
    // without altering the variant, its D-mods, or any damaged stats.
    public static String hullIdentity(ShipHullSpecAPI spec) {
        if (spec == null || spec.getHullId() == null) return "";
        String hullId = spec.getHullId();
        // Starsector's generated D-hull id is based on the original hull id.
        if (hullId.endsWith(DEFAULT_D_SUFFIX)) return withoutDefaultD(hullId);
        if (spec.isDHull()) {
            String parent = spec.getDParentHullId();
            if (parent != null && !parent.isEmpty()) return withoutDefaultD(parent);
            String base = spec.getBaseHullId();
            if (base != null && !base.isEmpty()) return withoutDefaultD(base);
        }
        return hullId;
    }

    private static String withoutDefaultD(String id) {
        while (id.endsWith(DEFAULT_D_SUFFIX)) {
            id = id.substring(0, id.length() - DEFAULT_D_SUFFIX.length());
        }
        return id;
    }

    public static String hullIdentity(ShipAPI ship) {
        return ship == null ? "" : hullIdentity(ship.getHullSpec());
    }

    // True for a Pathmaker core hull, including D-hulls and all loadouts.
    public static boolean isCore(ShipAPI ship) {
        return PathmakerIds.CORE_HULL.equals(hullIdentity(ship));
    }

    // True for one of the five still-attached modules; released ones have a "_released" hull id and don't match.
    public static boolean isDetachableModule(ShipAPI ship) {
        return ship != null && isDetachableHull(ship.getHullSpec());
    }

    public static boolean isDetachableHull(ShipHullSpecAPI spec) {
        String hullId = hullIdentity(spec);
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
