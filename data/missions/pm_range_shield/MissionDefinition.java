package data.missions.pm_range_shield;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: shield range, low- and high-flux Eagles with shields up via FiringRange(true).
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

        api.initMap(-5000, 5000, -5000, 5000);
        api.addPlugin(new pathmaker.missions.FiringRange(true));
        api.addBriefingItem("Deploy the Pathmaker. Targets are stationary and will not shoot.");
        api.addBriefingItem("Press F8 to trigger the next intact module. Retreat releases all remaining modules.");
        api.addBriefingItem("Two Eagles: empty flux and 90% hard flux. Shields remain down during overload.");
    }
}
