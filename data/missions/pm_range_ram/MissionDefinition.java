package data.missions.pm_range_ram;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.mission.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"LP",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Pathmaker firing range");
  api.setFleetTagline(FleetSide.ENEMY,"Stationary test targets");
  api.addToFleet(FleetSide.PLAYER,"pm_pathmaker_CannonTest",FleetMemberType.SHIP,"Pathmaker",true);
  api.addToFleet(FleetSide.ENEMY,"pm_range_cold",FleetMemberType.SHIP,"Eagle - shield test",false);
  api.initMap(-8000,8000,-10000,10000);
  api.addPlugin(new pathmaker.FiringRange(true,true));
  api.addBriefingItem("Deploy the Pathmaker. One unarmed Eagle 4000 units ahead with full shield capacity.");
  api.addBriefingItem("F8 releases the rammer; F9 releases one hunter per press. Do not fire the cannon.");
  api.addBriefingItem("The Eagle holds its heading, brakes after impacts, and raises its shield.");
 }
}
