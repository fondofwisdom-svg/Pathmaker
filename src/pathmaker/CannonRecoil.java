package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.List;

/** Visual-only recoil of the attached frontal module. */
final class CannonRecoil extends BaseEveryFrameCombatPlugin {
 private static final String BASE="graphics/ships/pathmaker/pm2_front";
 private final CombatEngineAPI engine;
 private final ShipAPI module;
 private final int[] ids=new int[7];
 private float elapsed;
 private int frame=-1;
 private CannonRecoil(CombatEngineAPI e,ShipAPI s){engine=e;module=s;}
 static void start(CombatEngineAPI e,WeaponAPI w){
  if(w==null||w.getShip()==null)return;
  try {
   for(ShipAPI m:w.getShip().getChildModulesCopy())if(m.isAlive()&&e.isEntityInPlay(m)&&"pm_assault".equals(m.getHullSpec().getHullId())){
    CannonRecoil anim=new CannonRecoil(e,m);
    for(int i=0;i<7;i++){String path=texture(i);Global.getSettings().loadTexture(path);anim.ids[i]=Global.getSettings().getSprite(path).getTextureId();}
    anim.setFrame(6);e.addPlugin(anim);break;
   }
  }catch(Exception ex){System.err.println("Pathmaker recoil: "+ex);}
 }
 private static String texture(int i){return BASE+(i==0?"":"_recoil_"+i)+".png";}
 private void setFrame(int i){
  SpriteAPI sprite=module.getSpriteAPI();
  if(frame==i&&sprite.getTextureId()==ids[i])return;
  float w=sprite.getWidth(),h=sprite.getHeight(),x=sprite.getCenterX(),y=sprite.getCenterY();
  sprite.setTexture(texture(i));sprite.setSize(w,h);sprite.setCenter(x,y);frame=i;
 }
 public void advance(float amount,List<InputEventAPI> events){
  if(!engine.isEntityInPlay(module)||!module.isAlive()||engine.isCombatOver()){engine.removePlugin(this);return;}
  if(engine.isPaused())return;
  elapsed+=amount;
  if(elapsed>=.9f){setFrame(0);engine.removePlugin(this);return;}
  int i=elapsed<.18f?6:Math.max(0,Math.min(6,(int)Math.ceil(6*(.9f-elapsed)/.72f)));
  setFrame(i);
 }
}
