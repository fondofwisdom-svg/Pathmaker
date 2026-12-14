package pathmaker;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;

/** Native impact determines shield versus hull. No conventional hull/armor damage is generated. */
public class PrayerImpact implements OnHitEffectPlugin {
 private static final Color GOLD=new Color(255,210,55,255), WHITE=new Color(255,245,170,255);
 public void onHit(DamagingProjectileAPI p,CombatEntityAPI t,Vector2f point,boolean shieldHit,ApplyDamageResultAPI result,CombatEngineAPI e){
  if(!(t instanceof ShipAPI)||point==null)return;ShipAPI s=(ShipAPI)t,source=p.getSource();if(!s.isAlive()||s.getOwner()==p.getOwner())return;
  float hard=s.getHardFluxLevel();boolean pierce=!shieldHit;
  if(shieldHit&&s.getShield()!=null){MutableShipStatsAPI st=s.getMutableStats();float flux=250f*s.getShield().getFluxPerPointOfDamage()*st.getShieldDamageTakenMult().getModifiedValue()*st.getEnergyShieldDamageTakenMult().getModifiedValue()*st.getMissileShieldDamageTakenMult().getModifiedValue();if(source!=null)flux*=source.getMutableStats().getDamageToTargetShieldsMult().getModifiedValue();flux=Math.max(0,flux);float room=Math.max(0,s.getMaxFlux()-s.getCurrFlux());s.getFluxTracker().increaseFlux(Math.min(flux,room),true);if(flux>room){if(!s.getFluxTracker().isOverloaded())s.getFluxTracker().beginOverloadWithTotalBaseDuration(3f);s.getShield().toggleOff();pierce=true;}else pierce=Math.random()<hard;}
  e.addHitParticle(point,new Vector2f(),35f,1f,.2f,GOLD);
  if(pierce)e.spawnEmpArcPierceShields(source,point,s,s,DamageType.ENERGY,0f,1000f,10000f,null,7f,GOLD,WHITE);
 }
}
