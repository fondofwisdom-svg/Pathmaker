package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;

/** A short straight ejection followed by ordinary missile thrust and turning. */
public class PrayerGuidance implements MissileAIPlugin,GuidedMissileAI {
 private final MissileAPI m;private ShipAPI target;private float age,scan,glow;
 public PrayerGuidance(MissileAPI m,ShipAPI target){this.m=m;this.target=target;}
 public CombatEntityAPI getTarget(){return target;}
 public void setTarget(CombatEntityAPI t){if(t instanceof ShipAPI)target=(ShipAPI)t;}
 public void advance(float dt){CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||m.isFizzling()||m.isFading())return;age+=dt;glow-=dt;if(glow<=0){e.addSmoothParticle(new Vector2f(m.getLocation()),new Vector2f(m.getVelocity()),22f,.42f,.075f,new Color(255,205,65,105));glow=.035f;}m.giveCommand(ShipCommand.ACCELERATE);if(age<.65f)return;
  scan-=dt;if(!PrayerLauncher.valid(e,m.getOwner(),target)&&scan<=0){target=PrayerLauncher.nearest(e,m.getOwner(),m.getLocation(),5000);scan=.3f;}
  if(!PrayerLauncher.valid(e,m.getOwner(),target))return;
  Vector2f p=target.getLocation(),v=target.getVelocity(),q=m.getLocation();float dx=p.x-q.x,dy=p.y-q.y;float lead=Math.min(2f,(float)Math.sqrt(dx*dx+dy*dy)/Math.max(1,m.getMaxSpeed()));float angle=(float)Math.toDegrees(Math.atan2(dy+v.y*lead,dx+v.x*lead));float err=(angle-m.getFacing())%360f;if(err>180)err-=360;if(err< -180)err+=360;
  float goal=Math.max(-80,Math.min(80,err*5));float old=m.getAngularVelocity(),step=120*dt;m.setAngularVelocity(old+Math.max(-step,Math.min(step,goal-old)));
 }
}
