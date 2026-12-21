import com.fs.starfarer.api.combat.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.lwjgl.util.vector.Vector2f;

/** Simulates the native hull listener and its one-shot lifecycle. */
public final class ReleaseLockTest {
    private static int checks;
    private static void check(String name, boolean passed) {
        if (!passed) throw new AssertionError(name);
        System.out.println("PASS " + name);
        checks++;
    }
    private static class Hull {
        final float max;
        float hp;
        final ShipAPI ship;
        Hull(float max, float hp) {
            this.max = max; this.hp = hp;
            ship = BugRegressionTest.proxy(ShipAPI.class,(n,a) -> {
                switch(n) {
                    case "getMaxHitpoints": return max;
                    case "getHitpoints": return this.hp;
                    case "setHitpoints": this.hp = (Float)a[0]; break;
                }
                return null;
            });
        }
        void take(Object listener, Method hit, float damage) throws Exception {
            // Native callback is passed damage clipped to current HP; cancellation stops subtraction.
            if (!(Boolean) hit.invoke(listener,null,ship,null,Math.min(hp,damage))) {
                hp = Math.max(0,hp-damage);
            }
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> threshold = BugRegressionTest.cls("martyrdom.Martyrdom$Threshold");
        Method hit = BugRegressionTest.method(threshold,"notifyAboutToTakeHullDamage",
                Object.class,ShipAPI.class,Vector2f.class,float.class);
        Field pending = threshold.getDeclaredField("releasePending"); pending.setAccessible(true);
        Field spent = threshold.getDeclaredField("spent"); spent.setAccessible(true);
        String[] roles = {"rammer","port hunter","starboard hunter","port cargo","starboard cargo"};
        float[] maxes = {8000,3000,3000,6000,6000};
        for(int i=0;i<roles.length;i++) {
            Hull ship = new Hull(maxes[i], maxes[i]);
            Object listener = BugRegressionTest.construct(threshold,new Class<?>[0]);
            ship.take(listener,hit,maxes[i]*.5f);
            check(roles[i]+" normal damage before trigger",ship.hp==maxes[i]*.5f && !pending.getBoolean(listener));
            ship.take(listener,hit,maxes[i]);
            float held = maxes[i]*.30f;
            check(roles[i]+" lethal crossing clamps to 30%",ship.hp==held && pending.getBoolean(listener));
            for(int j=0;j<20;j++) ship.take(listener,hit,Math.max(1,held-1));
            check(roles[i]+" repeated nearly lethal and lethal hits cannot erode locked hull",ship.hp==held);
            spent.setBoolean(listener,true);
            ship.take(listener,hit,1);
            check(roles[i]+" spent listener no longer blocks damage",ship.hp==held-1);
        }
        Hull retreat = new Hull(8000,6000);
        Object listener = BugRegressionTest.construct(threshold,new Class<?>[0]);
        pending.setBoolean(listener,true); // beginRelease() sets the same flag during retreat.
        retreat.take(listener,hit,5000);
        check("retreat locks actual hull without clamping to 30%",retreat.hp==6000);
        spent.setBoolean(listener,true);
        retreat.take(listener,hit,5000);
        check("retreat listener unlocks after completion",retreat.hp==1000);
        Hull damaged = new Hull(8000,100);
        listener = BugRegressionTest.construct(threshold,new Class<?>[0]);
        damaged.take(listener,hit,5000);
        damaged.take(listener,hit,99);
        check("already low hull is never healed",damaged.hp==100);
        Class<?> controller = BugRegressionTest.cls("martyrdom.Martyrdom$Controller");
        Field delay = controller.getDeclaredField("RELEASE_DELAY"); delay.setAccessible(true);
        Field retreatDelay = controller.getDeclaredField("RETREAT_RELEASE_DELAY"); retreatDelay.setAccessible(true);
        check("normal warning duration stays 0.8 seconds",delay.getFloat(null)==.8f);
        check("retreat warning duration stays 0.12 seconds",retreatDelay.getFloat(null)==.12f);
        // Exercise the controller's real release-start path without spawning an entity.
        Class<?> stateType = BugRegressionTest.cls("martyrdom.Martyrdom$ModuleState");
        Field statesField = controller.getDeclaredField("moduleStates"); statesField.setAccessible(true);
        Field causeField = stateType.getDeclaredField("damageTriggered"); causeField.setAccessible(true);
        Method advance = BugRegressionTest.method(controller,"advanceModule",CombatEngineAPI.class,
                ShipAPI.class,ShipAPI.class,boolean.class,float.class);
        CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->null);
        Object controllerInstance = BugRegressionTest.construct(controller,new Class<?>[0]);
        MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class,
                (n,a)->n.endsWith("Mult")?new MutableStat(1f):null);
        FluxTrackerAPI flux = BugRegressionTest.proxy(FluxTrackerAPI.class,(n,a)->null);
        for (boolean damageTriggered : new boolean[]{true,false}) {
            ShipAPI module = BugRegressionTest.proxy(ShipAPI.class,(n,a)->{
                switch(n) {
                    case "getHullLevel": return damageTriggered?.3f:.8f;
                    case "getMutableStats": return stats;
                    case "getFluxTracker": return flux;
                    case "getMaxFlux": return 100f;
                    case "getLocation": return new Vector2f();
                }
                return null;
            });
            advance.invoke(controllerInstance,engine,null,module,!damageTriggered,.01f);
            Object state = ((java.util.Map<?,?>)statesField.get(controllerInstance)).get(module);
            check("controller records "+(damageTriggered?"damage":"retreat")+" release cause",
                    causeField.getBoolean(state)==damageTriggered);
            advance.invoke(controllerInstance,engine,null,module,true,.01f);
            check("pending release cause remains latched when retreat is active",
                    causeField.getBoolean(state)==damageTriggered);
        }
        Class<?> pursuit = BugRegressionTest.cls("martyrdom.Pursuit");
        Field protectionTime = pursuit.getDeclaredField("PROTECTION_TIME"); protectionTime.setAccessible(true);
        check("released damage reduction duration stays 3 seconds",protectionTime.getFloat(null)==3f);
        System.out.println("PASS ReleaseLock ("+checks+" assertions)");
    }
}
