package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector2f;
public class FiringRange extends BaseEveryFrameCombatPlugin {
 private final boolean shielded,rammerTest,prayerTest,breathTest;
 private final Set<ShipAPI> placed=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
 private final Set<ShipAPI> released=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
 private Vector2f origin; private float facing;
 public FiringRange(boolean shielded){this(shielded,false);}
 public FiringRange(boolean shielded,boolean rammerTest){this(shielded,rammerTest,false);}
 public FiringRange(boolean shielded,boolean rammerTest,boolean prayerTest){this(shielded,rammerTest,prayerTest,false);}
 public FiringRange(boolean shielded,boolean rammerTest,boolean prayerTest,boolean breathTest){this.shielded=shielded;this.rammerTest=rammerTest;this.prayerTest=prayerTest;this.breathTest=breathTest;}
 private float armor(ShipAPI s){float sum=0;for(float[] row:s.getArmorGrid().getGrid())for(float cell:row)sum+=cell;return sum;}
 public void advance(float amount,List<InputEventAPI> events){
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||e.isCombatOver())return;
  for(ShipAPI ally:e.getShips())if(ally.getOwner()==0)for(WeaponAPI w:ally.getAllWeapons())if(breathTest?!"pm_ludds_breath".equals(w.getId()):prayerTest?!"pm_ludds_prayers".equals(w.getId()):("pm_ludds_stare".equals(w.getId())||"pm_ludds_prayers".equals(w.getId())||"pm_ludds_breath".equals(w.getId()))){w.setForceDisabled(true);w.setForceNoFireOneFrame(true);}
  ShipAPI player=e.getPlayerShip(); if(player==null||!Martyrdom.core(player)||!player.isAlive())return;
  if(origin==null){origin=new Vector2f(player.getLocation());facing=player.getFacing();}
  for(ShipAPI s:new ArrayList<ShipAPI>(e.getShips())){
   if(s.getOwner()!=1||!s.isAlive()||s.isFighter())continue;
   String id=s.getVariant().getHullVariantId();if(id==null||!id.startsWith("pm_range_"))continue;
   boolean hot=id.equals("pm_range_hot");
   if(placed.add(s)){
    float lateral=0,forward=1500;
    if(breathTest){lateral=hot?650:id.equals("pm_range_eagle")?0:-650;forward=id.equals("pm_range_eagle")?850:550;}
    else if(prayerTest){lateral=hot?600:id.equals("pm_range_eagle")?0:-600;forward=id.equals("pm_range_eagle")?4100:3300;}
    else if(rammerTest){lateral=0;forward=4000;}
    else if(shielded){lateral=hot?450:-450;}
    else if(id.endsWith("lasher")){lateral=-950;forward=1300;}
    else if(id.endsWith("hammerhead")){lateral=-340;forward=1500;}
    else if(id.endsWith("eagle")){lateral=340;forward=1500;}
    else {lateral=1050;forward=1850;}
    Vector2f p=Martyrdom.point(Martyrdom.point(origin,facing,forward),facing+90,lateral);
    s.getLocation().set(p);if(rammerTest)s.getVelocity().set(0,0);s.setFacing(Martyrdom.angle(p,origin));
    s.setShipAI(null);s.setHoldFire(true);
    for(WeaponAPI w:s.getAllWeapons())w.setForceDisabled(true);
    if(!rammerTest)s.getMutableStats().getMaxSpeed().modifyMult("pm_range",0f);
    s.getMutableStats().getAcceleration().modifyMult("pm_range",0f);
    s.getMutableStats().getMaxTurnRate().modifyMult("pm_range",0f);
    s.getMutableStats().getFluxDissipation().modifyMult("pm_range",0f);
    s.getMutableStats().getShieldUpkeepMult().modifyMult("pm_range",0f);
    if(hot){float f=s.getMaxFlux()*.9f;s.getFluxTracker().setCurrFlux(f);s.getFluxTracker().setHardFlux(f);}
   }
   if(!rammerTest){s.getVelocity().set(0,0);s.setAngularVelocity(0);}
   else {s.giveCommand(ShipCommand.DECELERATE,null,0);}
   s.setHoldFire(true);
   s.blockCommandForOneFrame(ShipCommand.FIRE);s.blockCommandForOneFrame(ShipCommand.USE_SYSTEM);s.blockCommandForOneFrame(ShipCommand.VENT_FLUX);
   ShieldAPI shield=s.getShield();if(shield!=null){
    if(!shielded||((prayerTest||breathTest)&&id.equals("pm_range_eagle"))){shield.toggleOff();}
    else if(!s.getFluxTracker().isOverloadedOrVenting()){shield.forceFacing(Martyrdom.angle(s.getLocation(),player.getLocation()));if(shield.isOff())shield.toggleOn();}
   }
  }
  for(InputEventAPI ev:events)if(!ev.isConsumed()&&ev.isKeyDownEvent()&&!ev.isRepeat()&&ev.getEventValue()==Keyboard.KEY_F8){
   ev.consume();for(ShipAPI m:player.getChildModulesCopy())if(Martyrdom.module(m)&&(!prayerTest||m.getHullSpec().getHullId().contains("transport"))&&(!breathTest||m.getHullSpec().getHullId().equals("pm_port")||m.getHullSpec().getHullId().equals("pm_starboard"))&&(!rammerTest||m.getHullSpec().getHullId().equals("pm_assault"))&&m.isAlive()&&!released.contains(m)&&m.getHitpoints()>m.getMaxHitpoints()*.3f){released.add(m);m.setHitpoints(m.getMaxHitpoints()*.3f);break;}
  }
  if(rammerTest)for(InputEventAPI ev:events)if(!ev.isConsumed()&&ev.isKeyDownEvent()&&!ev.isRepeat()&&ev.getEventValue()==Keyboard.KEY_F9){
   ev.consume();for(ShipAPI m:player.getChildModulesCopy()){String id=m.getHullSpec().getHullId();if((id.equals("pm_port")||id.equals("pm_starboard"))&&m.isAlive()&&!released.contains(m)&&m.getHitpoints()>m.getMaxHitpoints()*.3f){released.add(m);m.setHitpoints(m.getMaxHitpoints()*.3f);break;}}
  }
  e.maintainStatusForPlayerShip("pm_range_keys",null,"Test range",breathTest?"F8: release next hunter":prayerTest?"F8: release next cargo module":rammerTest?"F8: rammer | F9: next hunter":"F8: release next intact module",false);
  ShipAPI t=player.getShipTarget();if(t!=null&&placed.contains(t)&&t.isAlive())e.maintainStatusForPlayerShip("pm_range_target",null,"Target readout",String.format(Locale.US,"Hull %.0f / %.0f | Flux %.0f%% | Armor %.0f",t.getHitpoints(),t.getMaxHitpoints(),100*t.getFluxLevel(),armor(t)),false);
 }
}
