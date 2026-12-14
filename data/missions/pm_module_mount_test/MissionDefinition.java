package data.missions.pm_module_mount_test;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

// Mission script: six trial hulls and four range targets, ModuleMountRange handles F8 ship switching and F9 refills.
public class MissionDefinition implements MissionDefinitionPlugin {
    @Override
    public void defineMission(MissionDefinitionAPI api) {
        api.initFleet(FleetSide.PLAYER, "LP", FleetGoal.ATTACK, false);
        api.initFleet(FleetSide.ENEMY, "ISS", FleetGoal.ATTACK, true);
        api.setFleetTagline(FleetSide.PLAYER, "Six independent weapon inspection hulls");
        api.setFleetTagline(FleetSide.ENEMY, "Stationary unarmed firing targets");

        api.addToFleet(FleetSide.PLAYER, "pm_trial_pathmaker_MountTest", FleetMemberType.SHIP, "Command Core", true);
        api.addToFleet(FleetSide.PLAYER, "pm_trial_assault_released_MountTest", FleetMemberType.SHIP, "Rammer", false);
        api.addToFleet(FleetSide.PLAYER, "pm_trial_port_released_MountTest", FleetMemberType.SHIP, "Port Hunter", false);
        api.addToFleet(FleetSide.PLAYER, "pm_trial_starboard_released_MountTest", FleetMemberType.SHIP, "Starboard Hunter", false);
        api.addToFleet(FleetSide.PLAYER, "pm_trial_transport_released_MountTest", FleetMemberType.SHIP, "Port Cargo", false);
        api.addToFleet(FleetSide.PLAYER, "pm_trial_transport_r_released_MountTest", FleetMemberType.SHIP, "Starboard Cargo", false);

        api.addToFleet(FleetSide.ENEMY, "pm_range_lasher", FleetMemberType.SHIP, "Range target A", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_hammerhead", FleetMemberType.SHIP, "Range target B", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_eagle", FleetMemberType.SHIP, "Range target C", false);
        api.addToFleet(FleetSide.ENEMY, "pm_range_onslaught", FleetMemberType.SHIP, "Range target D", false);

        api.initMap(-6000, 6000, -6000, 6000);
        api.addPlugin(new pathmaker.missions.ModuleMountRange());
        api.addBriefingItem("Deploy any or all six test ships; F8 cycles deployed components.");
        api.addBriefingItem("F9 refills ammunition and clears flux on your current ship.");
        api.addBriefingItem("No automatic pursuit or detonation. Other test ships hold position and cease fire.");
        api.addBriefingItem("Mixed weapon types exercise five housing tokens; two empty slots test covers.");
        api.addBriefingItem("Core is isolated: no spinal cannon or guardian wings. Conventional mounts are manually fired.");
    }
}
