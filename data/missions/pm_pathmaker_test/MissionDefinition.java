package data.missions.pm_pathmaker_test;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.mission.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"LP",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"ISS",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Pathmaker prototype");
  api.setFleetTagline(FleetSide.ENEMY,"Opposing test fleet");
  api.addToFleet(FleetSide.PLAYER,"pm_pathmaker_Standard",FleetMemberType.SHIP,"Pathmaker",true);
  api.addToFleet(FleetSide.ENEMY,"onslaught_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Assault",FleetMemberType.SHIP,false);
  api.initMap(-10000,10000,-10000,10000);
  api.addBriefingItem("Test conventional combat and five attached modules.");
  api.addBriefingItem("Damaged modules detach at 30% hull.");
 }
}
