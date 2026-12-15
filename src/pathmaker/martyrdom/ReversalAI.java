package pathmaker.martyrdom;

import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;

/** Never requests the system; only the existing retreat controller may activate it. */
public class ReversalAI implements ShipSystemAIScript {
    @Override public void init(ShipAPI ownerShip, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {}
    @Override public void advance(float amount, Vector2f missileDanger, Vector2f collisionDanger, ShipAPI target) {}
}
