package pathmaker;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.loading.*;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;
import java.util.*;

/** Cosmetic, per-ship assemblies. Native equipped weapons still do all firing. */
public class WeaponHousings extends BaseHullMod {
 private static final String KEY="pm_housing_renderer";
 private static final String DIR="graphics/weapons/pathmaker/housings/";
 private static final String[] TOKENS={"single","burst","rapid","missile_single","missile_multi"};
 private static final float[] MUZZLE={74,72,68,58,56};
 private static final float[] RECOIL={9,6,3,4,4};
 private static boolean conventional(WeaponSlotAPI s){if(s==null || s.isBuiltIn() || s.isDecorative() || !s.isWeaponSlot())return false;try{return Integer.parseInt(s.getId().substring(s.getId().lastIndexOf(' ')+1))>=100 && (s.getWeaponType()==WeaponAPI.WeaponType.BALLISTIC||s.getWeaponType()==WeaponAPI.WeaponType.MISSILE);}catch(NumberFormatException ex){return false;}}
 private static float diameter(WeaponSlotAPI s){switch(s.getSlotSize()){case SMALL:return 16f;case MEDIUM:return 30f;default:return 40f;}}
 private static List<Vector2f> offsets(WeaponAPI w,WeaponSpecAPI s){return w.getSlot().isHardpoint()?s.getHardpointFireOffsets():w.getSlot().isHidden()?s.getHiddenFireOffsets():s.getTurretFireOffsets();}
 private static float rate(WeaponAPI w){if(w.isBeam())return Float.POSITIVE_INFINITY; WeaponSpecAPI s=w.getSpec(); if(s instanceof ProjectileWeaponSpecAPI){ProjectileWeaponSpecAPI p=(ProjectileWeaponSpecAPI)s; int n=Math.max(1,p.getBurstSize()); float cycle=Math.max(0,p.getChargeTime())+Math.max(0,p.getRefireDelay())+(n-1)*Math.max(0,p.getBurstDelay());return n/Math.max(.001f,cycle);}return 1f/Math.max(.001f,w.getCooldown());}
 private static int token(WeaponAPI w){if(w.getSlot().getWeaponType()==WeaponAPI.WeaponType.MISSILE){int n=Math.max(1,w.getSpec().getBurstSize()); List<Vector2f> o=offsets(w,w.getSpec());boolean linked=false;try{linked="LINKED".equals(String.valueOf(w.getSpec().getClass().getMethod("getBarrelModeString").invoke(w.getSpec())));}catch(Exception ignored){}return n>1 || (linked&&o!=null&&o.size()>1)?4:3;}float r=rate(w);return r<1.5f?0:r<=5f?1:2;}
 private static void hide(SpriteAPI sprite){
  if(sprite==null)return;
  // Native weapon renderer resets alpha each draw. Use an instance-local transparent texture.
  String path=DIR+"transparent.png";SpriteAPI blank=Global.getSettings().getSprite(path);
  if(sprite.getTextureId()!=blank.getTextureId()){
   float w=sprite.getWidth(),h=sprite.getHeight(),cx=sprite.getCenterX(),cy=sprite.getCenterY();
   sprite.setTexture(path);sprite.setSize(w,h);sprite.setCenter(cx,cy);
  }
  sprite.setAlphaMult(0f);
 }
 private static void replaceOffsets(WeaponAPI w, float forward){
  w.ensureClonedSpec(); WeaponSpecAPI s=w.getSpec(), original=w.getOriginalSpec();
  if(s==original)return;
  // Lists are cloned by the game, but Vector2f elements are shallow copies: replace, never mutate them.
  rewrite(s.getTurretFireOffsets(),original.getTurretFireOffsets(),forward);
  rewrite(s.getHardpointFireOffsets(),original.getHardpointFireOffsets(),forward);
  rewrite(s.getHiddenFireOffsets(),original.getHiddenFireOffsets(),forward);
  if(w.isBeam())w.updateBeamFromPoints();
 }
 private static void rewrite(List<Vector2f> local,List<Vector2f> original,float forward){if(local==null||local==original)return;for(int i=0;i<local.size();i++)local.set(i,new Vector2f(forward,0));}
 @Override public void advanceInCombat(ShipAPI ship,float amount){CombatEngineAPI e=Global.getCombatEngine();if(e==null||!ship.isAlive()||ship.isHulk()||!e.isEntityInPlay(ship))return; if(!ship.getCustomData().containsKey(KEY)){Renderer r=new Renderer(ship,e);ship.setCustomData(KEY,r);e.addLayeredRenderingPlugin(r);}}
 private static class Mount {
  final WeaponSlotAPI slot; final WeaponAPI weapon; final int token; final float scale; final SpriteAPI ring,house,barrel,other,empty; float recoil0=0,recoil1=0,lastShot=-100,lastCooldown=0; int sequence=0; boolean firedLast=false;
  Mount(WeaponSlotAPI slot,WeaponAPI weapon){this.slot=slot;this.weapon=weapon;scale=diameter(slot)/128f; if(weapon==null){token=-1;ring=house=barrel=other=null;empty=sprite("empty_"+(slot.isHardpoint()?"hardpoint":"turret")+"_"+slot.getSlotSize().name().toLowerCase(Locale.ROOT));return;}empty=null;token=token(weapon);String k=TOKENS[token];ring=sprite("ring");house=sprite(k+"_house");barrel=sprite(k+"_barrel0");other=token==1?sprite(k+"_barrel1"):null;replaceOffsets(weapon,MUZZLE[token]*scale);lastCooldown=weapon.getCooldownRemaining();hideNative();}
  void hideNative(){if(weapon==null)return;hide(weapon.getSprite());hide(weapon.getUnderSpriteAPI());hide(weapon.getBarrelSpriteAPI());hide(weapon.getGlowSpriteAPI());}
  void shot(float time){if(time-lastShot<.0001f)return;lastShot=time;if(token==1){if((sequence++&1)==0)recoil0=1;else recoil1=1;}else recoil0=1;}
  void advance(float dt,float now,boolean spawned){if(weapon==null)return;hideNative();float cooldown=weapon.getCooldownRemaining();boolean firing=weapon.isFiring()&&!weapon.isDisabled(); if(spawned||(!weapon.isBeam()&&firing&&cooldown>lastCooldown+.015f))shot(now); if(weapon.isBeam()&&firing){recoil0=.35f+.10f*(float)Math.sin(now*45); }else{float duration=token==0?.23f:token==1?.12f:token==2?.055f:.16f;recoil0=Math.max(0,recoil0-dt/duration);recoil1=Math.max(0,recoil1-dt/duration);}lastCooldown=cooldown;firedLast=firing;}
  void render(ShipAPI ship){Vector2f p=slot.computePosition(ship);if(weapon==null){if(empty!=null){empty.setAngle(slot.computeMidArcAngle(ship)-90f);empty.setNormalBlend();empty.setAlphaMult(1f);empty.renderAtCenter(p.x,p.y);}return;}p=weapon.getLocation();float angle=weapon.getCurrAngle();Color tint=weapon.isDisabled()?new Color(115,105,95):Color.WHITE;draw(ring,p,ship.getFacing(),scale,0,Color.WHITE);draw(house,p,angle,scale,0,tint);draw(barrel,p,angle,scale,recoil0*RECOIL[token]*scale,tint);if(other!=null)draw(other,p,angle,scale,recoil1*RECOIL[token]*scale,tint);}
 }
 private static SpriteAPI sprite(String id){String path=DIR+id+".png";try{Global.getSettings().loadTexture(path);}catch(java.io.IOException ex){throw new IllegalStateException(path,ex);}return Global.getSettings().getSprite(path);}
 private static void draw(SpriteAPI s,Vector2f p,float angle,float scale,float recoil,Color tint){if(s==null)return;double r=Math.toRadians(angle);s.setNormalBlend();s.setAlphaMult(1f);s.setColor(tint);s.setSize(192*scale,192*scale);s.setAngle(angle-90f);s.renderAtCenter(p.x-(float)Math.cos(r)*recoil,p.y-(float)Math.sin(r)*recoil);}
 private static class Renderer extends BaseCombatLayeredRenderingPlugin {
  final ShipAPI ship; final CombatEngineAPI engine; final ArrayList<Mount> mounts=new ArrayList<Mount>(); final Map<WeaponAPI,Mount> byWeapon=new IdentityHashMap<WeaponAPI,Mount>(); final Set<DamagingProjectileAPI> seen=Collections.newSetFromMap(new IdentityHashMap<DamagingProjectileAPI,Boolean>());
  Renderer(ShipAPI ship,CombatEngineAPI e){super(CombatEngineLayers.ABOVE_SHIPS_LAYER);this.ship=ship;engine=e;sprite("transparent");Map<String,WeaponAPI> equipped=new HashMap<String,WeaponAPI>();for(WeaponAPI w:ship.getAllWeapons())if(conventional(w.getSlot()))equipped.put(w.getSlot().getId(),w);for(WeaponSlotAPI slot:ship.getHullSpec().getAllWeaponSlotsCopy())if(conventional(slot)){try{Mount m=new Mount(slot,equipped.get(slot.getId()));mounts.add(m);if(m.weapon!=null)byWeapon.put(m.weapon,m);}catch(RuntimeException ex){System.err.println("Pathmaker housing unavailable for "+slot.getId()+": "+ex);}}}
  @Override public float getRenderRadius(){return 100000f;}
  @Override public boolean isExpired(){return !engine.isEntityInPlay(ship)||ship.isHulk();}
  @Override public void advance(float dt){if(engine.isPaused()||isExpired())return;Set<WeaponAPI> fired=Collections.newSetFromMap(new IdentityHashMap<WeaponAPI,Boolean>());Iterator<DamagingProjectileAPI> it=seen.iterator();while(it.hasNext())if(!engine.isEntityInPlay(it.next()))it.remove();for(DamagingProjectileAPI p:engine.getProjectiles())if(byWeapon.containsKey(p.getWeapon())&&seen.add(p))fired.add(p.getWeapon());for(MissileAPI p:engine.getMissiles())if(byWeapon.containsKey(p.getWeapon())&&seen.add(p))fired.add(p.getWeapon());float now=engine.getTotalElapsedTime(false);for(Mount m:mounts)m.advance(dt,now,fired.contains(m.weapon));}
  @Override public void render(CombatEngineLayers layer,ViewportAPI view){if(isExpired()||ship.isPhased())return;for(Mount m:mounts)m.render(ship);}
 }
}
