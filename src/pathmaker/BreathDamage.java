package pathmaker;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
import org.lwjgl.util.vector.Vector2f;
import java.util.*;
/** Shield hits remain native. Hull-side packets are grouped briefly by armor cell and source. */
public final class BreathDamage implements DamageTakenModifier, DamageListener {
 private static final String KEY="pm_breath_purification";
 private static final String PLUGIN="pm_breath_damage_flush";
 private final ShipAPI ship;
 private boolean applied, replaying;
 private final List<Batch> pending=new ArrayList<Batch>();
 private static class Batch {ShipAPI source;int x,y;Vector2f point;float damage;Batch(ShipAPI s,int x,int y,Vector2f p){source=s;this.x=x;this.y=y;point=new Vector2f(p);}}
 public BreathDamage(ShipAPI ship){this.ship=ship;}
 public void clear(){if(!applied)return;ship.getMutableStats().getArmorDamageTakenMult().unmodify(KEY);ship.getMutableStats().getHullDamageTakenMult().unmodify(KEY);applied=false;}
 public String modifyDamageTaken(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
  clear();damage.getModifier().unmodify(KEY);
  if(replaying){ship.getMutableStats().getArmorDamageTakenMult().modifyMult(KEY,1.5f);ship.getMutableStats().getHullDamageTakenMult().modifyMult(KEY,.25f);applied=true;return KEY;}
  if(!(param instanceof DamagingProjectileAPI))return null;
  DamagingProjectileAPI p=(DamagingProjectileAPI)param;
  if(!"pm_breath_plasma".equals(p.getProjectileSpecId()))return null;
  BreathHeat.contact(ship,point,shieldHit);
  if(shieldHit){damage.getModifier().modifyMult(KEY,1.5f);return KEY;}
  int[] cell=point==null?null:ship.getArmorGrid().getCellAtLocation(point);
  if(cell==null||cell.length<2){ship.getMutableStats().getArmorDamageTakenMult().modifyMult(KEY,1.5f);ship.getMutableStats().getHullDamageTakenMult().modifyMult(KEY,.25f);applied=true;return KEY;}
  Batch b=null;for(Batch q:pending)if(q.source==p.getSource()&&q.x==cell[0]&&q.y==cell[1]){b=q;break;}
  if(b==null){b=new Batch(p.getSource(),cell[0],cell[1],point);pending.add(b);}
  b.damage+=damage.getDamage();damage.getModifier().modifyMult(KEY,0f);return KEY;
 }
 public void reportDamageApplied(Object source,CombatEntityAPI target,ApplyDamageResultAPI result){clear();}
 private void flush(CombatEngineAPI e){
  clear();if(pending.isEmpty())return;
  List<Batch> batches=new ArrayList<Batch>(pending);pending.clear();
  if(!ship.isAlive()||!e.isEntityInPlay(ship))return;
  for(Batch b:batches){if(!ship.isAlive())break;if(b.damage<=0)continue;
   Vector2f point=ship.getArmorGrid().getLocation(b.x,b.y);if(point==null)point=b.point;
   replaying=true;
   try{e.applyDamage(ship,point,b.damage,DamageType.ENERGY,0f,true,false,b.source);}
   finally{replaying=false;clear();}
  }
 }
 public static void install(final CombatEngineAPI engine){
  if(!engine.getCustomData().containsKey(PLUGIN)){
   engine.getCustomData().put(PLUGIN,true);
   engine.addPlugin(new BreathHeat());
   engine.addPlugin(new BaseEveryFrameCombatPlugin(){private float time;
    @Override public void advance(float dt,java.util.List<com.fs.starfarer.api.input.InputEventAPI> events){
     if(engine.isPaused()||engine.isCombatOver())return;time+=dt;if(time<.12f)return;time%=.12f;
     for(ShipAPI s:new ArrayList<ShipAPI>(engine.getShips()))for(BreathDamage l:s.getListeners(BreathDamage.class))l.flush(engine);
    }
   });
  }
  for(ShipAPI s:engine.getShips())if(!s.hasListenerOfClass(BreathDamage.class))s.addListener(new BreathDamage(s));
 }
}
