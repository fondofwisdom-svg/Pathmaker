import pathmaker.Geometry;
import org.lwjgl.util.vector.Vector2f;

public final class GeometryTest {
    private static int passed;
    private static void check(String name, float actual, float expected) {
        if (Float.isNaN(actual) || Math.abs(actual - expected) > 0.001f) {
            throw new AssertionError(name + ": expected " + expected + ", got " + actual);
        }
        System.out.println("PASS " + name);
        passed++;
    }
    public static void main(String[] args) {
        Vector2f origin = new Vector2f(0, 0);
        check("distance", Geometry.distance(origin, new Vector2f(3,4)), 5);
        check("zero distance", Geometry.distance(origin, origin), 0);
        check("north angle", Geometry.angleTo(origin, new Vector2f(0,10)), 90);
        check("south angle", Geometry.angleTo(origin, new Vector2f(0,-10)), -90);
        check("angle wrap positive", Geometry.angleDelta(350,10), 20);
        check("angle wrap negative", Geometry.angleDelta(10,350), -20);
        check("multi-turn aim error", Geometry.aimError(0, 730), 10);
        Vector2f offset = Geometry.offset(new Vector2f(2,3),90,5);
        check("offset x", offset.x, 2);
        check("offset y", offset.y, 8);
        check("clamp positive", Geometry.clamp(250,100), 100);
        check("clamp negative", Geometry.clamp(-250,100), -100);
        check("clamp within", Geometry.clamp(25,100), 25);
        System.out.println("TOTAL " + passed + " assertions passed");
    }
}
