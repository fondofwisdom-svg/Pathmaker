package pathmaker.campaign;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;

/** One persistent campaign timer, shared across every Pathmaker in the player fleet. */
public class FlockRecruitment implements EveryFrameScript {
    public static final String HULLMOD_ID = "pm_faithful_flock";
    private float elapsedDays;

    @Override public boolean isDone() { return false; }
    @Override public boolean runWhilePaused() { return false; }

    public static int colonyRate(String factionId, boolean playerOwned) {
        if (Factions.LUDDIC_PATH.equals(factionId)) return 5;
        if (playerOwned || Factions.PLAYER.equals(factionId) || Factions.LUDDIC_CHURCH.equals(factionId)) return 3;
        return 1;
    }

    public static boolean canRecruit(float pathReputation) {
        return pathReputation > -0.5f;
    }

    public static int boundedRecruitment(float pathReputation, int rate, int freeCrewSpace) {
        return canRecruit(pathReputation) ? Math.max(0, Math.min(rate, freeCrewSpace)) : 0;
    }

    @Override public void advance(float amount) {
        SectorAPI sector = Global.getSector();
        if (sector == null || sector.isPaused()) return;
        elapsedDays += sector.getClock().convertToDays(amount);
        if (elapsedDays < 1f) return;
        int days = (int) elapsedDays;
        elapsedDays -= days;
        CampaignFleetAPI fleet = sector.getPlayerFleet();
        if (fleet == null || fleet.isInHyperspace() || fleet.getContainingLocation() == null) return;
        float reputation = sector.getPlayerFaction().getRelationship(Factions.LUDDIC_PATH);
        if (!canRecruit(reputation) || fleet.getCargo().getFreeCrewSpace() <= 0) return;
        boolean hasFlock = false;
        for (FleetMemberAPI member : fleet.getFleetData().getMembersListCopy()) {
            if (!member.isMothballed() && member.getVariant().hasHullMod(HULLMOD_ID)) {
                hasFlock = true;
                break;
            }
        }
        if (!hasFlock) return;
        int recruitmentRate = 0;
        for (MarketAPI market : sector.getEconomy().getMarkets(fleet.getContainingLocation())) {
            if (market.isHidden() || market.isPlanetConditionMarketOnly() || market.getSize() <= 0) continue;
            recruitmentRate = Math.max(recruitmentRate, colonyRate(market.getFactionId(), market.isPlayerOwned()));
            if (recruitmentRate == 5) break;
        }
        int recruits = boundedRecruitment(reputation, recruitmentRate * days, fleet.getCargo().getFreeCrewSpace());
        if (recruits > 0) fleet.getCargo().addCrew(recruits);
    }
}
