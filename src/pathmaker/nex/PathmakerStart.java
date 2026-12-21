package pathmaker.nex;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.Script;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.CharacterCreationData;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireBest;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.NGCSetPlayerFaction;
import exerelin.campaign.ExerelinSetupData;
import exerelin.campaign.customstart.CustomStart;
import exerelin.campaign.StartSetupPostTimePass;
import exerelin.utilities.NexUtilsFaction;
import java.util.Map;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

/** Nexerelin menu entry. Campaign finalization runs once, after world generation. */
public class PathmakerStart extends CustomStart {
    public static final String PENDING = "$pm_customStartPending";
    public static final String VARIANT = "pm_pathmaker_Standard";
    public static final int CREW = 600, SUPPLIES = 200, FUEL = 600, CREDITS = 30000;

    @Override public void execute(InteractionDialogAPI dialog, Map<String, MemoryAPI> memoryMap) {
        CharacterCreationData creation = (CharacterCreationData) memoryMap.get("local").get("$characterData");
        creation.clearAdditionalShips();
        creation.getStartingCargo().clear();
        creation.addStartingFleetMember(VARIANT, FleetMemberType.SHIP);
        CargoAPI cargo = creation.getStartingCargo();
        cargo.addCrew(CREW);
        cargo.addSupplies(SUPPLIES);
        cargo.addFuel(FUEL);
        cargo.getCredits().set(CREDITS);
        NGCSetPlayerFaction.setFaction(Factions.LUDDIC_PATH, dialog, memoryMap);
        ExerelinSetupData setup = ExerelinSetupData.getInstance();
        setup.freeStart = true;
        setup.randomStartLocation = true;
        if (setup.factions != null) setup.factions.put(Factions.LUDDIC_PATH, true);
        creation.addScriptBeforeTimePass(new Script() {
            @Override public void run() { Global.getSector().getMemoryWithoutUpdate().set(PENDING, true); pathmaker.campaign.PathmakerDiscovery.markCustomStart(Global.getSector()); }
        });
        dialog.getTextPanel().addParagraph("For years, the scattered faithful have labored in secret, surrendering their wealth, their livelihoods, and sometimes their lives to a single undertaking.");
        dialog.getTextPanel().addParagraph("The result is the Pathmaker, a testament to the determination of mankind when united by faith. Six vessels bound together in common purpose, each prepared to make the ultimate sacrifice.");
        dialog.getTextPanel().addParagraph("You have been entrusted with its command. Your holds are stocked, your congregation assembled, and your crew awaits its first orders.");
        dialog.getTextPanel().addParagraph("The elders offer no instructions as to your destination. Only a reminder of the responsibility placed upon your shoulders:");
        dialog.getTextPanel().addParagraph("Where there is no righteous path, one must be made.");
        dialog.getTextPanel().addParagraph("The crusade is yours to lead.");
        dialog.getTextPanel().addParagraph("The Pathmaker awaits: 600 crew, 200 supplies, 600 fuel and 30,000 credits. You begin under a Luddic Path commission.");
        FireBest.fire(null, dialog, memoryMap, "NewGameBackgroundSelection");
    }

    /** Called from onGameLoad after Nexerelin has completed its new-game setup. */
    public static void finish() {
        SectorAPI sector = Global.getSector();
        if (!sector.getMemoryWithoutUpdate().getBoolean(PENDING)) return;
        pathmaker.campaign.PathmakerDiscovery.markCustomStart(sector);
        CampaignFleetAPI fleet = sector.getPlayerFleet();
        if (fleet == null) return;
        NexUtilsFaction.grantCommission(Factions.LUDDIC_PATH);
        sector.getPlayerFaction().setRelationship(Factions.LUDDIC_PATH, 0.75f);
        SectorEntityToken destination = StartSetupPostTimePass.pickRandomStartLocation(Factions.LUDDIC_PATH, true);
        if (destination != null) {
            if (fleet.getContainingLocation() != null &&
                    (fleet.getContainingLocation() != destination.getContainingLocation() ||
                    org.lwjgl.util.vector.Vector2f.sub(fleet.getLocation(), destination.getLocation(), null).lengthSquared() > 1f)) {
                StartSetupPostTimePass.sendPlayerFleetToLocation(fleet, destination);
            }
            Global.getLogger(PathmakerStart.class).info("[Pathmaker Start] Path market: " + destination.getName());
        } else {
            Global.getLogger(PathmakerStart.class).warn("[Pathmaker Start] No eligible Path market; retaining Nexerelin spawn.");
        }
        CargoAPI cargo = fleet.getCargo();
        int difference = CREW - cargo.getCrew();
        if (difference > 0) cargo.addCrew(difference);
        else if (difference < 0) cargo.removeCrew(-difference);
        float supplyDifference = SUPPLIES - cargo.getSupplies();
        if (supplyDifference > 0) cargo.addSupplies(supplyDifference);
        else if (supplyDifference < 0) cargo.removeSupplies(-supplyDifference);
        float fuelDifference = FUEL - cargo.getFuel();
        if (fuelDifference > 0) cargo.addFuel(fuelDifference);
        else if (fuelDifference < 0) cargo.removeFuel(-fuelDifference);
        cargo.getCredits().set(CREDITS);
        for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
            if (PathmakerIds.CORE_HULL.equals(PathmakerShips.hullIdentity(member.getHullSpec()))) {
                fleet.getFleetData().setFlagship(member);
                member.setCaptain(sector.getPlayerPerson());
                member.getRepairTracker().setCR(member.getRepairTracker().getMaxCR());
                Global.getLogger(PathmakerStart.class).info("[Pathmaker Start] Core min crew=" + member.getMinCrew() + "; max crew=" + member.getMaxCrew() + "; fuel use=" + member.getFuelUse());
            }
        }
        fleet.getFleetData().setSyncNeeded();
        fleet.forceSync();
        sector.getMemoryWithoutUpdate().unset(PENDING);
        Global.getLogger(PathmakerStart.class).info("[Pathmaker Start] Crew=" + cargo.getCrew() + "; commission=" + NexUtilsFaction.getCommissionFactionId() + "; Path reputation=" + sector.getPlayerFaction().getRelationship(Factions.LUDDIC_PATH));
    }
}
