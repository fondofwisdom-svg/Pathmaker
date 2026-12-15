import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import pathmaker.martyrdom.ReversalSystem;

public class PreReleaseTest {
    public static void main(String[] args) throws Exception {
        Class<?> engagement = Class.forName("pathmaker.martyrdom.EngagementPersonality");
        Method desired = engagement.getDeclaredMethod("desired", String.class, boolean.class);
        desired.setAccessible(true);
        if (!"aggressive".equals(desired.invoke(null,"steady",true))) throw new AssertionError("default AI");
        if (!"cautious".equals(desired.invoke(null,"timid",false))) throw new AssertionError("timid floor");
        if (!"steady".equals(desired.invoke(null,"cautious",false))) throw new AssertionError("cautious floor");
        for (String personality : new String[]{"steady","aggressive","reckless"}) {
            if (desired.invoke(null,personality,false) != null) throw new AssertionError("officer override: " + personality);
        }
        if (new ReversalSystem().isUsable(null,null)) throw new AssertionError("manual activation");
        int[] activations = {0};
        ShipSystemAPI system = (ShipSystemAPI) Proxy.newProxyInstance(ShipSystemAPI.class.getClassLoader(), new Class<?>[]{ShipSystemAPI.class}, (p,m,a) -> {
            if (m.getName().equals("getId")) return ReversalSystem.ID;
            if (m.getName().equals("isActive")) return activations[0] > 0;
            if (m.getName().equals("forceState")) { if (a[0] != ShipSystemAPI.SystemState.ACTIVE) throw new AssertionError(); activations[0]++; return null; }
            return null;
        });
        ShipAPI ship = (ShipAPI) Proxy.newProxyInstance(ShipAPI.class.getClassLoader(), new Class<?>[]{ShipAPI.class}, (p,m,a) -> m.getName().equals("getSystem") ? system : null);
        Method show = ReversalSystem.class.getDeclaredMethod("showActive",ShipAPI.class); show.setAccessible(true);
        show.invoke(null,ship); show.invoke(null,ship);
        if (activations[0]!=1) throw new AssertionError("activation idempotence");
        System.out.println("PASS pre-release personality and Reversal registration (8 assertions)");
    }
}
