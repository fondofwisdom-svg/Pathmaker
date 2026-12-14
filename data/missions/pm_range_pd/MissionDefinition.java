package data.missions.pm_range_pd;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.mission.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"LP",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Ludd's Stare only");
  api.setFleetTagline(FleetSide.ENEMY,"Missile-only fleet");
  api.addToFleet(FleetSide.PLAYER,"pm_pathmaker_PDTest",FleetMemberType.SHIP,"Pathmaker",true);
  api.addToFleet(FleetSide.ENEMY,"pm_pd_gryphon",FleetMemberType.SHIP,"Gryphon",false);
  api.addToFleet(FleetSide.ENEMY,"pm_pd_enforcer",FleetMemberType.SHIP,"Enforcer One",false);
  api.addToFleet(FleetSide.ENEMY,"pm_pd_enforcer",FleetMemberType.SHIP,"Enforcer Two",false);
  api.initMap(-6500,6500,-6500,6500);
  api.addPlugin(new pathmaker.PDRange());
  api.addBriefingItem("Deploy the Pathmaker. Only Ludd's Stare is enabled.");
  api.addBriefingItem("Enemy ships carry missiles and torpedoes only. Normal movement AI remains active.");
 }
}
