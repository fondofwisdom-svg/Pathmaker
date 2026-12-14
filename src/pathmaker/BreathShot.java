package pathmaker;
import com.fs.starfarer.api.combat.*;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;
/** Each paid native shot becomes six independent invisible collision packets. */
public final class BreathShot implements OnFireEffectPlugin {
 private static boolean spawning;
 private static final float[] LANES={-9f,-6f,-3f,3f,6f,9f};
 private static final java.util.Random RNG=new java.util.Random();
 public void onFire(DamagingProjectileAPI p,WeaponAPI w,CombatEngineAPI e){
  if(spawning||w==null)return;
  BreathDamage.install(e);
  w.getShip().setCustomData("pm_breath_fired_"+w.getSlot().getId(),e.getTotalElapsedTime(false));
  float packet=p.getDamageAmount()/6f;
  p.setDamageAmount(packet); p.getDamage().setSoftFlux(true);
  Vector2f pos=new Vector2f(p.getLocation());
  // Native center packet plus five lanes, omit alternating outer edge for symmetry over time.
  int omit=RNG.nextBoolean()?0:5;
  spawning=true;
  try{
   for(int i=0;i<LANES.length;i++){
    if(i==omit)continue;
    float angle=w.getCurrAngle()+LANES[i]+(RNG.nextFloat()-.5f)*2f;
    CombatEntityAPI entity=e.spawnProjectile(w.getShip(),w,w.getId(),pos,angle,new Vector2f(w.getShip().getVelocity()));
    if(entity instanceof DamagingProjectileAPI){DamagingProjectileAPI q=(DamagingProjectileAPI)entity;q.setDamageAmount(packet);q.getDamage().setSoftFlux(true);}
   }
  }finally{spawning=false;}
 }
}
