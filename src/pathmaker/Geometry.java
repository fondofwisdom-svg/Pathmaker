package pathmaker;

import org.lwjgl.util.vector.Vector2f;

// Angle and distance maths. Game angles are degrees: 0 points right (+x), 90 up (+y), counter-clockwise.
public final class Geometry {
    // Private: static helpers only, never instantiated.
    private Geometry() {
    }

    // Straight-line distance between two points, e.g. (0,0) to (3,4) is 5.
    public static float distance(Vector2f from, Vector2f to) {
        return (float) Math.hypot(from.x - to.x, from.y - to.y);
    }

    // Direction from one point to another in degrees (-180..180), e.g. (0,0) to (0,10) is 90.
    public static float angleTo(Vector2f from, Vector2f to) {
        return (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
    }

    // Shortest signed turn between two angles (-180..180), e.g. 350 to 10 is +20; positive is counter-clockwise.
    // The +540 keeps % positive, since Java's % keeps a negative sign; fine for angles under 540 apart.
    public static float angleDelta(float fromAngle, float toAngle) {
        return ((toAngle - fromAngle + 540) % 360) - 180;
    }

    // Same result as angleDelta, written to also cope with angles several full turns apart.
    public static float aimError(float currentAngle, float desiredAngle) {
        float error = (desiredAngle - currentAngle) % 360f;
        if (error > 180) error -= 360;
        if (error < -180) error += 360;
        return error;
    }

    // New point "distance" units from origin in direction "angle", e.g. (0,0), 90, 50 gives (0,50).
    public static Vector2f offset(Vector2f origin, float angle, float distance) {
        double radians = Math.toRadians(angle);
        return new Vector2f(origin.x + (float) Math.cos(radians) * distance, origin.y + (float) Math.sin(radians) * distance);
    }

    // Keeps a value within -limit..+limit, e.g. clamp(250, 100) is 100.
    public static float clamp(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }
}
