package data.missions.pm_mount_test;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: fully armed Pathmaker vs six ships for checking mounts and arcs, with GuardianFormation active.
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "ISS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Fully armed Pathmaker - mount inspection");
        api.setFleetTagline(FleetSide.ENEMY, "Six-ship test fleet");

        api.addToFleet(FleetSide.PLAYER, "pm_pathmaker_MountTest", FleetMemberType.SHIP, "Pathmaker", true);

        api.addToFleet(FleetSide.ENEMY, "eagle_Balanced", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "hammerhead_Balanced", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "lasher_Standard", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "lasher_PD", FleetMemberType.SHIP, false);

        api.initMap(-10000, 10000, -10000, 10000);
        api.addPlugin(new pathmaker.guardians.GuardianFormation());
        api.addBriefingItem("All 41 conventional weapon slots are filled with vanilla weapons.");
        api.addBriefingItem("Deploy and turn the Pathmaker to inspect mirrored mounts and firing arcs.");
        api.addBriefingItem("Test loadout only; flux and armor are not yet balanced.");
    }
}
