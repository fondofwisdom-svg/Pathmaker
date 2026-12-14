package pathmaker.missions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.List;
import pathmaker.PathmakerIds;

// Combat plugin for pm_range_pd (added via api.addPlugin): only Ludd's Stare may fire.
// BaseEveryFrameCombatPlugin: the engine calls advance() once per combat frame.
public class PDRange extends BaseEveryFrameCombatPlugin {
    // Disables every player-side weapon except Ludd's Stare; amount is seconds since last frame, events this frame's input.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isCombatOver()) return;
        // getShips() lists modules as separate ships, so their weapons are covered too.
        for (ShipAPI ship : engine.getShips()) {
            if (ship.getOwner() != PathmakerIds.PLAYER_OWNER) continue;
            for (WeaponAPI weapon : ship.getAllWeapons()) {
                if (PathmakerIds.STARE_WEAPON.equals(weapon.getId())) continue;
                weapon.setForceDisabled(true);
                weapon.setForceNoFireOneFrame(true);
            }
        }
    }
}
