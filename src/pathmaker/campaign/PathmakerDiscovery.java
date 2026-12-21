package pathmaker.campaign;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.PerShipData;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.ShipCondition;
import com.fs.starfarer.api.util.Misc;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;
import java.util.*;

/** Creates a single persistent vanilla recovery wreck after the sector has generated. */
public final class PathmakerDiscovery {
    private PathmakerDiscovery() {}
    public static final String STATE = "pathmaker.discovery.v1";
    public static final String WRECK_TAG = "pm_unique_discovery_wreck";
    public static final String VARIANT = "pm_pathmaker_Standard";
    public static final String CUSTOM_START = "custom_start";
    public static final String ALREADY_PRESENT = "already_present";
    public static final String PLACED = "placed";

    public static void markCustomStart(SectorAPI sector) {
        sector.getPersistentData().put(STATE, CUSTOM_START);
    }

    /** Never reroll a placed, salvaged, abandoned or otherwise removed wreck. */
    public static boolean shouldPlace(Map<String, Object> data) {
        return !data.containsKey(STATE);
    }

    public static boolean eligibleSystem(StarSystemAPI system) {
        return system != null && !system.hasTag(Tags.THEME_CORE)
            && !system.hasTag(Tags.THEME_CORE_POPULATED)
            && !system.hasTag(Tags.THEME_CORE_UNPOPULATED)
            && !system.hasTag(Tags.THEME_HIDDEN)
            && !system.hasTag(Tags.SYSTEM_CUT_OFF_FROM_HYPER)
            && !system.hasTag(Tags.STAR_HIDDEN_ON_MAP)
            && system.getHyperspaceAnchor() != null
            && !system.hasPulsar() && !system.hasBlackHole();
    }

    public static boolean eligiblePlanet(PlanetAPI planet) {
        return planet != null && !planet.isStar() && !planet.isMoon()
            && !planet.isGasGiant() && !planet.isExpired() && !populated(planet.getMarket());
    }

    private static boolean populated(MarketAPI market) {
        return market != null && !market.isPlanetConditionMarketOnly() && market.getSize() > 0;
    }

    /** Uniform choice among reachable, non-core, uninhabited-system planets. */
    public static PlanetAPI choosePlanet(List<StarSystemAPI> systems,
            Set<LocationAPI> occupied, Random random) {
        List<PlanetAPI> candidates = new ArrayList<>();
        for (StarSystemAPI system : systems) {
            if (!eligibleSystem(system) || occupied.contains(system)) continue;
            for (PlanetAPI planet : system.getPlanets()) {
                if (eligiblePlanet(planet)) candidates.add(planet);
            }
        }
        // Sort by stable ID so a campaign seed does not depend on collection iteration order.
        candidates.sort(Comparator.comparing(PlanetAPI::getId));
        return candidates.isEmpty() ? null : candidates.get(random.nextInt(candidates.size()));
    }

    private static boolean containsCore(FleetDataAPI data) {
        if (data == null) return false;
        for (FleetMemberAPI member : data.getMembersListCopy()) {
            if (PathmakerIds.CORE_HULL.equals(PathmakerShips.hullIdentity(member.getHullSpec()))) return true;
        }
        return false;
    }

    /** One-time migration for existing campaigns: avoid duplicates already in fleets or storage. */
    private static boolean alreadyPresent(SectorAPI sector, List<MarketAPI> markets) {
        if (!sector.getEntitiesWithTag(WRECK_TAG).isEmpty()) return true;
        CampaignFleetAPI player = sector.getPlayerFleet();
        if (player != null && containsCore(player.getFleetData())) return true;
        for (MarketAPI market : markets) {
            if (!market.hasSubmarket(Submarkets.SUBMARKET_STORAGE)) continue;
            SubmarketAPI storage = market.getSubmarket(Submarkets.SUBMARKET_STORAGE);
            if (storage == null) continue;
            CargoAPI cargo = storage.getCargoNullOk();
            if (cargo != null && containsCore(cargo.getMothballedShips())) return true;
        }
        for (LocationAPI location : sector.getAllLocations()) {
            for (CampaignFleetAPI fleet : location.getFleets()) {
                if (fleet != player && containsCore(fleet.getFleetData())) return true;
            }
        }
        return false;
    }

    /** Preserve the native recovery entry and prevent ordinary expiry or random mission reuse. */
    public static void protectWreck(SectorEntityToken wreck, PathmakerRecoveryData recovery) {
        wreck.addTag(Tags.SHIP_RECOVERABLE);
        wreck.removeTag(Tags.UNRECOVERABLE);
        wreck.removeTag(Tags.EXPIRES);
        wreck.addTag(Tags.NOT_RANDOM_MISSION_TARGET);
        recovery.guaranteeRecovery();
    }

    public static void ensure(SectorAPI sector) {
        if (sector == null || sector.getPlayerFleet() == null) return;
        // Repair the policy on already-placed wrecks without creating a new ship.
        if (!shouldPlace(sector.getPersistentData())) {
            if (PLACED.equals(sector.getPersistentData().get(STATE))) {
                for (SectorEntityToken wreck : sector.getEntitiesWithTag(WRECK_TAG)) {
                    Object special = Misc.getSalvageSpecial(wreck);
                    if (special instanceof PathmakerRecoveryData) {
                        PathmakerRecoveryData recovery = (PathmakerRecoveryData) special;
                        if (!recovery.ships.isEmpty()) protectWreck(wreck, recovery);
                    }
                }
            }
            return;
        }
        List<MarketAPI> markets = sector.getEconomy().getMarketsCopy();
        if (alreadyPresent(sector, markets)) {
            sector.getPersistentData().put(STATE, ALREADY_PRESENT);
            return;
        }
        Set<LocationAPI> occupied = new HashSet<>();
        for (MarketAPI market : markets) if (populated(market)) occupied.add(market.getContainingLocation());
        String seed = sector.getSeedString();
        Random random = new Random(0x504154484d414b45L ^ (seed == null ? 0 : seed.hashCode()));
        PlanetAPI planet = choosePlanet(sector.getStarSystems(), occupied, random);
        if (planet == null) {
            Global.getLogger(PathmakerDiscovery.class).warn("[Pathmaker] No eligible remote planet; discovery will retry on the next load.");
            return;
        }
        LocationAPI location = planet.getContainingLocation();
        SectorEntityToken wreck = null;
        try {
            PerShipData ship = new PerShipData(VARIANT, ShipCondition.BATTERED, 0f);
            ship.shipName = "The Pathmaker";
            ship.addDmods = true;
            ship.pruneWeapons = true;
            // Use native wreck graphics, salvage costs, D-mods, and recovery mechanics.
            wreck = BaseThemeGenerator.addSalvageEntity(random, location, Entities.WRECK, Factions.NEUTRAL,
                    new DerelictShipData(ship, false));
            wreck.setCircularOrbit(planet, random.nextFloat() * 360f,
                    planet.getRadius() + 150f + random.nextFloat() * 100f, 40f);
            wreck.setDiscoverable(true);
            wreck.addTag(WRECK_TAG);
            PathmakerRecoveryData recovery = new PathmakerRecoveryData();
            recovery.addShip(ship);
            protectWreck(wreck, recovery);
            Misc.setSalvageSpecial(wreck, recovery);
            sector.getPersistentData().put(STATE, PLACED);
            // Avoid revealing the destination in the log.
            Global.getLogger(PathmakerDiscovery.class).info("[Pathmaker] Unique discovery wreck placed.");
        } catch (RuntimeException failure) {
            if (wreck != null) location.removeEntity(wreck);
            throw failure;
        }
    }
}
