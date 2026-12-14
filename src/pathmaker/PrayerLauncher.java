package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;

/** Fixed broadside launcher, independently timed so the doors open before the missile departs. */
public class PrayerLauncher implements EveryFrameWeaponEffectPlugin {
 static final String ID="pm_ludds_prayers";
 private static final String ART="graphics/weapons/pathmaker/prayer_";
 private float remaining=-1, animation=-1;
 private boolean fired=false;
 private int frame=-1;
 private ShipAPI target;
 private boolean loaded;
 static boolean valid(CombatEngineAPI e,int owner,ShipAPI s){return s!=null&&s.getOwner()!=owner&&s.getOwner()!=100&&s.isAlive()&&!s.isHulk()&&!s.isFighter()&&!s.isPhased()&&s.isTargetable()&&e.isEntityInPlay(s);}
 static ShipAPI nearest(CombatEngineAPI e,int owner,Vector2f pos,float range){ShipAPI best=null;float d=range*range;for(ShipAPI s:e.getShips())if(valid(e,owner,s)){float x=s.getLocation().x-pos.x,y=s.getLocation().y-pos.y,q=x*x+y*y;if(q<d){best=s;d=q;}}return best;}
 static Vector2f forward(Vector2f p,float a,float r){double v=Math.toRadians(a);return new Vector2f(p.x+(float)Math.cos(v)*r,p.y+(float)Math.sin(v)*r);}
 private void show(WeaponAPI w,int n,boolean empty){int key=n+(empty?7:0);if(frame==key)return;SpriteAPI s=w.getSprite();if(s==null)return;float x=s.getCenterX(),y=s.getCenterY(),width=s.getWidth(),height=s.getHeight();s.setTexture(ART+(empty?1:0)+"_"+n+".png");s.setSize(width,height);s.setCenter(x,y);frame=key;}
 public void advance(float dt,CombatEngineAPI e,WeaponAPI w){
  if(e==null||e.isCombatOver())return;ShipAPI s=w.getShip();if(s==null||!s.isAlive()||s.isHulk())return;
  // This fixed broadside mount intentionally does not use native aiming/firing. Native missile collision remains enabled.
  w.setForceNoFireOneFrame(true);
  float facing=s.getFacing()+w.getSlot().getAngle();w.setCurrAngle(facing);
  if(e.isPaused()||dt<=0)return;
  String hull=s.getHullSpec().getHullId();boolean detached=hull.endsWith("_released");boolean right=hull.equals("pm_transport_r")||hull.equals("pm_transport_r_released")||hull.equals("pm_trial_transport_r_released");boolean lower=w.getSlot().getId().equals("WS 061");float cycle=detached?1.5f:6f;
  if(!loaded){for(int a=0;a<=1;a++)for(int i=0;i<=6;i++)try{Global.getSettings().loadTexture(ART+a+"_"+i+".png");}catch(java.io.IOException ex){throw new IllegalStateException(ex);}loaded=true;}
  if(remaining<0){float offset=(right?1.5f:0)+(lower?3f:0);if(detached)offset*=.25f;float old=w.getCooldownRemaining();remaining=old>0?Math.min(cycle,old*(detached?.25f:1f)):offset;}
  remaining=Math.max(0,remaining-dt);
  ShipAPI parent=s.getParentStation();boolean blocked=w.isDisabled()||w.isForceDisabled()||w.isPermanentlyDisabled()||s.isHoldFire()||s.getFluxTracker().isOverloadedOrVenting()||(parent!=null&&parent.isHoldFire());
  if(blocked){animation=-1;fired=false;show(w,0,false);w.setRemainingCooldownTo(remaining);return;}
  if(animation<0){show(w,0,false);if(remaining<=0){target=nearest(e,s.getOwner(),w.getLocation(),5000f);if(target!=null){animation=0;fired=false;}}}
  if(animation>=0){animation+=dt;
   if(!fired&&animation>=.6f){
    if(!valid(e,s.getOwner(),target))target=nearest(e,s.getOwner(),w.getLocation(),5000f);
    if(target!=null){Vector2f loc=forward(w.getLocation(),facing,15f);CombatEntityAPI shot=e.spawnProjectile(s,w,ID,loc,facing,new Vector2f(s.getVelocity()));if(shot instanceof MissileAPI){MissileAPI m=(MissileAPI)shot;m.setDamageAmount(0);m.setMaxFlightTime(35);m.setMaxRange(5000);m.setMissileAI(new PrayerGuidance(m,target));Global.getSoundPlayer().playSound("pilum_lrm_fire",1f,.75f,loc,s.getVelocity());}}
    fired=true;remaining=cycle;
   }
   int n=animation<.4f?Math.min(6,Math.round(animation/.4f*6)):animation<1f?6:Math.max(0,Math.round((1.4f-animation)/.4f*6));show(w,n,fired);
   if(animation>=1.4f){animation=-1;show(w,0,false);}
  }
  // Keep displayed cooldown and detachment's existing cooldown transfer in sync with our clock.
  w.setRemainingCooldownTo(remaining);
 }
}
