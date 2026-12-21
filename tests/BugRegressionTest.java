import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

/** Executes production methods using lightweight API doubles, not a native combat engine. */
public final class BugRegressionTest {
    private static int passed;
    interface Handler { Object call(String name, Object[] args) throws Throwable; }
    static <T> T proxy(Class<T> type, Handler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (obj, method, args) -> {
            if (method.getName().equals("hashCode")) return System.identityHashCode(obj);
            if (method.getName().equals("equals")) return obj == args[0];
            Object result = handler.call(method.getName(), args == null ? new Object[0] : args);
            if (result != null) return result;
            Class<?> ret = method.getReturnType();
            if (ret == boolean.class) return false;
            if (ret == float.class) return 0f;
            if (ret == int.class) return 0;
            if (ret == double.class) return 0d;
            return null;
        }));
    }
    static Class<?> cls(String name) throws Exception { return Class.forName("pathmaker." + name); }
    static Method method(Class<?> type, String name, Class<?>... params) throws Exception { Method m=type.getDeclaredMethod(name,params);m.setAccessible(true);return m; }
    static Object construct(Class<?> type, Class<?>[] types,Object... args) throws Exception { Constructor<?> c=type.getDeclaredConstructor(types);c.setAccessible(true);return c.newInstance(args); }
    static void check(String label, boolean ok) { if (!ok) throw new AssertionError(label); System.out.println("PASS " + label); passed++; }
    static boolean near(float a,float b) { return Math.abs(a-b)<.001f; }
    static void threshold() throws Exception {
        Class<?> type=cls("martyrdom.Martyrdom$Threshold");
        Method hit=method(type,"notifyAboutToTakeHullDamage",Object.class,ShipAPI.class,Vector2f.class,float.class);
        float[] hp={200};
        ShipAPI ship=proxy(ShipAPI.class,(n,a)->{switch(n){case "getHitpoints":return hp[0];case "getMaxHitpoints":return 1000f;case "setHitpoints":hp[0]=(Float)a[0];}return null;});
        Object listener=construct(type,new Class<?>[0]);
        check("below-threshold hit cancels without healing",(Boolean)hit.invoke(listener,null,ship,null,50f)&&near(hp[0],200));
        hp[0]=400;listener=construct(type,new Class<?>[0]);
        check("crossing threshold clamps at 30 percent",(Boolean)hit.invoke(listener,null,ship,null,150f)&&near(hp[0],300));
        check("pending lethal hit cancels",(Boolean)hit.invoke(listener,null,ship,null,500f));
        check("pending nonlethal hit cancels", (Boolean)hit.invoke(listener,null,ship,null,20f) && near(hp[0],300));
    }
    static void breath() throws Exception {
        Method hull=method(cls("weapons.breath.BreathAI"),"isStarboardBreathHull",String.class);
        for(String id:new String[]{"pm_starboard","pm_starboard_released","pm_trial_starboard_released"}) check("Breath trigger "+id,(Boolean)hull.invoke(null,id));
        check("port excluded",!(Boolean)hull.invoke(null,"pm_port"));

    }
    static class Target {
        final Vector2f center; final float radius; final float hullX;
        boolean on=true, overloaded=false; float flux; final float maxFlux;
        final ShipAPI ship; final ShieldAPI shield; final FluxTrackerAPI tracker;
        Target(float x,float radius,float hullX,float maxFlux,float flux,boolean on) {
            center=new Vector2f(x,0);this.radius=radius;this.hullX=hullX;this.maxFlux=maxFlux;this.flux=flux;this.on=on;
            shield=proxy(ShieldAPI.class,(n,a)->{switch(n){case "getLocation":return center;case "getRadius":return radius;case "isOff":return !this.on;case "isWithinArc":return true;case "toggleOff":this.on=false;break;case "getFluxPerPointOfDamage":return 1f;}return null;});
            tracker=proxy(FluxTrackerAPI.class,(n,a)->{switch(n){case "isOverloadedOrVenting":case "isOverloaded":return overloaded;case "increaseFlux":this.flux+=(Float)a[0];break;case "beginOverloadWithTotalBaseDuration":overloaded=true;break;}return null;});
            MutableShipStatsAPI stats=proxy(MutableShipStatsAPI.class,(n,a)->n.endsWith("Mult")?new MutableStat(1):null);
            ship=proxy(ShipAPI.class,(n,a)->{switch(n){case "getShield":return shield;case "getFluxTracker":return tracker;case "getLocation":return center;case "getOwner":return 1;case "isAlive":return true;case "getCollisionClass":return CollisionClass.SHIP;case "getMaxFlux":return maxFlux;case "getCurrFlux":return this.flux;case "getMutableStats":return stats;case "isPointInBounds":return Math.abs(((Vector2f)a[0]).x-hullX)<10;case "checkCollisionVsRay":return ((Vector2f)a[0]).x<=hullX&&((Vector2f)a[1]).x>=hullX?new Vector2f(hullX,0):null;}return null;});
        }
    }
    static void answer() throws Exception {
        Class<?> answer=cls("weapons.answer.LuddsAnswer");
        Method intersection=method(answer,"shieldIntersection",ShipAPI.class,Vector2f.class,Vector2f.class);
        Target t=new Target(100,50,100,1000,0,true);
        Vector2f hit=(Vector2f)intersection.invoke(null,t.ship,new Vector2f(75,0),new Vector2f(110,0));
        check("point-blank inside active shield registers immediately",hit!=null&&near(hit.x,75));
        hit=(Vector2f)intersection.invoke(null,t.ship,new Vector2f(0,0),new Vector2f(110,0));
        check("outside shield intersects entry boundary",hit!=null&&near(hit.x,50));
        t.on=false;check("lowered shield not intercepted",intersection.invoke(null,t.ship,new Vector2f(0,0),new Vector2f(110,0))==null);
        Class<?> flight=cls("weapons.answer.LuddsAnswer$Flight");
        Method advance=method(flight,"advanceShell",float.class);
        // First target's shield intersects the shell, but its simulated hull is off-path. Second target must still be hit.
        Target first=new Target(100,50,1000,1000,850,true);
        Target second=new Target(220,20,220,1000,0,false);
        List<ShipAPI> ships=Arrays.asList(first.ship,second.ship);
        List<Object[]> damageCalls=new ArrayList<>();List<Object> plugins=new ArrayList<>();Map<String,Object> data=new HashMap<>();
        CombatEngineAPI engine=proxy(CombatEngineAPI.class,(n,a)->{switch(n){case "getShips":return ships;case "isEntityInPlay":return true;case "getCustomData":return data;case "applyDamage":damageCalls.add(a);break;case "addPlugin":plugins.add(a[0]);break;}return null;});
        DamagingProjectileAPI shot=proxy(DamagingProjectileAPI.class,(n,a)->n.equals("getLocation")?new Vector2f(0,0):null);
        Object instance=construct(flight,new Class<?>[]{CombatEngineAPI.class,DamagingProjectileAPI.class,WeaponAPI.class,float.class,SpriteAPI.class},engine,shot,null,1000f,null);
        advance.invoke(instance,.6f);
        check("overload occurs when flux demand exceeds room",first.overloaded&&!first.on);
        check("post-breach shell collides with second ship",damageCalls.size()==1&&damageCalls.get(0)[0]==second.ship);
        check("post-breach hull receives only surplus HE",near((Float)damageCalls.get(0)[2],900f)&&damageCalls.get(0)[3]==DamageType.HIGH_EXPLOSIVE);
        Target same=new Target(100,50,100,1000,850,true);ships.set(0,same.ship);damageCalls.clear();plugins.clear();
        instance=construct(flight,new Class<?>[]{CombatEngineAPI.class,DamagingProjectileAPI.class,WeaponAPI.class,float.class,SpriteAPI.class},engine,shot,null,1000f,null);
        advance.invoke(instance,.6f);
        check("overloaded shield allows same target hull impact",same.overloaded&&damageCalls.size()==1&&damageCalls.get(0)[0]==same.ship&&near((Float)damageCalls.get(0)[2],900));
        Target hold=new Target(100,50,100,5000,0,true);ships.set(0,hold.ship);ships.set(1,second.ship);damageCalls.clear();plugins.clear();
        instance=construct(flight,new Class<?>[]{CombatEngineAPI.class,DamagingProjectileAPI.class,WeaponAPI.class,float.class,SpriteAPI.class},engine,shot,null,1000f,null);
        advance.invoke(instance,.6f);
        check("holding shield receives flux and schedules EMP barrage only",near(hold.flux,1500)&&damageCalls.isEmpty()&&plugins.size()==1&&plugins.get(0).getClass().getSimpleName().equals("EmpArcBarrage"));
    }
    static void more() throws Exception {
        Class<?> guardianType=cls("guardians.GuardianFormation");
        Object guardianFormation=construct(guardianType,new Class<?>[0]);
        Object[][] shieldArgs={null};float[] actualRadius={0};float[] actualArc={0};
        ShieldAPI shield=proxy(ShieldAPI.class,(n,a)->{if(n.equals("setRadius"))actualRadius[0]=(Float)a[0];if(n.equals("setArc"))actualArc[0]=(Float)a[0];return null;});
        Map<String,Object> guardianData=new HashMap<>();
        ShipAPI guardian=proxy(ShipAPI.class,(n,a)->{switch(n){case "getShield":return shieldArgs[0]==null?null:shield;case "setShield":shieldArgs[0]=a;break;case "getCustomData":return guardianData;}return null;});
        method(guardianType,"configureGuardianShield",ShipAPI.class,float.class,float.class,boolean.class,float.class).invoke(guardianFormation,guardian,0f,392f,true,.1f);
        check("guardian fallback sets upkeep, efficiency, arc in proper order",shieldArgs[0]!=null&&near((Float)shieldArgs[0][1],.6f)&&near((Float)shieldArgs[0][2],.75f)&&near((Float)shieldArgs[0][3],45));
        check("guardian radius configured separately",near(actualRadius[0],410)&&near(actualArc[0],45));
        Class<?> prayerType=cls("weapons.prayers.PrayerLauncher");Object prayer=construct(prayerType,new Class<?>[0]);
        Field animation=prayerType.getDeclaredField("animationTime"),cooldown=prayerType.getDeclaredField("cooldownRemaining"),launched=prayerType.getDeclaredField("launchedThisCycle");
        animation.setAccessible(true);cooldown.setAccessible(true);launched.setAccessible(true);animation.setFloat(prayer,.5f);cooldown.setFloat(prayer,0);
        CombatEngineAPI empty=proxy(CombatEngineAPI.class,(n,a)->n.equals("getShips")?Collections.emptyList():null);
        ShipAPI launcherShip=proxy(ShipAPI.class,(n,a)->null);
        WeaponAPI launcher=proxy(WeaponAPI.class,(n,a)->n.equals("getLocation")?new Vector2f():null);
        method(prayerType,"advanceAnimation",CombatEngineAPI.class,WeaponAPI.class,ShipAPI.class,float.class,float.class,float.class).invoke(prayer,empty,launcher,launcherShip,0f,6f,.2f);
        check("Prayers lost target cancels animation without reload",near(cooldown.getFloat(prayer),0)&&animation.getFloat(prayer)<0&&!launched.getBoolean(prayer));
        Map<String,MutableStat> mutableStats=new HashMap<>();
        MutableShipStatsAPI stats=proxy(MutableShipStatsAPI.class,(n,a)->n.endsWith("Mult")?mutableStats.computeIfAbsent(n,k->new MutableStat(1)):null);
        ShipAPI failedShip=proxy(ShipAPI.class,(n,a)->n.equals("getMutableStats")?stats:null);
        Class<?> martyr=cls("martyrdom.Martyrdom");method(martyr,"setReleaseProtection",ShipAPI.class,boolean.class).invoke(null,failedShip,true);
        boolean[] removed={false};CombatEngineAPI removeEngine=proxy(CombatEngineAPI.class,(n,a)->{if(n.equals("removeEntity")&&a[0]==failedShip)removed[0]=true;return null;});
        method(martyr,"cleanupFailedRelease",CombatEngineAPI.class,ShipAPI.class).invoke(null,removeEngine,failedShip);
        check("failed-release helper clears all protection and removes ship",removed[0]&&mutableStats.values().stream().allMatch(v->near(v.getModifiedValue(),1)));
        // Check a near-carrier approach that is inside the broad envelope but clear of actual pieces.
        SpriteAPI smallSprite=proxy(SpriteAPI.class,(n,a)->n.equals("getWidth")||n.equals("getHeight")?20f:null);
        ShipAPI piece=proxy(ShipAPI.class,(n,a)->{switch(n){case "getLocation":return new Vector2f(0,200);case "getCollisionRadius":return 60f;case "getSpriteAPI":return smallSprite;case "isAlive":return true;}return null;});
        ShipAPI carrier=proxy(ShipAPI.class,(n,a)->{switch(n){case "getLocation":return new Vector2f(0,0);case "getCollisionRadius":return 60f;case "getSpriteAPI":return smallSprite;case "isAlive":return true;case "getChildModulesCopy":return Collections.singletonList(piece);}return null;});
        ShipAPI released=proxy(ShipAPI.class,(n,a)->{switch(n){case "getLocation":return new Vector2f(400,0);case "getCollisionRadius":return 20f;case "getSpriteAPI":return smallSprite;}return null;});
        Class<?> pursuitType=cls("martyrdom.Pursuit");Object pursuit=construct(pursuitType,new Class<?>[]{ShipAPI.class,ShipAPI.class,String.class,float.class},released,carrier,"pm_assault",0f);
        Method avoid=method(pursuitType,"avoidCarrier",Vector2f.class);
        Vector2f nearGoal=new Vector2f(160,0),blockedGoal=new Vector2f(-160,0);
        check("routing allows clear near-carrier approach",avoid.invoke(pursuit,nearGoal)==nearGoal);
        check("routing still detours through obstructed carrier path",avoid.invoke(pursuit,blockedGoal)!=blockedGoal);
        // Verify the listener's real pre-hit callback, not just an isolated erosion calculation.
        Class<?> breathType=cls("weapons.breath.BreathDamage");
        float[][] gridValues={{30}};ArmorGridAPI grid=proxy(ArmorGridAPI.class,(n,a)->{switch(n){case "getGrid":return gridValues;case "getCellAtLocation":return new int[]{0,0};case "getArmorValue":return gridValues[0][0];case "setArmorValue":gridValues[0][0]=(Float)a[2];break;case "getLocation":return new Vector2f();}return null;});
        ShipAPI target=proxy(ShipAPI.class,(n,a)->{switch(n){case "getArmorGrid":return grid;case "getMutableStats":return stats;case "isAlive":return true;case "getLocation":return new Vector2f();}return null;});
        Object listener=construct(breathType,new Class<?>[]{ShipAPI.class},target);
        MutableStat modifier=new MutableStat(1);float[] callbackDamage={10f};
        boolean[] fluxFlags={true,false};
        DamageAPI damage=proxy(DamageAPI.class,(n,a)->{
            switch(n) {
                case "getModifier": return modifier;
                case "getDamage": return callbackDamage[0];
                case "setSoftFlux": fluxFlags[0]=(Boolean)a[0]; break;
                case "setForceHardFlux": fluxFlags[1]=(Boolean)a[0]; break;
            }
            return null;
        });
        DamagingProjectileAPI packet=proxy(DamagingProjectileAPI.class,(n,a)->n.equals("getProjectileSpecId")?"pm_breath_plasma":n.equals("getDamageAmount")?0f:null);
        Method callback=method(breathType,"modifyDamageTaken",Object.class,CombatEntityAPI.class,DamageAPI.class,Vector2f.class,boolean.class);
        callback.invoke(listener,packet,target,damage,new Vector2f(),true);
        check("Breath shield callback applies 150 percent native damage",near(modifier.getModifiedValue(),1.5f));
        check("Breath shield callback explicitly forces hard flux",!fluxFlags[0]&&fluxFlags[1]);
        fluxFlags[0]=true; fluxFlags[1]=false;
        float[] packetAmount={0f};
        DamagingProjectileAPI firedPacket=proxy(DamagingProjectileAPI.class,(n,a)->{
            if(n.equals("getDamage")) return damage;
            if(n.equals("setDamageAmount")) packetAmount[0]=(Float)a[0];
            return null;
        });
        method(cls("weapons.breath.BreathShot"),"makePacket",DamagingProjectileAPI.class,float.class).invoke(null,firedPacket,20f/6f);
        check("Every Breath packet forces hard flux and preserves one-sixth volley damage",!fluxFlags[0]&&fluxFlags[1]&&near(packetAmount[0],20f/6f));
        callback.invoke(listener,packet,target,damage,new Vector2f(),false);
        check("Breath armor callback suppresses original hit to prevent double damage",near(modifier.getModifiedValue(),0));
        List<Object[]> replayCalls = new ArrayList<>();
        CombatEngineAPI flushEngine=proxy(CombatEngineAPI.class,(n,a)->{
            if(n.equals("isEntityInPlay")) return true;
            if(n.equals("applyDamage")) {
                replayCalls.add(a);
                callback.invoke(listener,null,target,damage,a[1],false);
                check("native replay armor multiplier",near(mutableStats.get("getArmorDamageTakenMult").getModifiedValue(),1.5f));
                check("native replay hull multiplier",near(mutableStats.get("getHullDamageTakenMult").getModifiedValue(),.25f));
            }
            return null;
        });
        callback.invoke(listener,packet,target,damage,new Vector2f(),false);
        method(breathType,"flush",CombatEngineAPI.class).invoke(listener,flushEngine);
        check("original callback damage combined into one native energy hit",replayCalls.size()==1&&near((Float)replayCalls.get(0)[2],20f)&&replayCalls.get(0)[3]==DamageType.ENERGY);
        check("no direct armor write",near(gridValues[0][0],30f));
        check("native replay clears temporary multipliers",mutableStats.values().stream().allMatch(v->near(v.getModifiedValue(),1f)));
        method(breathType,"flush",CombatEngineAPI.class).invoke(listener,flushEngine);
        check("native replay does not repeat damage",replayCalls.size()==1);

    }
    public static void main(String[] args) throws Exception {threshold();breath();answer();more();System.out.println("TOTAL "+passed+" bug regression assertions passed");}
}
