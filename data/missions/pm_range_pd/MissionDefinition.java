package data.missions.pm_range_pd;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: point-defence range, missile-only enemies, PDRange leaves only Ludd's Stare firing.
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Ludd's Stare only");
        api.setFleetTagline(FleetSide.ENEMY, "Missile-only fleet");

        api.addToFleet(FleetSide.PLAYER, "pm_pathmaker_PDTest", FleetMemberType.SHIP, "Pathmaker", true);

        api.addToFleet(FleetSide.ENEMY, "pm_pd_gryphon", FleetMemberType.SHIP, "Gryphon", false);
        api.addToFleet(FleetSide.ENEMY, "pm_pd_enforcer", FleetMemberType.SHIP, "Enforcer One", false);
        api.addToFleet(FleetSide.ENEMY, "pm_pd_enforcer", FleetMemberType.SHIP, "Enforcer Two", false);

        api.initMap(-6500, 6500, -6500, 6500);
        api.addPlugin(new pathmaker.missions.PDRange());
        api.addBriefingItem("Deploy the Pathmaker. Only Ludd's Stare is enabled.");
        api.addBriefingItem("Enemy ships carry missiles and torpedoes only. Normal movement AI remains active.");
    }
}
