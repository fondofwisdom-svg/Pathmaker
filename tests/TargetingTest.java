import com.fs.starfarer.api.combat.*;
import java.lang.reflect.Method;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.weapons.answer.AnswerAI;
import pathmaker.weapons.breath.BreathAI;

public class TargetingTest {
    static ShipAPI ship(int owner, boolean fighter, boolean module, float x, boolean intersects) {
        return BugRegressionTest.proxy(ShipAPI.class, (n,a) -> {
            switch(n) {
                case "getOwner": return owner;
                case "isFighter": return fighter;
                case "isStationModule": return module;
                case "isAlive": case "isTargetable": return true;
                case "getCollisionClass": return CollisionClass.SHIP;
                case "getLocation": return new Vector2f(x, module ? 300 : 0);
                case "checkCollisionVsRay": return intersects && x <= ((Vector2f)a[1]).x ? new Vector2f(x,0) : null;
            }
            return null;
        });
    }
    public static void main(String[] args) throws Exception {
        ShipAPI source = ship(0,false,false,0,false);
        ShipAPI fighter = ship(1,true,false,50,true);
        ShipAPI module = ship(1,false,true,500,true);
        ShipAPI friendly = ship(0,false,false,100,true);
        ShipAPI miss = ship(1,false,true,400,false);
        ShipAPI far = ship(1,false,true,4000,true);
        List<ShipAPI> ships = new ArrayList<>();
        CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)-> n.equals("getShips") ? ships : n.equals("isEntityInPlay") ? true : null);
        WeaponAPI weapon = BugRegressionTest.proxy(WeaponAPI.class,(n,a)-> {
            switch(n) {case "getShip": return source; case "getLocation": case "getFirePoint": return new Vector2f(); case "getRange": return 3000f;}
            return null;
        });
        Method valid = BugRegressionTest.method(BreathAI.class,"isValidTarget",CombatEngineAPI.class,ShipAPI.class);
        BreathAI breath = new BreathAI(weapon);
        BugRegressionTest.check("Breath rejects fighter", !(Boolean)valid.invoke(breath,engine,fighter));
        BugRegressionTest.check("Breath retains hostile station module", (Boolean)valid.invoke(breath,engine,module));
        AnswerAI answer = new AnswerAI(weapon);
        Method select = BugRegressionTest.method(AnswerAI.class,"selectTarget",CombatEngineAPI.class,ShipAPI.class);
        ships.addAll(Arrays.asList(fighter,miss,module,far)); select.invoke(answer,engine,source);
        BugRegressionTest.check("Answer selects intersected module instead of fighter or off-axis center",answer.shouldFire() && answer.getTargetShip()==module);
        ships.add(friendly); select.invoke(answer,engine,source);
        BugRegressionTest.check("Answer holds fire with friendly obstruction",!answer.shouldFire());
        ships.clear(); ships.addAll(Arrays.asList(fighter,miss,far)); select.invoke(answer,engine,source);
        BugRegressionTest.check("Answer holds fire when no in-range warship intersects",!answer.shouldFire());
        System.out.println("PASS targeting suite (5 assertions)");
    }
}
