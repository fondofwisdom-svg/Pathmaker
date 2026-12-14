package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;
import java.util.*;
/** Short-lived visual heat patches tracked in ship-local coordinates. No damage. */
public final class BreathHeat extends BaseEveryFrameCombatPlugin {
 private static final String KEY="pm_breath_heat_patches";
 private static final int LIMIT=32;
 private static final Random RNG=new Random();
 private float clock;
 private static class Patch {ShipAPI ship;float x,y,heat;boolean shield;Patch(ShipAPI s,float x,float y,boolean shield){ship=s;this.x=x;this.y=y;this.shield=shield;heat=1f;}}
 @SuppressWarnings("unchecked") private static List<Patch> patches(CombatEngineAPI e){Object v=e.getCustomData().get(KEY);if(v instanceof List)return (List<Patch>)v;List<Patch> p=new ArrayList<Patch>();e.getCustomData().put(KEY,p);return p;}
 public static void contact(ShipAPI s,Vector2f point,boolean shield){
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||point==null)return;
  double a=Math.toRadians(s.getFacing());float dx=point.x-s.getLocation().x,dy=point.y-s.getLocation().y;
  float x=(float)(dx*Math.cos(a)+dy*Math.sin(a)),y=(float)(-dx*Math.sin(a)+dy*Math.cos(a));
  List<Patch> all=patches(e);int count=0;Patch coolest=null;
  for(Patch p:all){if(p.ship!=s)continue;count++;if(coolest==null||p.heat<coolest.heat)coolest=p;
   if(p.shield==shield&&Math.hypot(p.x-x,p.y-y)<32){p.x=.75f*p.x+.25f*x;p.y=.75f*p.y+.25f*y;p.heat=1f;return;}}
  if(count>=LIMIT)all.remove(coolest);all.add(new Patch(s,x,y,shield));
 }
 @Override public void advance(float dt,List<InputEventAPI> events){
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||e.isCombatOver())return;
  clock+=dt;if(clock<.065f)return;float step=clock;clock=0;
  Iterator<Patch> it=patches(e).iterator();while(it.hasNext()){
   Patch p=it.next();ShipAPI s=p.ship;p.heat-=step/(p.shield?.23f:.85f);
   if(p.heat<=0||!e.isEntityInPlay(s)||!s.isAlive()||(p.shield&&(s.getShield()==null||s.getShield().isOff()))){it.remove();continue;}
   double a=Math.toRadians(s.getFacing());Vector2f pos=new Vector2f(s.getLocation());pos.translate((float)(p.x*Math.cos(a)-p.y*Math.sin(a)),(float)(p.x*Math.sin(a)+p.y*Math.cos(a)));
   Vector2f v=new Vector2f(s.getVelocity());float heat=p.heat;
   if(p.shield){if(!s.getShield().isWithinArc(pos))continue;e.addSmoothParticle(pos,v,44+22*heat,.65f*heat,.13f,new Color(255,211,95,160));e.addHitParticle(pos,v,16,.55f*heat,.09f,new Color(255,245,195,140));continue;}
   e.addSmoothParticle(pos,v,48+20*heat,.75f*heat,.19f,new Color(255,54,12,185));
   e.addSmoothParticle(pos,v,21+17*heat,.65f*heat,.13f,new Color(255,170,35,200));
   if(RNG.nextFloat()<.5f*heat){Vector2f spark=new Vector2f(v);spark.translate((RNG.nextFloat()-.5f)*110,(RNG.nextFloat()-.5f)*110);e.addHitParticle(pos,spark,3+RNG.nextFloat()*5,.8f,.2f,new Color(255,210,65,215));e.addNebulaParticle(pos,spark,18,1.5f,.05f,.4f,.23f,new Color(255,118,24,135));}
  }
 }
}
