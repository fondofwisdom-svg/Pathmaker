import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import org.lwjgl.util.vector.Vector2f;
import java.util.*;

/** Exercise the real pursuit transition with moving hull outlines and no native engine. */
public class SeparationCollisionTest {
    private static class ShipFixture {
        final Vector2f location = new Vector2f();
        final Vector2f velocity = new Vector2f();
        final MutableStat maxSpeed = new MutableStat(200);
        final List<ShipAPI> children = new ArrayList<>();
        final ShipAPI ship;
        boolean alive = true;
        CollisionClass collision = CollisionClass.NONE;
        int collisionChanges;
        ShipFixture(float x, float halfWidth, float radius) {
            location.x = x;
            List<BoundsAPI.SegmentAPI> segments = new ArrayList<>();
            BoundsAPI bounds = BugRegressionTest.proxy(BoundsAPI.class, (name, args) -> {
                if (name.equals("update")) {
                    Vector2f base = (Vector2f) args[0];
                    float h = halfWidth;
                    Vector2f[] points = {
                        new Vector2f(base.x-h, base.y-h), new Vector2f(base.x+h, base.y-h),
                        new Vector2f(base.x+h, base.y+h), new Vector2f(base.x-h, base.y+h)
                    };
                    segments.clear();
                    for (int i=0; i<4; i++) {
                        Vector2f p1 = points[i], p2 = points[(i+1)%4];
                        segments.add(BugRegressionTest.proxy(BoundsAPI.SegmentAPI.class,
                            (n,a) -> n.equals("getP1") ? p1 : n.equals("getP2") ? p2 : null));
                    }
                }
                return name.equals("getSegments") ? segments : null;
            });
            MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class,
                (n,a) -> n.equals("getMaxSpeed") ? maxSpeed : null);
            SpriteAPI sprite = BugRegressionTest.proxy(SpriteAPI.class,
                (n,a) -> n.equals("getWidth") || n.equals("getHeight") ? halfWidth*2 : null);
            ship = BugRegressionTest.proxy(ShipAPI.class, (n,a) -> {
                switch(n) {
                    case "getLocation": return location;
                    case "getVelocity": return velocity;
                    case "getExactBounds": return bounds;
                    case "getCollisionRadius": return radius;
                    case "getSpriteAPI": return sprite;
                    case "getMutableStats": return stats;
                    case "getChildModulesCopy": return children;
                    case "isAlive": return alive;
                    case "getCollisionClass": return collision;
                    case "setCollisionClass": collision=(CollisionClass)a[0]; collisionChanges++; break;
                }
                return null;
            });
        }
    }
    public static void main(String[] args) throws Exception {
        ShipFixture carrier = new ShipFixture(0,40,100);
        ShipFixture sibling = new ShipFixture(90,20,30);
        carrier.children.add(sibling.ship);
        CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,
                (n,a) -> n.equals("getShips") ? Collections.emptyList() : null);
        Global.setCombatEngine(engine);
        try {
            Class<?> pursuitClass = BugRegressionTest.cls("martyrdom.Pursuit");
            int passed = 0;
            for (String id : Arrays.asList("pm_assault","pm_port","pm_starboard","pm_transport","pm_transport_r")) {
                ShipFixture released = new ShipFixture(20,10,15);
                ShipAIPlugin ai = (ShipAIPlugin) BugRegressionTest.construct(pursuitClass,
                    new Class<?>[]{ShipAPI.class,ShipAPI.class,String.class,float.class},
                    released.ship,carrier.ship,id,0f);
                ai.advance(.01f);
                BugRegressionTest.check(id+" overlapping core remains collision-free",released.collision==CollisionClass.NONE); passed++;
                released.location.x=75;
                ai.advance(.01f);
                BugRegressionTest.check(id+" overlapping remaining module remains collision-free",released.collision==CollisionClass.NONE); passed++;
                released.location.x=128;
                BugRegressionTest.check(id+" clear while still inside navigation field",
                    !(Boolean)BugRegressionTest.method(pursuitClass,"isOutsideRoutingField").invoke(ai)); passed++;
                ai.advance(.01f);
                BugRegressionTest.check(id+" collision restored immediately without timer or routing gate",
                    released.collision==CollisionClass.SHIP); passed++;
                BugRegressionTest.check(id+" separation-only speed modifier cleared",
                    released.maxSpeed.getModifiedValue()==200f); passed++;
                int changes = released.collisionChanges;
                ai.advance(.01f);
                BugRegressionTest.check(id+" collision stays restored",released.collision==CollisionClass.SHIP &&
                    released.collisionChanges==changes); passed++;
            }
            System.out.println("PASS separation collision suite ("+passed+" assertions)");
        } finally {
            Global.setCombatEngine(null);
        }
    }
}
