package data.missions.pm_range_breath;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: Breath range, three Eagle targets, FiringRange in Breath mode (only Breath fires, F8 releases hunters).
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Pathmaker firing range");
        api.setFleetTagline(FleetSide.ENEMY, "Stationary test targets");

        api.addToFleet(FleetSide.PLAYER, "pm_pathmaker_CannonTest", FleetMemberType.SHIP, "Pathmaker", true);

        api.addToFleet(FleetSide.ENEMY, "pm_range_cold", FleetMemberType.SHIP, "Cruiser - low flux", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_hot", FleetMemberType.SHIP, "Cruiser - high flux", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_eagle", FleetMemberType.SHIP, "Cruiser - exposed hull", false);

        api.initMap(-7500, 7500, -7500, 7500);
        api.addPlugin(new pathmaker.missions.FiringRange(true, false, false, true));
        api.addBriefingItem("Deploy the Pathmaker. Targets are stationary and will not shoot.");
        api.addBriefingItem("F8 releases the next hunter; observe the rotating nozzle.");
        api.addBriefingItem("Only Breath is active. Test frontal and flank fire against three Eagles.");
    }
}
