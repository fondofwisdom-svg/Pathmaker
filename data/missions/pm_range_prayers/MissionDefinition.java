package data.missions.pm_range_prayers;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: Prayers range, three Eagle targets, FiringRange in Prayers mode (only Prayers fire, F8 releases cargo).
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
        api.addPlugin(new pathmaker.missions.FiringRange(true, false, true));
        api.addBriefingItem("Deploy the Pathmaker. Targets are stationary and will not shoot.");
        api.addBriefingItem("F8 releases the next cargo module; observe the faster launch cycle.");
        api.addBriefingItem("Only Prayers are active. Three Eagles: low flux, 90% hard flux, and exposed hull.");
    }
}
