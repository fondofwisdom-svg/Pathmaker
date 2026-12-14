package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
import java.util.*;

public class StareAI implements AutofireAIPlugin {
 private static final String KEY="pathmaker.stare.allocations";
 private final WeaponAPI weapon;
 private CombatEntityAPI target;
 private boolean fire;
 public StareAI(WeaponAPI weapon){this.weapon=weapon;}
 private static float dist2(WeaponAPI w, CombatEntityAPI e){Vector2f a=w.getLocation(),b=e.getLocation();float x=b.x-a.x,y=b.y-a.y;return x*x+y*y;}
 private static boolean valid(CombatEngineAPI engine,WeaponAPI w,CombatEntityAPI e){return e.getOwner()!=w.getShip().getOwner()&&e.getOwner()!=100&&engine.isEntityInPlay(e)&&e.getCollisionClass()!=CollisionClass.NONE;}
 private static boolean active(CombatEngineAPI e,WeaponAPI w){ShipAPI s=w.getShip();return s.isAlive()&&!s.isHulk()&&e.isEntityInPlay(s)&&!w.isDisabled()&&!w.isForceDisabled()&&!w.isPermanentlyDisabled();}
 private static ShipAPI group(ShipAPI s){ShipAPI parent=s.getParentStation();return parent!=null&&parent.isAlive()?parent:s;}
 private static class Lock {
  final CombatEntityAPI target; final float since;
  Lock(CombatEntityAPI t,float time){target=t;since=time;}
 }
 private static class Group {
  float next=-1;
  final Map<WeaponAPI,Lock> locks=new IdentityHashMap<>();
 }
 private static class Network {
  final Map<ShipAPI,Group> groups=new IdentityHashMap<>();
 }
 private static int tier(CombatEntityAPI t){return t instanceof MissileAPI?0:((ShipAPI)t).isFighter()?1:2;}
 private static boolean eligible(CombatEngineAPI e,WeaponAPI w,CombatEntityAPI t){
  if(t==null||!valid(e,w,t)||t.isExpired()||t.getHitpoints()<=0||dist2(w,t)>w.getRange()*w.getRange())return false;
  if(t instanceof MissileAPI){MissileAPI m=(MissileAPI)t;return !m.isFizzling()&&!m.isFading()&&!m.didDamage()&&!m.isFlare()&&!m.isDecoyFlare();}
  if(t instanceof ShipAPI){ShipAPI s=(ShipAPI)t;return s.isAlive()&&!s.isHulk()&&!s.isPhased()&&s.isTargetable();}
  return false;
 }
 private static class Edge {
  final WeaponAPI w;final CombatEntityAPI t;final float d;
  Edge(WeaponAPI w,CombatEntityAPI t,float d){this.w=w;this.t=t;this.d=d;}
 }
 private static List<Edge> candidates(CombatEngineAPI e,WeaponAPI w){
  List<Edge> out=new ArrayList<>();float r2=w.getRange()*w.getRange();
  for(MissileAPI m:e.getMissiles()){
   if(!valid(e,w,m)||m.isExpired()||m.isFizzling()||m.isFading()||m.didDamage()||m.isFlare()||m.isDecoyFlare())continue;
   float d=dist2(w,m);if(d<=r2)out.add(new Edge(w,m,d));
  }
  if(!out.isEmpty())return out;
  int tier=2;
  for(ShipAPI s:e.getShips()){
   if(!valid(e,w,s)||!s.isAlive()||s.isHulk()||s.isPhased()||!s.isTargetable())continue;
   int t=s.isFighter()?0:1;float d=dist2(w,s);
   if(d>r2||t>tier)continue;
   if(t<tier){out.clear();tier=t;}out.add(new Edge(w,s,d));
  }
  return out;
 }
 private static void allocate(CombatEngineAPI e,ShipAPI root,WeaponAPI caller,Group g,float time){
  List<WeaponAPI> weapons=new ArrayList<>();
  List<ShipAPI> ships=new ArrayList<>();ships.add(root);ships.addAll(root.getChildModulesCopy());
  for(ShipAPI s:ships)if(group(s)==root)for(WeaponAPI w:s.getAllWeapons())if("pm_ludds_stare".equals(w.getId())&&active(e,w))weapons.add(w);
  if(!weapons.contains(caller)&&active(e,caller))weapons.add(caller);
  g.locks.keySet().retainAll(weapons);
  Map<WeaponAPI,List<Edge>> options=new IdentityHashMap<>();
  List<Edge> edges=new ArrayList<>();for(WeaponAPI w:weapons){List<Edge> c=candidates(e,w);options.put(w,c);edges.addAll(c);}
  edges.sort(Comparator.comparingInt((Edge x)->tier(x.t)).thenComparingDouble(x->x.d));
  Map<CombatEntityAPI,Integer> counts=new IdentityHashMap<>();
  // Keep valid locks, unless a higher-priority threat is available.
  for(WeaponAPI w:weapons){Lock l=g.locks.get(w);List<Edge> c=options.get(w);
   if(l!=null&&(!eligible(e,w,l.target)||(!c.isEmpty()&&tier(c.get(0).t)<tier(l.target)))){g.locks.remove(w);l=null;}
   if(l!=null)counts.put(l.target,counts.getOrDefault(l.target,0)+1);
  }
  // Rebalance only duplicate locks older than half a second, and only to an uncovered threat.
  for(WeaponAPI w:weapons){Lock l=g.locks.get(w);if(l==null||time-l.since<0.5f||counts.getOrDefault(l.target,0)<2)continue;
   Edge best=null;for(Edge x:options.get(w))if(counts.getOrDefault(x.t,0)==0&&(best==null||x.d<best.d))best=x;
   if(best!=null){counts.put(l.target,counts.get(l.target)-1);g.locks.put(w,new Lock(best.t,time));counts.put(best.t,1);}
  }
  while(g.locks.size()<weapons.size()){
   Edge best=null;int min=Integer.MAX_VALUE;int priority=3;
   for(Edge x:edges){if(g.locks.containsKey(x.w))continue;int t=tier(x.t),n=counts.getOrDefault(x.t,0);if(t<priority||(t==priority&&n<min)){best=x;priority=t;min=n;}}
   if(best==null)break;
   g.locks.put(best.w,new Lock(best.t,time));counts.put(best.t,min+1);
  }
  g.next=time+0.25f;
 }
 @Override public void advance(float amount){
  CombatEngineAPI engine=Global.getCombatEngine();
  if(engine==null||engine.isCombatOver()||!active(engine,weapon)){target=null;fire=false;return;}
  if(engine.isPaused())return;
  float time=engine.getTotalElapsedTime(false);
  Network network=(Network)engine.getCustomData().get(KEY);
  if(network==null){network=new Network();engine.getCustomData().put(KEY,network);}
  ShipAPI root=group(weapon.getShip());Group g=network.groups.get(root);
  if(g==null){g=new Group();network.groups.put(root,g);}
  Lock l=g.locks.get(weapon);
  if(time>=g.next||(l!=null&&!eligible(engine,weapon,l.target)))allocate(engine,root,weapon,g,time);
  l=g.locks.get(weapon);
  // A new higher-priority threat may interrupt an existing lock without waiting for the next scheduled pass.
  if(l!=null&&tier(l.target)>0){List<Edge> c=candidates(engine,weapon);if(!c.isEmpty()&&tier(c.get(0).t)<tier(l.target)){allocate(engine,root,weapon,g,time);l=g.locks.get(weapon);}}
  target=l==null?null:l.target;
  fire=false;
  if(eligible(engine,weapon,target)){Vector2f p=target.getLocation(),o=weapon.getLocation();float angle=(float)Math.toDegrees(Math.atan2(p.y-o.y,p.x-o.x));float diff=(angle-weapon.getCurrAngle())%360f;if(diff>180)diff-=360;if(diff< -180)diff+=360;fire=Math.abs(diff)<=5f;}else target=null;
 }
 @Override public boolean shouldFire(){return fire;}
 @Override public void forceOff(){fire=false;}
 @Override public Vector2f getTarget(){return target==null?null:target.getLocation();}
 @Override public ShipAPI getTargetShip(){return target instanceof ShipAPI?(ShipAPI)target:null;}
 @Override public MissileAPI getTargetMissile(){return target instanceof MissileAPI?(MissileAPI)target:null;}
 @Override public WeaponAPI getWeapon(){return weapon;}
}
