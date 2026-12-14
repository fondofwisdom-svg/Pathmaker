package data.missions.pm_range_armor;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: armor range, four unshielded targets placed and frozen by FiringRange(false).
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Pathmaker firing range");
        api.setFleetTagline(FleetSide.ENEMY, "Stationary test targets");

        api.addToFleet(FleetSide.PLAYER, "pm_pathmaker_CannonTest", FleetMemberType.SHIP, "Pathmaker", true);

        api.addToFleet(FleetSide.ENEMY, "pm_range_lasher", FleetMemberType.SHIP, "Frigate - bare armor", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_hammerhead", FleetMemberType.SHIP, "Destroyer - bare armor", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_eagle", FleetMemberType.SHIP, "Cruiser - bare armor", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_onslaught", FleetMemberType.SHIP, "Capital - bare armor", false);

        api.initMap(-5000, 5000, -5000, 5000);
        api.addPlugin(new pathmaker.missions.FiringRange(false));
        api.addBriefingItem("Deploy the Pathmaker. Targets are stationary and will not shoot.");
        api.addBriefingItem("Press F8 to trigger the next intact module. Retreat releases all remaining modules.");
        api.addBriefingItem("Four vanilla hull sizes with shields off and normal armor. Targets can be destroyed.");
    }
}
