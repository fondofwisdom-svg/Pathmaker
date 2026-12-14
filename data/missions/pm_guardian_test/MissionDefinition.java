package data.missions.pm_guardian_test;

import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: Pathmaker with guardian wings vs five ships, GuardianFormation holds the shield ring.
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "ISS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Pathmaker and eight shield guardians");
        api.setFleetTagline(FleetSide.ENEMY, "Shield coverage test fleet");

        api.addToFleet(FleetSide.PLAYER, "pm_pathmaker_GraceTest", FleetMemberType.SHIP, "Pathmaker", true);

        api.addToFleet(FleetSide.ENEMY, "onslaught_Standard", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "conquest_Standard", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "eagle_Balanced", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, "enforcer_Assault", FleetMemberType.SHIP, false);

        api.initMap(-14000f, 14000f, -11000f, 11000f);
        api.addPlugin(new pathmaker.guardians.GuardianFormation());
        api.addBriefingItem("Eight unarmed guardians orbit the Pathmaker in equal spacing.");
        api.addBriefingItem("Each guardian projects one 45-degree green shield segment centered on the Pathmaker.");
        api.addBriefingItem("Survivors redistribute evenly; eight complete the circle. Each shield unfolds in 0.8 seconds after joining or recovering.");
        api.addBriefingItem("Guardian ships use fighter collision behavior: no ship-to-ship body collisions, but enemy weapon attacks can hit them and their shields.");
        api.addBriefingItem("Shields are flux-inefficient; overloaded guardians remain in formation and can protect the core with their armored hulls.");
    }
}
