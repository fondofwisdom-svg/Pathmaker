package pathmaker;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;
import java.util.*;

/** Original Pathmaker shieldbreaker: native projectile is visual only, swept collision is authoritative. */
public class LuddsAnswer implements OnFireEffectPlugin {
 private static final Color GOLD=new Color(255,157,45,255), WHITE=new Color(255,240,180,255);
 private static float armor(ShipAPI s){float total=0;for(float[] row:s.getArmorGrid().getGrid())for(float v:row)total+=v;return total;}
 private static void report(CombatEngineAPI e,String s){e.getCustomData().put("pm_penetration_report",s);}
 private static float shieldFlux(ShipAPI s,ShipAPI source,float raw){
  MutableShipStatsAPI st=s.getMutableStats();
  float flux=raw*1.5f*s.getShield().getFluxPerPointOfDamage()*st.getShieldDamageTakenMult().getModifiedValue()*st.getHighExplosiveShieldDamageTakenMult().getModifiedValue()*st.getProjectileShieldDamageTakenMult().getModifiedValue();
  if(source!=null)flux*=source.getMutableStats().getDamageToTargetShieldsMult().getModifiedValue();
  return Math.max(0,flux);
 }
 public void onFire(DamagingProjectileAPI p,WeaponAPI w,CombatEngineAPI e){
  p.setCollisionClass(CollisionClass.NONE);
  float raw=p.getDamageAmount(); if(raw<=0)raw=5000;
  report(e,"Hammer launched: custom collision active");
  e.addPlugin(new Flight(e,p,w,raw));
  CannonRecoil.start(e,w);
 }
 private static class Contact {
  ShipAPI ship; Vector2f point; boolean shield; float dist;
  Contact(ShipAPI s,Vector2f p,boolean sh,Vector2f from){ship=s;point=p;shield=sh;dist=Vector2f.sub(p,from,null).lengthSquared();}
 }
 private static Vector2f shieldHit(ShipAPI s,Vector2f from,Vector2f to){
  ShieldAPI sh=s.getShield();if(sh==null||sh.isOff()||s.getFluxTracker().isOverloadedOrVenting())return null;
  Vector2f c=sh.getLocation();float dx=to.x-from.x,dy=to.y-from.y,x=from.x-c.x,y=from.y-c.y;
  float a=dx*dx+dy*dy;if(a<.000001f)return null;
  float b=2*(x*dx+y*dy),cc=x*x+y*y-sh.getRadius()*sh.getRadius();
  float d=b*b-4*a*cc;if(d<0||cc<0)return null;
  float t=(-b-(float)Math.sqrt(d))/(2*a);if(t<0||t>1)return null;
  Vector2f q=new Vector2f(from.x+dx*t,from.y+dy*t);return sh.isWithinArc(q)?q:null;
 }
 private static class Flight extends BaseEveryFrameCombatPlugin {
  final CombatEngineAPI e;final DamagingProjectileAPI nativeShot;final ShipAPI source;final float angle,range;final Vector2f velocity;
  Vector2f pos;float damage,travel,trail;boolean finished=false;ShipAPI breached;
  final SpriteAPI sprite;
  Flight(CombatEngineAPI e,DamagingProjectileAPI p,WeaponAPI w,float raw){
   this.e=e;nativeShot=p;source=p.getSource();angle=p.getFacing();pos=new Vector2f(p.getLocation());damage=raw;
   range=w==null?1800:w.getRange();velocity=Martyrdom.point(new Vector2f(),angle,450);
   sprite=Global.getSettings().getSprite("graphics/weapons/pathmaker/flaming_hammer.png");
  }
  public void renderInWorldCoords(ViewportAPI viewport){
   if(finished)return;
   sprite.setNormalBlend();sprite.setColor(Color.WHITE);sprite.setAlphaMult(1);sprite.setSize(30,65);sprite.setAngle(angle-90);sprite.renderAtCenter(pos.x,pos.y);
  }
  public void advance(float amount,List<InputEventAPI> events){
   if(finished)return;if(e.isCombatOver()){finish();return;}if(e.isPaused()||amount<=0)return;
   // Remove the native visual only after the fire callback has returned. No native hit can occur.
   if(e.isEntityInPlay(nativeShot))e.removeEntity(nativeShot);
   try {
    float step=Math.min(450*amount,Math.max(0,range-travel));
    if(step<=0){finish();return;}
    Vector2f next=Martyrdom.point(pos,angle,step);
    Contact best=find(pos,next);
    if(best!=null){
     if(best.shield){
      ShipAPI s=best.ship;float demand=shieldFlux(s,source,damage),room=Math.max(0,s.getMaxFlux()-s.getCurrFlux());
      float excess=demand>0?Math.max(0,(demand-room)/demand):0;
      // The flux tracker is authoritative; do not invoke the native projectile collision path.
      s.getFluxTracker().increaseFlux(Math.min(demand,room),true);
      e.addHitParticle(best.point,new Vector2f(),140,1,.35f,GOLD);
      if(demand>room){
       if(!s.getFluxTracker().isOverloaded())s.getFluxTracker().beginOverloadWithTotalBaseDuration(5f);
       s.getShield().toggleOff();damage*=excess;breached=s;
       report(e,String.format(Locale.US,"Overload | demand %.0f | room %.0f | surplus %.0f HE",demand,room,damage));
       // Check the unused portion of this very same movement segment for hull contact.
       pos=best.point;Contact hull=find(pos,next);if(hull!=null&&!hull.shield){hitHull(hull);return;}
      } else {report(e,String.format(Locale.US,"Shield held | %.0f hard flux | 20 EMP arcs",demand));emp(e,s,source,best.point);finish();return;}
     } else {hitHull(best);return;}
    }
    pos=next;travel+=step;trail+=amount;if(trail>=.012f){trail=0;exhaust(e,pos,angle,velocity);}
    if(travel>=range){if(breached!=null)report(e,String.format(Locale.US,"Overload | %.0f HE remaining | trajectory missed hull",damage));finish();}
   }catch(RuntimeException ex){report(e,"Custom collision error: "+ex);ex.printStackTrace();finish();}
  }
  Contact find(Vector2f from,Vector2f to){
   Contact best=null;
   for(ShipAPI s:e.getShips()){
    if(s==source||!s.isAlive()||s.isPhased()||s.isFighter()||s.isDrone()||s.getCollisionClass()==CollisionClass.NONE||!e.isEntityInPlay(s))continue;
    if(source!=null&&s.getOwner()==source.getOwner())continue;
    if(breached!=null&&s!=breached)continue;
    Vector2f h=s.isPointInBounds(from)?new Vector2f(from):hullHit(s,from,to);
    Vector2f sh=breached==null?shieldHit(s,from,to):null;
    if(h!=null){Contact c=new Contact(s,h,false,from);if(best==null||c.dist<best.dist)best=c;}
    if(sh!=null){Contact c=new Contact(s,sh,true,from);if(best==null||c.dist<=best.dist)best=c;}
   }
   return best;
  }
  void hitHull(Contact c){
   ShipAPI s=c.ship;Vector2f inside=Martyrdom.point(c.point,angle,8);
   if(!s.isPointInBounds(inside))inside=Martyrdom.point(c.point,Martyrdom.angle(c.point,s.getLocation()),8);
   if(!s.isPointInBounds(inside))inside=new Vector2f(s.getLocation());
   float hp=s.getHitpoints(),ar=armor(s);
   e.applyDamage(s,inside,damage,DamageType.HIGH_EXPLOSIVE,0,true,false,source);
   report(e,String.format(Locale.US,"%s %.0f HE | hull -%.0f | armor -%.0f",breached!=null?"Penetrated":"Direct hit",damage,hp-s.getHitpoints(),ar-armor(s)));
   e.addHitParticle(c.point,new Vector2f(),200,1,.45f,GOLD);finish();
  }
  void finish(){finished=true;if(e.isEntityInPlay(nativeShot))e.removeEntity(nativeShot);e.removePlugin(this);}
 }
 private static void exhaust(CombatEngineAPI e,Vector2f loc,float angle,Vector2f velocity){
  Vector2f pos=Martyrdom.point(loc,angle+180,30);
  Vector2f jet=Martyrdom.point(new Vector2f(velocity),angle+180,620);
  e.addSmoothParticle(pos,jet,32,1f,.32f,new Color(255,105,20,230));
  e.addHitParticle(pos,jet,15,1f,.20f,WHITE);
  e.addSmoothParticle(pos,Martyrdom.point(jet,angle+180,100),48,.65f,.40f,GOLD);
 }
 private static Vector2f hullHit(ShipAPI target,Vector2f from,Vector2f to){
  BoundsAPI bounds=target.getExactBounds();
  if(bounds==null)return target.checkCollisionVsRay(from,to);
  bounds.update(target.getLocation(),target.getFacing());
  float dx=to.x-from.x,dy=to.y-from.y,best=Float.POSITIVE_INFINITY;
  for(BoundsAPI.SegmentAPI seg:bounds.getSegments()){
   Vector2f p=seg.getP1(),q=seg.getP2();float ex=q.x-p.x,ey=q.y-p.y;
   float den=dx*ey-dy*ex;if(Math.abs(den)<.00001f)continue;
   float ax=p.x-from.x,ay=p.y-from.y;
   float t=(ax*ey-ay*ex)/den,u=(ax*dy-ay*dx)/den;
   if(t>=0&&t<=1&&u>=0&&u<=1&&t<best)best=t;
  }
  return best==Float.POSITIVE_INFINITY?null:new Vector2f(from.x+dx*best,from.y+dy*best);
 }
 private static void emp(final CombatEngineAPI e,final ShipAPI s,final ShipAPI shooter,Vector2f point){
  final Vector2f hit=new Vector2f(point);
  final ShipAPI source=shooter;
  e.addPlugin(new BaseEveryFrameCombatPlugin(){
   int count=0;float timer=0;Random rng=new Random();
   public void advance(float a,List<InputEventAPI> events){
    if(e.isPaused())return;
    if(!s.isAlive()||!e.isEntityInPlay(s)){e.removePlugin(this);return;}
    timer+=a;
    while(timer>=.025f&&count<20){
     timer-=.025f;count++;
     List<Vector2f> points=new ArrayList<Vector2f>();
     for(WeaponAPI w:s.getAllWeapons())if(!w.isDecorative())points.add(w.getLocation());
     for(ShipEngineControllerAPI.ShipEngineAPI en:s.getEngineController().getShipEngines())points.add(en.getLocation());
     Vector2f dest=points.isEmpty()?s.getLocation():points.get(rng.nextInt(points.size()));
     // A visual arc to the chosen component plus a shield-bypassing EMP-only hit.
     e.spawnEmpArcVisual(hit,s,dest,s,5f,GOLD,WHITE);
     e.applyDamage(s,new Vector2f(dest),0,DamageType.ENERGY,100,true,false,source);
    }
    if(count>=20)e.removePlugin(this);
   }
  });
 }
}
