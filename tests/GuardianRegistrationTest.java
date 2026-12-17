import com.fs.starfarer.api.combat.CombatEngineAPI;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import pathmaker.guardians.GuardianFormation;

public class GuardianRegistrationTest {
    public static void main(String[] args) {
        Map<String, Object> battleData = new HashMap<>();
        List<Object> plugins = new ArrayList<>();
        CombatEngineAPI engine = (CombatEngineAPI) Proxy.newProxyInstance(
                CombatEngineAPI.class.getClassLoader(), new Class<?>[]{CombatEngineAPI.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("getCustomData")) return battleData;
                    if (method.getName().equals("addPlugin")) { plugins.add(arguments[0]); return null; }
                    return null;
                });
        GuardianFormation.install(engine);
        if (plugins.size() != 1 || !(plugins.get(0) instanceof GuardianFormation))
            throw new AssertionError("Guardian controller was not installed");
        GuardianFormation.install(engine);
        if (plugins.size() != 1) throw new AssertionError("Duplicate Guardian controller");
        battleData.clear();
        plugins.clear();
        GuardianFormation.install(engine);
        if (plugins.size() != 1) throw new AssertionError("Next battle registration failed");
        System.out.println("PASS Guardian registration (3 assertions)");
    }
}
