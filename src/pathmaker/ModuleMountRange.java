package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector2f;
import java.util.*;
/** Isolated inspection range; never installed outside this mission. */
public class ModuleMountRange extends BaseEveryFrameCombatPlugin {
 private final Set<ShipAPI> placed=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
 private static final String[] ORDER={"pm_trial_pathmaker","pm_trial_assault_released","pm_trial_port_released","pm_trial_starboard_released","pm_trial_transport_released","pm_trial_transport_r_released"};
 private int index(ShipAPI s){String id=s.getHullSpec().getHullId();for(int i=0;i<ORDER.length;i++)if(ORDER[i].equals(id))return i;return -1;}
 private boolean live(CombatEngineAPI e,ShipAPI s){return s.isAlive()&&!s.isHulk()&&e.isEntityInPlay(s);}
 private int targetIndex(ShipAPI s){String id=s.getVariant().getHullVariantId();if("pm_range_lasher".equals(id))return 0;if("pm_range_hammerhead".equals(id))return 1;if("pm_range_eagle".equals(id))return 2;if("pm_range_onslaught".equals(id))return 3;return -1;}
 private void stop(ShipAPI s){s.getVelocity().set(0,0);s.setAngularVelocity(0);for(ShipCommand c:new ShipCommand[]{ShipCommand.ACCELERATE,ShipCommand.ACCELERATE_BACKWARDS,ShipCommand.STRAFE_LEFT,ShipCommand.STRAFE_RIGHT,ShipCommand.TURN_LEFT,ShipCommand.TURN_RIGHT,ShipCommand.FIRE,ShipCommand.USE_SYSTEM})s.blockCommandForOneFrame(c);}
 @Override public void advance(float dt,List<InputEventAPI> events){
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||e.isCombatOver())return;
  List<ShipAPI> ships=new ArrayList<ShipAPI>();
  for(ShipAPI s:new ArrayList<ShipAPI>(e.getShips())){
   if(!live(e,s))continue;
   int i=index(s);
   if(s.getOwner()==0&&i>=0){ships.add(s);if(placed.add(s)){float x=(i%3-1)*420f,y=(i/3==0?-230f:230f);s.getLocation().set(x,y);s.getVelocity().set(0,0);s.setFacing(90f);}}
   else if(s.getOwner()==1&&targetIndex(s)>=0){
    if(placed.add(s)){int j=targetIndex(s);double a=Math.toRadians(j*90+45);s.getLocation().set((float)Math.cos(a)*1250f,(float)Math.sin(a)*1250f);s.setFacing(j*90+225);s.setShipAI(null);s.getMutableStats().getHullDamageTakenMult().modifyMult("pm_mount_range",.001f);s.getMutableStats().getArmorDamageTakenMult().modifyMult("pm_mount_range",.001f);for(WeaponAPI w:s.getAllWeapons())w.setForceDisabled(true);}
    stop(s);s.setHoldFire(true);if(s.getShield()!=null)s.getShield().toggleOff();
   }
  }
  Collections.sort(ships,new Comparator<ShipAPI>(){public int compare(ShipAPI a,ShipAPI b){return Integer.compare(index(a),index(b));}});
  ShipAPI player=e.getPlayerShip();
  for(InputEventAPI ev:events){if(ev.isConsumed()||!ev.isKeyDownEvent()||ev.isRepeat())continue;
   if(ev.getEventValue()==Keyboard.KEY_F8&&!ships.isEmpty()){
    ev.consume();int n=ships.indexOf(player);ShipAPI next=ships.get((n+1)%ships.size());if(next!=player){e.setPlayerShipExternal(next);player=e.getPlayerShip();}
   }else if(ev.getEventValue()==Keyboard.KEY_F9&&player!=null&&index(player)>=0){ev.consume();for(WeaponAPI w:player.getAllWeapons())if(w.usesAmmo())w.setAmmo(w.getMaxAmmo());player.getFluxTracker().setHardFlux(0);player.getFluxTracker().setCurrFlux(0);}
  }
  for(ShipAPI s:ships){boolean active=s==player;s.setHoldFire(!active);if(!active){stop(s);for(WeaponAPI w:s.getAllWeapons())w.setForceNoFireOneFrame(true);}}
  if(player!=null&&index(player)>=0)e.maintainStatusForPlayerShip("pm_module_range",null,"Module Weapon Trial","F8: next deployed ship | F9: ammo & flux",false);
 }
}
