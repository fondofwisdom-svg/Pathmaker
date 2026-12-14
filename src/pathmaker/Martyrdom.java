package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.HullDamageAboutToBeTakenListener;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

public class Martyrdom extends BaseHullMod {
 public static final String KEY="pm_martyrdom_controller", PROTECT="pm_release_protection";
 @Override public void advanceInCombat(ShipAPI ship,float amount){
  CombatEngineAPI e=Global.getCombatEngine(); if(e==null||e.isPaused()||!ship.isAlive())return;
  if(!e.getCustomData().containsKey(KEY)){Controller c=new Controller(); e.getCustomData().put(KEY,c);e.addPlugin(c);}
 }
 static boolean core(ShipAPI s){return "pm_pathmaker".equals(s.getHullSpec().getHullId());}
 static boolean module(ShipAPI s){String id=s.getHullSpec().getHullId();return id.equals("pm_assault")||id.equals("pm_port")||id.equals("pm_starboard")||id.equals("pm_transport")||id.equals("pm_transport_r");}
 static float dist(Vector2f a,Vector2f b){return (float)Math.hypot(a.x-b.x,a.y-b.y);}
 static float angle(Vector2f a,Vector2f b){return (float)Math.toDegrees(Math.atan2(b.y-a.y,b.x-a.x));}
 static float delta(float a,float b){return ((b-a+540)%360)-180;}
 static Vector2f point(Vector2f a,float ang,float len){double t=Math.toRadians(ang);return new Vector2f(a.x+(float)Math.cos(t)*len,a.y+(float)Math.sin(t)*len);}
 static void protect(ShipAPI s,boolean on){MutableShipStatsAPI st=s.getMutableStats();for(MutableStat m:new MutableStat[]{st.getHullDamageTakenMult(),st.getArmorDamageTakenMult(),st.getEmpDamageTakenMult(),st.getEngineDamageTakenMult(),st.getWeaponDamageTakenMult()}){if(on)m.modifyMult(PROTECT,.1f);else m.unmodify(PROTECT);}}
 static class Threshold implements HullDamageAboutToBeTakenListener {
  boolean pending=false,spent=false;
  public boolean notifyAboutToTakeHullDamage(Object source,ShipAPI ship,Vector2f point,float amount){
   if(spent)return false;
   if(pending)return amount>=ship.getHitpoints();
   if(ship.getHitpoints()-amount<=ship.getMaxHitpoints()*.30f){ship.setHitpoints(ship.getMaxHitpoints()*.30f);pending=true;return true;}
   return false;
  }
 }
 static class State {Threshold threshold=new Threshold();float timer=-1;boolean done=false;}
 public static class Controller extends BaseEveryFrameCombatPlugin {
  private final List<Pursuit> releasedShips=new ArrayList<>();
  private final Map<ShipAPI,State> states=new IdentityHashMap<>();
  private final Map<ShipAPI,EmergencyRetreat> escapes=new IdentityHashMap<>();
  private final Set<ShipAPI> retreatCommitted=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
  private static final String AUDIO_KEY="pm_retreat_audio_once";
  private void startRetreatAudio(final CombatEngineAPI e){
   if(e.getCustomData().containsKey(AUDIO_KEY))return;
   e.getCustomData().put(AUDIO_KEY,Boolean.TRUE);
   final com.fs.starfarer.api.SoundPlayerAPI audio=Global.getSoundPlayer();
   final com.fs.starfarer.api.SoundAPI sound=audio.playSound("pm_ludds_dream_retreat",1f,1f,audio.getListenerPos(),new Vector2f());
   if(sound==null)return;
   // Own a single non-looping sound handle for the entire battle, not a ship.
   e.addLayeredRenderingPlugin(new BaseCombatLayeredRenderingPlugin(){
    private boolean stopped=false;
    private void stop(){if(!stopped){stopped=true;sound.stop();}}
    @Override public void advance(float amount){
     if(e.isCombatOver()||Global.getCombatEngine()!=e){stop();return;}
     if(!sound.isPlaying()){stopped=true;return;}
     Vector2f pos=audio.getListenerPos();sound.setLocation(pos.x,pos.y);
    }
    @Override public boolean isExpired(){if(e.isCombatOver()){stop();}return stopped;}
    @Override public void cleanup(){stop();}
   });
   e.getCustomData().put(AUDIO_KEY,sound);
  }
  private void updateCargoPropulsion(CombatEngineAPI e, ShipAPI root){
   float contribution=0f;
   boolean thrust=root.getEngineController().isAccelerating() && !root.getEngineController().isFlamedOut();
   for(ShipAPI m:root.getChildModulesCopy()){
    String id=m.getHullSpec().getHullId();
    if(!id.equals("pm_transport")&&!id.equals("pm_transport_r"))continue;
    if(!m.isAlive()||m.isHulk()||!e.isEntityInPlay(m))continue;
    ShipEngineControllerAPI ec=m.getEngineController();
    if(ec==null||ec.isFlamedOut())continue;
    float total=0f, working=0f;
    for(ShipEngineControllerAPI.ShipEngineAPI nozzle:ec.getShipEngines()){
     total++;
     if(!nozzle.isDisabled()&&!nozzle.isPermanentlyDisabled()){
      working++;
      ec.setFlameLevel(nozzle.getEngineSlot(),thrust?1f:0f);
     }
    }
    if(total>0f)contribution+=working/total;
    if(thrust && working>0f){
     ec.forceShowAccelerating();
     Global.getSoundPlayer().playLoop("pm_cargo_thrust",m,1f,.18f*(working/total),m.getLocation(),root.getVelocity(),.15f,.25f);
    }
   }
   root.getMutableStats().getMaxSpeed().modifyFlat("pm_cargo_propulsion",3f*contribution);
   root.getMutableStats().getAcceleration().modifyFlat("pm_cargo_propulsion",2f*contribution);
  }
  boolean retreatOrdered(CombatEngineAPI e,ShipAPI root){
   if(root.isRetreating()||root.isDirectRetreat())return true;
   CombatTaskManagerAPI tm=e.getFleetManager(root.getOwner()).getTaskManager(root.isAlly());
   if(tm==null)return false;
   CombatFleetManagerAPI.AssignmentInfo a=tm.getAssignmentFor(root);
   return tm.isInFullRetreat() || (a!=null && a.getType()==CombatAssignmentType.RETREAT);
  }
  @Override public void advance(float amount,List<InputEventAPI> events){
   CombatEngineAPI e=Global.getCombatEngine();if(e==null)return;
   if(e.isCombatOver()){
    Object audio=e.getCustomData().get(AUDIO_KEY);
    if(audio instanceof com.fs.starfarer.api.SoundAPI){((com.fs.starfarer.api.SoundAPI)audio).stop();e.getCustomData().put(AUDIO_KEY,Boolean.TRUE);}
    return;
   }
   if(e.isPaused())return;
   // Independent of ship AI: destroyed ships may no longer receive AI frames.
   for(Iterator<Pursuit> it=releasedShips.iterator();it.hasNext();){
    Pursuit ai=it.next();
    if(ai.finished){it.remove();continue;}
    if(!ai.s.isAlive()||ai.s.isHulk()||ai.s.getHitpoints()<=0){ai.blast(e,null,false);it.remove();}
    else if(!e.isEntityInPlay(ai.s)){it.remove();}
   }
   for(ShipAPI root:new ArrayList<>(e.getShips()))if(core(root)&&root.isAlive()){
    if(retreatOrdered(e,root))retreatCommitted.add(root);
    boolean retreat=retreatCommitted.contains(root);
    if(retreat && root.getOwner()==0 && !e.getCustomData().containsKey(AUDIO_KEY)){
     try {startRetreatAudio(e);}
     catch(RuntimeException ex){System.err.println("Pathmaker retreat audio failed: "+ex);}
    }
    boolean frontPresent=false;
    for(ShipAPI m:root.getChildModulesCopy())if("pm_assault".equals(m.getHullSpec().getHullId())&&m.isAlive()&&e.isEntityInPlay(m)){frontPresent=true;break;}
    if(!frontPresent)disableCannon(root);
    for(ShipAPI m:root.getChildModulesCopy()){
     if(!module(m)||!m.isAlive())continue;
     State st=states.get(m);if(st==null){st=new State();states.put(m,st);m.addListener(st.threshold);}
     if(st.done)continue;
     if(st.timer<0&&(retreat||st.threshold.pending||m.getHullLevel()<=.30f)){
      st.timer=0;st.threshold.pending=true;protect(m,true);m.getFluxTracker().setCurrFlux(Math.max(m.getFluxTracker().getCurrFlux(),m.getMaxFlux()*.25f));m.getFluxTracker().ventFlux();
      e.addFloatingText(m.getLocation(),"MARTYR RELEASE",24,Color.ORANGE,m,1,1);
     }
     if(st.timer>=0){st.timer+=amount;m.setHoldFireOneFrame(true);if(st.timer>=(retreat?.12f:.8f)){st.done=true;try{releasedShips.add(release(e,root,m,st));}catch(RuntimeException ex){System.err.println("Pathmaker module release failed: "+ex);ex.printStackTrace();st.threshold.spent=true;m.removeListener(st.threshold);protect(m,false);}}}
    }
    updateCargoPropulsion(e,root);
    // Do not turn the core until all attached modules have been released in their original orientation.
    if(retreat){
     boolean attached=false;for(ShipAPI m:root.getChildModulesCopy())if(module(m)&&m.isAlive()){attached=true;break;}
     if(!attached){
      EmergencyRetreat escape=escapes.get(root);
      if(escape==null){escape=new EmergencyRetreat();escapes.put(root,escape);}
      escape.advance(e,root,amount);
     }
    }
   }
  }
 }
 static void disableCannon(ShipAPI root){for(WeaponAPI w:root.getAllWeapons())if("pm_ludds_answer".equals(w.getId())){w.setForceDisabled(true);w.setForceNoFireOneFrame(true);}}
 static Pursuit release(CombatEngineAPI e,ShipAPI root,ShipAPI old,State st){
  String id=old.getHullSpec().getHullId();String released=id+"_released";
  ShipVariantAPI v=old.getVariant().clone();v.setHullSpecAPI(Global.getSettings().getHullSpec(released));v.setHullVariantId(released+"_runtime");v.setSource(com.fs.starfarer.api.loading.VariantSource.REFIT);
  for(String tag:new ArrayList<>(v.getTags()))if(tag.toLowerCase(Locale.ROOT).contains("module"))v.removeTag(tag);
  FleetMemberAPI fm=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v);fm.setOwner(root.getOwner());fm.setAlly(root.isAlly());fm.setShipName(old.getHullSpec().getHullName());fm.getRepairTracker().setCR(.7f);
  Vector2f loc=new Vector2f(old.getLocation());float facing=old.getFacing()+(id.equals("pm_port")?90f:id.equals("pm_starboard")?-90f:0f);
  Map<String,WeaponAPI> original=new HashMap<>();for(WeaponAPI w:old.getAllWeapons())if(w.getSlot()!=null)original.put(w.getSlot().getId(),w);
  CombatFleetManagerAPI manager=e.getFleetManager(root.getOwner());boolean prev=manager.isSuppressDeploymentMessages();ShipAPI s;
  manager.setSuppressDeploymentMessages(true);try{s=manager.spawnFleetMember(fm,loc,facing,0f);}finally{manager.setSuppressDeploymentMessages(prev);}
  if(s==null)throw new IllegalStateException("No replacement entity");
  s.getLocation().set(loc);s.setFacing(facing);s.setCurrentCR(.7f);s.setCRAtDeployment(.7f);s.setInvalidTransferCommandTarget(true);s.setHulkChanceOverride(0f);s.setExplosionScale(.35f);s.setOwner(root.getOwner());s.setAlly(root.isAlly());s.setHoldFire(false);
  for(WeaponAPI w:s.getAllWeapons())if(w.getSlot()!=null){WeaponAPI src=original.get(w.getSlot().getId());if(src!=null&&src.getId().equals(w.getId())){if(w.usesAmmo())w.setAmmo(Math.min(w.getMaxAmmo(),src.getAmmo()));w.setRemainingCooldownTo(src.getCooldownRemaining());w.setCurrAngle(src.getCurrAngle());w.setCurrHealth(Math.min(w.getCurrHealth(),src.getCurrHealth()));if(src.isDisabled())w.disable(src.isPermanentlyDisabled());}}
  s.getFluxTracker().setCurrFlux(Math.min(s.getMaxFlux()*.95f,old.getFluxTracker().getCurrFlux()));
  protect(s,true);
  // Register the original module as lost without a damage event or destruction explosion.
  st.threshold.spent=true;old.removeListener(st.threshold);protect(old,false);
  old.setHulkChanceOverride(0);old.setExplosionScale(0f);old.setDoNotRender(true);
  old.setCollisionClass(CollisionClass.NONE);old.setHoldFire(true);
  old.setHitpoints(0f);old.setHulk(true);
  e.removeEntity(old);
  if(id.equals("pm_assault"))disableCannon(root);
  // Give the new hull a real outward impulse immediately, before the first AI frame.
  float releaseAngle=dist(root.getLocation(),loc)>1f?angle(root.getLocation(),loc):root.getFacing();
  Pursuit ai=new Pursuit(s,root,id,releaseAngle);
  s.setCollisionClass(CollisionClass.NONE);
  ai.pushAway();
  s.setShipAI(ai);
  e.addFloatingText(s.getLocation(),"RELEASED",20,Color.ORANGE,s,1,1);
  return ai;
 }
 static class Pursuit implements ShipAIPlugin {
  final ShipAPI s,root;final boolean front,cargo;final ShipwideAIFlags flags=new ShipwideAIFlags();final ShipAIConfig config=new ShipAIConfig();float age=0,scan=0;ShipAPI target;boolean finished=false,cleared=false;float flankSide=0; boolean rearCommitted=false;float fuse=-1, flashClock=0; ShipAPI impactTarget; final float launchAngle; boolean charging=false, ramAligned=false; float chargeTime=0; Vector2f priorVelocity=new Vector2f(), previousVelocity=new Vector2f();
  
  static final String SEPARATION_SPEED="pm_separation_speed";
  Pursuit(ShipAPI s,ShipAPI root,String id,float releaseAngle){this.s=s;this.root=root;front=id.equals("pm_assault");cargo=id.contains("transport");launchAngle=releaseAngle;}
  // Conservative footprint: the front sprite is considerably wider than its collision radius.
  float extent(ShipAPI ship){return Math.max(ship.getCollisionRadius(),.5f*(float)Math.hypot(ship.getSpriteAPI().getWidth(),ship.getSpriteAPI().getHeight()));}
  List<ShipAPI> parentPieces(){List<ShipAPI> pieces=new ArrayList<>();if(root.isAlive())pieces.add(root);for(ShipAPI m:root.getChildModulesCopy())if(m.isAlive()&&m!=s)pieces.add(m);return pieces;}
  float envelope(){float r=0;for(ShipAPI p:parentPieces())r=Math.max(r,dist(root.getLocation(),p.getLocation())+extent(p));return r;}
  boolean clearOfParent(){for(ShipAPI p:parentPieces())if(dist(s.getLocation(),p.getLocation())<extent(s)+extent(p)+35f)return false;return true;}
  // Use the same conservative outer envelope for release and later routing.
  // A per-piece overlap test alone can clear a module while still inside the routing field.
  float routingRadius(){return envelope()+extent(s)+65f;}
  boolean outsideRoutingField(){return !root.isAlive() || dist(root.getLocation(),s.getLocation())>=routingRadius()+110f;}
  void pushAway(){
   float out=dist(root.getLocation(),s.getLocation())>1?angle(root.getLocation(),s.getLocation()):launchAngle;
   float speed=cargo?145:front?245:220;
   Vector2f velocity=point(new Vector2f(root.getVelocity()),out,speed);
   // The retreating carrier can outrun a cargo module's normal top speed.
   // Permit the release impulse plus carrier velocity until clearance, then remove the modifier.
   MutableStat maxSpeed=s.getMutableStats().getMaxSpeed();
   maxSpeed.unmodify(SEPARATION_SPEED);
   maxSpeed.modifyFlat(SEPARATION_SPEED,Math.max(0f,velocity.length()+25f-maxSpeed.getModifiedValue()));
   s.getVelocity().set(velocity);
  }
  Vector2f avoidParent(Vector2f goal){
   if(!root.isAlive())return goal;
   Vector2f center=root.getLocation(),pos=s.getLocation();float radius=routingRadius();
   float d=dist(center,pos),bearing=angle(center,pos),toward=angle(center,goal);
   // If a straight-line charge would cut through the carrier, route around its outside.
   float vx=goal.x-pos.x,vy=goal.y-pos.y,len=vx*vx+vy*vy;
   float t=len>0?Math.max(0,Math.min(1,((center.x-pos.x)*vx+(center.y-pos.y)*vy)/len)):0;
   float closest=dist(center,new Vector2f(pos.x+t*vx,pos.y+t*vy));
   if(d<radius || closest<radius){
    if(d<radius-15f)return point(center,bearing,radius+110f);
    float turn=delta(bearing,toward);float step=turn>=0?45f:-45f;
    if(Math.abs(turn)<20f)step=turn>=0?70f:-70f;
    return point(center,bearing+step,radius+125f);
   }
   return goal;
  }
  void preventParentImpact(float dt){
   // A steering command alone cannot stop a fast rammer with poor turn rate.
   // Remove inward relative velocity only when its predicted path approaches a parent piece.
   for(ShipAPI p:parentPieces()){
    Vector2f pos=s.getLocation(),c=p.getLocation(),v=s.getVelocity(),pv=p.getVelocity();
    float dx=pos.x-c.x,dy=pos.y-c.y,d=(float)Math.hypot(dx,dy);if(d<.01f)continue;
    float nx=dx/d,ny=dy/d,rvx=v.x-pv.x,rvy=v.y-pv.y;
    float safe=extent(s)+extent(p)+25f;float inward=rvx*nx+rvy*ny;
    float horizon=Math.max(.35f,dt*2f);float predicted=(float)Math.hypot(dx+rvx*horizon,dy+rvy*horizon);
    if(inward<0 && (d<safe+25f||predicted<safe)){v.x-=inward*nx;v.y-=inward*ny;}
   }
  }
  public void advance(float dt){
   CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||finished||!s.isAlive())return;age+=dt;flags.advance(dt);
   previousVelocity.set(priorVelocity);priorVelocity.set(s.getVelocity());
   if(age>=3f)protect(s,false);
   if(!cleared){
    if(age<.65f || !clearOfParent() || !outsideRoutingField()){
     // Do not allow movement commands or target routing to interfere with separation.
     s.setCollisionClass(CollisionClass.NONE);
     s.blockCommandForOneFrame(ShipCommand.DECELERATE);
     s.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
     s.setShipTarget(null);
     pushAway();s.setHoldFireOneFrame(true);return;
    }
    cleared=true;
    s.getMutableStats().getMaxSpeed().unmodify(SEPARATION_SPEED);
    s.setCollisionClass(CollisionClass.SHIP);
   }
   preventParentImpact(dt);
   if(fuse>=0){
    fuse-=dt;
    if(front){
     // Continue normal forward thrust; never pin or teleport the ship.
     s.giveCommand(ShipCommand.ACCELERATE,null,0);
     if(charging)s.getMutableStats().getMaxSpeed().modifyFlat("pm_ram_charge",400f);
    }
    if(cargo){
     flashClock-=dt;
     if(flashClock<=0){flashClock=.16f;e.addHitParticle(new Vector2f(s.getLocation()),new Vector2f(s.getVelocity()),s.getCollisionRadius()*2.2f,1f,.13f,new Color(255,60,25));}
     if(((int)(fuse*12))%2==0)s.setJitter(this,new Color(255,65,20,180),1f,5,5f);
    }
    if(fuse<=0){detonate(e,front?impactTarget:null,true);return;}
    if(front)return;
   }
   scan-=dt;
   if(!valid(target)||scan<=0){
    scan=.7f;
    // Commit during the final approach; otherwise periodically reconsider the best target.
    boolean committed=valid(target)&&dist(s.getLocation(),target.getLocation())<=s.getCollisionRadius()+target.getCollisionRadius()+(cargo?260f:180f);
    if(!committed&&!charging){ShipAPI next=choose(e);if(next!=target){target=next;flankSide=0;rearCommitted=false;ramAligned=false;}}
   }
   if(fuse<0&&age>100f){detonate(e,null,false);return;}
   if(!valid(target)){ramAligned=false;charging=false;s.getMutableStats().getMaxSpeed().unmodify("pm_ram_charge");target=choose(e);if(!valid(target)){s.giveCommand(ShipCommand.DECELERATE,null,0);return;}}
   s.setShipTarget(target);
   for(WeaponGroupAPI g:s.getWeaponGroupsCopy())if(!g.isAutofiring())g.toggleOn();
   float d=dist(s.getLocation(),target.getLocation());float reach=s.getCollisionRadius()+target.getCollisionRadius();
   if(front){
    // Brake, point, then accelerate. Do not carry the separation impulse sideways.
    if(age>1.2f && clearOfParent() && detectRamContact(e))return;
    Vector2f goal=avoidParent(target.getLocation());
    boolean direct=goal==target.getLocation() || dist(goal,target.getLocation())<1f;
    float aim=angle(s.getLocation(),goal), error=delta(s.getFacing(),aim);
    Vector2f v=s.getVelocity();
    float maxTurn=Math.max(0f,Math.min(36f,s.getMutableStats().getMaxTurnRate().getModifiedValue()));
    float turn=Math.max(-maxTurn*dt,Math.min(maxTurn*dt,error));
    s.setAngularVelocity(0f);
    s.setFacing(s.getFacing()+turn);
    error=delta(s.getFacing(),aim);
    float gap=d-reach;
    // Hysteresis: begin only within 2 degrees, stop and realign beyond 7.
    if(Math.abs(error)>7f || (charging&&!direct))ramAligned=false;
    if(!ramAligned){
     if(charging){charging=false;s.getMutableStats().getMaxSpeed().unmodify("pm_ram_charge");if(s.getSystem()!=null&&s.getSystem().isActive())s.getSystem().deactivate();}
     s.blockCommandForOneFrame(ShipCommand.ACCELERATE);
     s.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
     float speed=v.length(), brake=Math.max(0f,speed-450f*dt);
     if(speed>0f)v.scale(brake/speed);
     if(Math.abs(error)<=2f && brake<=12f){ramAligned=true;v.set(0f,0f);}
     else {preventParentImpact(dt);return;}
    }
    if(!charging && direct && gap<600f && Math.abs(error)<=2f && outsideRoutingField()){
     charging=true;chargeTime=0;s.useSystem();
     e.addFloatingText(s.getLocation(),"BURN DRIVE",24,Color.ORANGE,s,1,1);
    }
    if(charging){chargeTime+=dt;s.getMutableStats().getMaxSpeed().modifyFlat("pm_ram_charge",400f);}
    // Native thrust, velocity and collision response; do not reset velocity each frame.
    s.giveCommand(ShipCommand.ACCELERATE,null,0);
    preventParentImpact(dt);
    if(charging){
     Vector2f nozzle=point(s.getLocation(),s.getFacing()+180,64);
     e.addHitParticle(nozzle,point(new Vector2f(v),s.getFacing()+180,500),65,1f,.15f,new Color(255,180,90));
    }
    return;
   }
   Vector2f rear=point(target.getLocation(),target.getFacing()+180,target.getCollisionRadius()+s.getCollisionRadius()+130);
   Vector2f goal=target.getLocation();boolean behind=Math.abs(delta(target.getFacing()+180,angle(target.getLocation(),s.getLocation())))<65;
   if(!front&&!cargo&&behind)rearCommitted=true;
   if(!front&&!cargo&&!rearCommitted){ // move around the flank before attempting rear contact
    if(flankSide==0)flankSide=delta(target.getFacing(),angle(target.getLocation(),s.getLocation()))>=0?1:-1;
    float side=flankSide;
    float offset=target.getCollisionRadius()+s.getCollisionRadius()+180;
    goal=point(target.getLocation(),target.getFacing()+side*120,offset);
    if(Math.abs(delta(target.getFacing()+180,angle(target.getLocation(),s.getLocation())))<100)goal=rear;
   }
   goal=avoidParent(goal);
   float bearing=angle(s.getLocation(),goal);float error=delta(s.getFacing(),bearing);
   if(!front&&!cargo){
    // Proportional steering with angular speed braking; no alternating turn commands.
    float desired=Math.max(-220f,Math.min(220f,error*5f));
    float old=s.getAngularVelocity();float step=600f*dt;
    s.setAngularVelocity(old+Math.max(-step,Math.min(step,desired-old)));
    if(Math.abs(error)<25f)s.giveCommand(ShipCommand.ACCELERATE,null,0);
    else s.giveCommand(ShipCommand.DECELERATE,null,0);
    // Reduce lateral drift while turning toward the chosen approach.
    Vector2f v=s.getVelocity();float a=(float)Math.toRadians(s.getFacing());
    float nx=-(float)Math.sin(a),ny=(float)Math.cos(a),lateral=v.x*nx+v.y*ny;
    float damp=Math.min(1f,dt*4f);v.x-=nx*lateral*damp;v.y-=ny*lateral*damp;
    preventParentImpact(dt);
   }else{
    if(error>2)s.giveCommand(ShipCommand.TURN_LEFT,null,0);else if(error< -2)s.giveCommand(ShipCommand.TURN_RIGHT,null,0);
    if(Math.abs(error)<(front?55:65))s.giveCommand(ShipCommand.ACCELERATE,null,0);else s.giveCommand(ShipCommand.DECELERATE,null,0);
   }
   if(fuse<0 && cleared && age>1.2f && clearOfParent()){
    // proximity checked against enemy hull/shield surface, not center alone
    for(ShipAPI enemy:new ArrayList<>(e.getShips()))if(valid(enemy)){
     float r=s.getCollisionRadius()+enemy.getCollisionRadius();
     if(front){
      if(hullContact(enemy)){impact(e,enemy);return;}
      continue;
     }
     if(cargo ? dist(s.getLocation(),enemy.getLocation())<=r+180 : (shieldContact(enemy)||hullContact(enemy))){
      if(cargo){impactTarget=enemy;fuse=1.25f;flashClock=0;return;}
      detonate(e,enemy,true);return;
     }
    }
   }
  }
  // True polygon-to-polygon contact, with a small physics tolerance.
  boolean hullContact(ShipAPI enemy){return hullContactAt(enemy,s.getLocation());}
  boolean hullContactAt(ShipAPI enemy,Vector2f pos){
   if(dist(pos,enemy.getLocation())>extent(s)+extent(enemy)+12f)return false;
   BoundsAPI a=s.getExactBounds(), b=enemy.getExactBounds();
   if(a==null||b==null)return dist(pos,enemy.getLocation())<=s.getCollisionRadius()+enemy.getCollisionRadius()+2f;
   a.update(pos,s.getFacing());b.update(enemy.getLocation(),enemy.getFacing());
   try {
   if(a.getSegments().isEmpty()||b.getSegments().isEmpty())return dist(pos,enemy.getLocation())<=s.getCollisionRadius()+enemy.getCollisionRadius()+2f;
   for(BoundsAPI.SegmentAPI x:a.getSegments())for(BoundsAPI.SegmentAPI y:b.getSegments()){
    Vector2f p=x.getP1(),q=x.getP2(),r=y.getP1(),t=y.getP2();
    if(java.awt.geom.Line2D.linesIntersect(p.x,p.y,q.x,q.y,r.x,r.y,t.x,t.y))return true;
    if(java.awt.geom.Line2D.ptSegDistSq(p.x,p.y,q.x,q.y,r.x,r.y)<=36 ||
       java.awt.geom.Line2D.ptSegDistSq(p.x,p.y,q.x,q.y,t.x,t.y)<=36 ||
       java.awt.geom.Line2D.ptSegDistSq(r.x,r.y,t.x,t.y,p.x,p.y)<=36 ||
       java.awt.geom.Line2D.ptSegDistSq(r.x,r.y,t.x,t.y,q.x,q.y)<=36)return true;
   }
   // Containment also counts as contact if a fast hull has crossed an entire boundary.
   // Ray parity works even when segment order is not guaranteed.
   return inside(a.getSegments(),b.getSegments().get(0).getP1())||inside(b.getSegments(),a.getSegments().get(0).getP1());
   } finally {a.update(s.getLocation(),s.getFacing());}
  }
  boolean inside(List<BoundsAPI.SegmentAPI> segs,Vector2f p){
   boolean in=false;for(BoundsAPI.SegmentAPI seg:segs){Vector2f a=seg.getP1(),b=seg.getP2();if((a.y>p.y)!=(b.y>p.y)&&p.x<(b.x-a.x)*(p.y-a.y)/(b.y-a.y)+a.x)in=!in;}return in;
  }
  boolean detectRamContact(CombatEngineAPI e){
   for(ShipAPI enemy:e.getShips())if(valid(enemy)){
    if(hullContact(enemy)||shieldContact(enemy)){impact(e,enemy);return true;}
   }return false;
  }
  boolean shieldContact(ShipAPI enemy){
   ShieldAPI sh=enemy.getShield();if(sh==null||!sh.isOn())return false;
   Vector2f c=sh.getLocation();float r=sh.getRadius();
   if(dist(c,s.getLocation())>r+extent(s)+8f)return false;
   BoundsAPI bounds=s.getExactBounds();if(bounds==null)return false;
   bounds.update(s.getLocation(),s.getFacing());
   for(BoundsAPI.SegmentAPI seg:bounds.getSegments()){
    Vector2f a=seg.getP1(),b=seg.getP2();float dx=b.x-a.x,dy=b.y-a.y,len=dx*dx+dy*dy;
    float t=len>0?Math.max(0f,Math.min(1f,((c.x-a.x)*dx+(c.y-a.y)*dy)/len)):0f;
    Vector2f q=new Vector2f(a.x+t*dx,a.y+t*dy);
    if(dist(c,q)<=r+6f && sh.isWithinArc(point(c,angle(c,q),Math.max(1f,r-1f))))return true;
   }return false;
  }
  // Use actual hull geometry, not the broad collision radius, for damage locations.
  Vector2f damagePoint(ShipAPI enemy,Vector2f source){
   ShieldAPI sh=enemy.getShield();
   if(sh!=null&&sh.isOn()){
    Vector2f q=point(sh.getLocation(),angle(sh.getLocation(),source),Math.max(0,sh.getRadius()-2));
    if(sh.isWithinArc(q))return q;
   }
   Vector2f ray=point(enemy.getLocation(),angle(enemy.getLocation(),source),enemy.getCollisionRadius()+100f);
   Vector2f hit=enemy.checkCollisionVsRay(ray,enemy.getLocation());
   if(hit!=null)return point(hit,angle(hit,enemy.getLocation()),5f);
   return new Vector2f(enemy.getLocation());
  }
  void impact(CombatEngineAPI e,ShipAPI enemy){
   // Collision damage, displacement and shield interaction are left to the engine.
   // Start a single fuse on contact; keep native thrust active until detonation.
   if(fuse>=0)return;
   impactTarget=enemy;fuse=.15f;
   e.addFloatingText(s.getLocation(),"CONTACT - 0.15s",20,Color.ORANGE,s,1,1);
  }
  boolean valid(ShipAPI t){return t!=null&&t.isAlive()&&!t.isFighter()&&!t.isDrone()&&t.getOwner()!=s.getOwner()&&t.getOwner()!=100&&!t.isPhased();}
  int tier(ShipAPI t){return t.getHullSize()==ShipAPI.HullSize.CAPITAL_SHIP?4:t.getHullSize()==ShipAPI.HullSize.CRUISER?3:t.getHullSize()==ShipAPI.HullSize.DESTROYER?2:1;}
  ShipAPI choose(CombatEngineAPI e){
   List<ShipAPI> candidates=new ArrayList<>();for(ShipAPI t:e.getShips())if(valid(t))candidates.add(t);
   ShipAPI best=null;int bestCount=-1;float bestDistance=Float.MAX_VALUE;
   for(ShipAPI t:candidates){
    float d=Math.max(0,dist(s.getLocation(),t.getLocation())-t.getCollisionRadius());
    boolean better=false;
    if(front){
     better=best==null||tier(t)>tier(best)||(tier(t)==tier(best)&&(t.getMaxHitpoints()>best.getMaxHitpoints()||(t.getMaxHitpoints()==best.getMaxHitpoints()&&d<bestDistance)));
    }else if(cargo){
     // Estimate the number of hulls in the blast around this candidate's near edge.
     float bearing=angle(t.getLocation(),s.getLocation());
     Vector2f center=point(t.getLocation(),bearing,t.getCollisionRadius()+s.getCollisionRadius()+180f);
     int count=0;for(ShipAPI other:candidates)if(Math.max(0,dist(center,other.getLocation())-other.getCollisionRadius())<=850f)count++;
     better=best==null||count>bestCount||(count==bestCount&&d<bestDistance);
     if(better)bestCount=count;
    }else better=best==null||d<bestDistance;
    if(better){best=t;bestDistance=d;}
   }
   return best;
  }
  void blast(CombatEngineAPI e,ShipAPI hit,boolean contact){
   if(finished)return;finished=true;protect(s,false);
   Vector2f p=new Vector2f(s.getLocation());
   float radius=cargo?850:front?400:275;
   float power=cargo?20000:front?12500:7500;
   if(!contact)power*=cargo?.75f:front?.4f:.6f;
   e.spawnExplosion(p,new Vector2f(),new Color(255,145,55),radius*2,cargo?1.4f:.9f);
   e.addHitParticle(p,new Vector2f(),radius*1.3f,1f,.35f,new Color(255,235,175));
   for(int i=0;i<(cargo?24:12);i++){
    float a=i*137.5f;Vector2f q=point(p,a,radius*(.18f+(i%5)*.10f));
    e.spawnExplosion(q,point(new Vector2f(),a,35f),new Color(255,110+(i%4)*25,40),radius*(cargo?.55f:.4f),.55f+(i%4)*.18f);
    e.addSmokeParticle(q,point(new Vector2f(),a,45f),radius*.3f,.65f,1.6f,new Color(95,75,65,150));
   }
   e.playShipExplosionSound(s);
   for(ShipAPI enemy:new ArrayList<>(e.getShips()))if(valid(enemy)){
    float d=Math.max(0,dist(p,enemy.getLocation())-enemy.getCollisionRadius());
    if(enemy==hit||d<=radius){Vector2f hp=damagePoint(enemy,p);float falloff=d<=radius*.4f?1f:1f-.65f*Math.min(1f,(d-radius*.4f)/(radius*.6f));e.applyDamage(enemy,hp,power*falloff,DamageType.HIGH_EXPLOSIVE,0,false,false,s);}
   }
  }
  void detonate(CombatEngineAPI e,ShipAPI hit,boolean contact){
   if(finished)return;blast(e,hit,contact);
   s.setExplosionScale(.35f);s.setHitpoints(1);e.applyDamage(s,new Vector2f(s.getLocation()),1000000,DamageType.ENERGY,0,true,false,null);if(s.isAlive())s.setHitpoints(0);
  }
  public void setDoNotFireDelay(float f){} public void forceCircumstanceEvaluation(){scan=0;}public boolean needsRefit(){return false;}public ShipwideAIFlags getAIFlags(){return flags;}public void cancelCurrentManeuver(){}public ShipAIConfig getConfig(){return config;}
 }
}
