package pathmaker.missions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import pathmaker.PathmakerShips;

// Combat plugin for pm_detach_test (added via api.addPlugin): drops one module to 30% hull every few seconds so it detaches.
// BaseEveryFrameCombatPlugin: the engine calls advance() once per combat frame.
public class DetachmentTest extends BaseEveryFrameCombatPlugin {
    // Timings in seconds of unpaused combat; the hull fraction matches the Sacrificial Architecture release threshold.
    private static final float FIRST_TRIGGER_TIME = 5f;
    private static final float TRIGGER_INTERVAL = 6f;
    private static final float TRIGGER_HULL_FRACTION = .30f;

    // Identity-based set: compares ship objects themselves, so each module is triggered only once.
    private final Set<ShipAPI> triggeredModules = Collections.newSetFromMap(new IdentityHashMap<>());
    private float elapsedTime = 0f;
    private float nextTriggerTime = FIRST_TRIGGER_TIME;

    // Counts unpaused time (amount = seconds since last frame) and, when due, sets the next module's hull to 30%.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;
        elapsedTime += amount;
        if (elapsedTime < nextTriggerTime) return;

        ShipAPI module = findUntriggeredModule(engine);
        if (module == null) return;
        triggeredModules.add(module);
        // The Martyrdom hull mod notices the low hull and performs the actual release.
        module.setHitpoints(module.getMaxHitpoints() * TRIGGER_HULL_FRACTION);
        nextTriggerTime = elapsedTime + TRIGGER_INTERVAL;
    }

    // First live, still-attached module of any live Pathmaker core that hasn't been triggered yet, or null.
    private ShipAPI findUntriggeredModule(CombatEngineAPI engine) {
        for (ShipAPI core : engine.getShips()) {
            if (!PathmakerShips.isCore(core) || !core.isAlive()) continue;
            for (ShipAPI module : core.getChildModulesCopy()) {
                if (PathmakerShips.isDetachableModule(module) && module.isAlive() && !triggeredModules.contains(module)) {
                    return module;
                }
            }
        }
        return null;
    }
}
