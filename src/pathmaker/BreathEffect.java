package pathmaker;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;
import java.util.Random;
/** Overlapping, expanding smoke and incandescent plasma, decoupled from ray rendering. */
public class BreathEffect implements EveryFrameWeaponEffectPlugin {
 private final Random random=new Random(); private float clock;
 public void advance(float dt,CombatEngineAPI e,WeaponAPI w){
  if(e==null||e.isPaused()||e.isCombatOver()||dt<=0)return;
  BreathDamage.install(e);
  Object last=w.getShip().getCustomData().get("pm_breath_fired_"+w.getSlot().getId());
  if(w.getShip().isAlive()&&!w.isDisabled()&&!w.isPermanentlyDisabled()&&last instanceof Number&&e.getTotalElapsedTime(false)-((Number)last).floatValue()<.12f){
   com.fs.starfarer.api.Global.getSoundPlayer().playLoop("pm_breath_roar",w,.85f,.55f,w.getFirePoint(0),w.getShip().getVelocity(),.10f,.18f);
  }
  clock+=dt;if(clock<.035f)return;clock%=.035f;
  for(DamagingProjectileAPI p:e.getProjectiles()){
   if(p.getWeapon()!=w||!"pm_breath_plasma".equals(p.getProjectileSpecId())||p.didDamage()||p.isFading()||random.nextFloat()>.28f)continue;
   float t=Math.min(1f,p.getElapsed());
   Vector2f pos=new Vector2f(p.getLocation()),v=new Vector2f(p.getVelocity());v.scale(.20f);
   float size=36+64*t;float jitter=5+10*t;
   pos.translate((random.nextFloat()-.5f)*jitter,(random.nextFloat()-.5f)*jitter);
   e.addNebulaParticle(pos,v,size,1.45f,.05f,.45f,.22f+random.nextFloat()*.15f,new Color(255,155+random.nextInt(75),35,155));
   e.addSmoothParticle(pos,v,size*.75f,.78f,.15f+random.nextFloat()*.08f,new Color(255,224+random.nextInt(24),115,185));
   if(random.nextFloat()<.65f)e.addNebulaSmokeParticle(pos,v,size*1.25f,1.5f,.08f,.5f,.36f,new Color(112,93,66,105));
  }
 }
}
