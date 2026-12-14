package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
/** Retains a reachable target regardless of shield state. Native plasma projectiles handle flux and collision. */
public class BreathAI implements AutofireAIPlugin {
 private final WeaponAPI w;
 private ShipAPI target;
 private boolean fire;
 public BreathAI(WeaponAPI weapon){w=weapon;}
 private float distance(ShipAPI s){Vector2f a=w.getLocation(),b=s.getLocation();return (float)Math.hypot(b.x-a.x,b.y-a.y);}
 private float bearing(ShipAPI s){Vector2f a=w.getLocation(),b=s.getLocation();return (float)Math.toDegrees(Math.atan2(b.y-a.y,b.x-a.x));}
 private static float delta(float a,float b){float d=(a-b)%360f;if(d>180)d-=360;if(d< -180)d+=360;return Math.abs(d);}
 private boolean valid(CombatEngineAPI e,ShipAPI s){
  return s!=null&&s.getOwner()!=w.getShip().getOwner()&&s.getOwner()!=100&&s.isAlive()&&!s.isHulk()&&!s.isPhased()&&s.isTargetable()&&e.isEntityInPlay(s)&&distance(s)<=w.getRange()+s.getCollisionRadius()&&w.distanceFromArc(s.getLocation())<=0.5f;
 }
 @Override public void advance(float amount){
  CombatEngineAPI e=Global.getCombatEngine(); ShipAPI owner=w.getShip();
  if(e==null||e.isCombatOver()||!owner.isAlive()||owner.isHulk()||!e.isEntityInPlay(owner)||w.isDisabled()||w.isForceDisabled()||w.isPermanentlyDisabled()){target=null;fire=false;return;}
  if(e.isPaused())return;
  if(!valid(e,target)){
   target=null;float best=Float.MAX_VALUE;
   for(ShipAPI s:e.getShips())if(valid(e,s)){float score=distance(s)+(s.isFighter()?10000:0);if(score<best){best=score;target=s;}}
  }
  fire=target!=null&&delta(bearing(target),w.getCurrAngle())<=5f&&!owner.getFluxTracker().isOverloadedOrVenting()&&!owner.isHoldFire();
  // Starboard station module may not receive native group firing commands.
  if(fire && "pm_starboard".equals(owner.getHullSpec().getHullId())) w.setForceFireOneFrame(true);
 }
 @Override public boolean shouldFire(){return fire;}
 @Override public void forceOff(){fire=false;}
 @Override public Vector2f getTarget(){return target==null?null:target.getLocation();}
 @Override public ShipAPI getTargetShip(){return target;}
 @Override public MissileAPI getTargetMissile(){return null;}
 @Override public WeaponAPI getWeapon(){return w;}
}
