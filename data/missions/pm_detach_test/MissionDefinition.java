package data.missions.pm_detach_test;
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
  api.addToFleet(FleetSide.ENEMY,"conquest_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"dominator_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_PD",FleetMemberType.SHIP,false);
  api.initMap(-10000,10000,-10000,10000);
  api.addPlugin(new pathmaker.DetachmentTest());
  api.addBriefingItem("Automatic test: one module reaches 30% hull every six seconds.");
  api.addBriefingItem("Watch modules clear the Pathmaker, then attack the nine-ship test fleet.");
 }
}
