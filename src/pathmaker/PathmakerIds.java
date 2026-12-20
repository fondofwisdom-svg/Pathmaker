package pathmaker;

// Shared ids and numbers used across the mod's code.
public final class PathmakerIds {
    // Hull ids from ship_data.csv: the core, then its detachable modules (rammer, two hunters, two cargo).
    public static final String CORE_HULL = "pm_pathmaker";
    public static final String ASSAULT_HULL = "pm_assault";
    public static final String PORT_HULL = "pm_port";
    public static final String STARBOARD_HULL = "pm_starboard";
    public static final String TRANSPORT_HULL = "pm_transport";
    public static final String STARBOARD_TRANSPORT_HULL = "pm_transport_r";
    // A broken-off module becomes its own ship with this added to its hull id ("pm_port_released").
    public static final String RELEASED_SUFFIX = "_released";

    // Weapon and projectile ids from data/weapons.
    public static final String STARE_WEAPON = "pm_ludds_stare";
    public static final String BREATH_WEAPON = "pm_ludds_breath";
    public static final String PRAYERS_WEAPON = "pm_ludds_prayers";
    public static final String PRAYERS_PROJECTILE = "pm_prayer_missile";
    public static final String ANSWER_WEAPON = "pm_ludds_answer";
    public static final String BREATH_PROJECTILE = "pm_breath_plasma";

    // ship.getOwner() values: which side a combat ship is on (100 is neutral, e.g. derelict hulks).
    public static final int PLAYER_OWNER = 0;
    public static final int ENEMY_OWNER = 1;
    public static final int NEUTRAL_OWNER = 100;

    // Private: constants only, never instantiated.
    private PathmakerIds() {
    }
}
