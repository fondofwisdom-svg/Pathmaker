package pathmaker.missions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import org.lwjgl.input.Keyboard;
import pathmaker.PathmakerIds;

// Combat plugin for pm_module_mount_test (added via api.addPlugin): lines up six trial hulls and four sturdy targets.
// BaseEveryFrameCombatPlugin: the engine calls advance() once per combat frame.
public class ModuleMountRange extends BaseEveryFrameCombatPlugin {
    // Trial hull ids in F8 cycling and grid order (0-2 bottom row, 3-5 top row).
    private static final String[] TRIAL_HULL_ORDER = {
            "pm_trial_pathmaker",
            "pm_trial_assault_released",
            "pm_trial_port_released",
            "pm_trial_starboard_released",
            "pm_trial_transport_released",
            "pm_trial_transport_r_released"
    };
    // Target variant ids; the index picks each target's corner of the ring.
    private static final String[] TARGET_VARIANT_ORDER = {
            "pm_range_lasher",
            "pm_range_hammerhead",
            "pm_range_eagle",
            "pm_range_onslaught"
    };
    // Commands (the inputs a pilot or AI gives a ship) blocked on ships that must hold still.
    private static final ShipCommand[] BLOCKED_COMMANDS = {
            ShipCommand.ACCELERATE,
            ShipCommand.ACCELERATE_BACKWARDS,
            ShipCommand.STRAFE_LEFT,
            ShipCommand.STRAFE_RIGHT,
            ShipCommand.TURN_LEFT,
            ShipCommand.TURN_RIGHT,
            ShipCommand.FIRE,
            ShipCommand.USE_SYSTEM
    };
    private static final String DAMAGE_MODIFIER_ID = "pm_mount_range";
    private static final float TARGET_DAMAGE_TAKEN_MULT = .001f;
    private static final float TRIAL_COLUMN_SPACING = 420f;
    private static final float TRIAL_ROW_OFFSET = 230f;
    private static final float TARGET_RING_RADIUS = 1250f;

    private final Set<ShipAPI> placedShips = Collections.newSetFromMap(new IdentityHashMap<>());

    // Each unpaused frame: place new ships, freeze targets, handle F8 (switch ship) and F9 (refill), and hold idle trial ships.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;

        List<ShipAPI> trialShips = new ArrayList<>();
        for (ShipAPI ship : new ArrayList<>(engine.getShips())) {
            if (!isLive(engine, ship)) continue;
            int trialIndex = trialIndex(ship);
            if (ship.getOwner() == PathmakerIds.PLAYER_OWNER && trialIndex >= 0) {
                trialShips.add(ship);
                if (placedShips.add(ship)) placeTrialShip(ship, trialIndex);
            } else if (ship.getOwner() == PathmakerIds.ENEMY_OWNER && targetIndex(ship) >= 0) {
                if (placedShips.add(ship)) placeTarget(ship, targetIndex(ship));
                holdStill(ship);
                ship.setHoldFire(true);
                if (ship.getShield() != null) ship.getShield().toggleOff();
            }
        }
        trialShips.sort(Comparator.comparingInt(ModuleMountRange::trialIndex));

        // consume() marks a key as handled so the game ignores it.
        ShipAPI playerShip = engine.getPlayerShip();
        for (InputEventAPI event : events) {
            if (event.isConsumed() || !event.isKeyDownEvent() || event.isRepeat()) continue;
            if (event.getEventValue() == Keyboard.KEY_F8 && !trialShips.isEmpty()) {
                event.consume();
                // Next deployed trial ship, wrapping round; indexOf is -1 when piloting none, which gives the first.
                ShipAPI nextShip = trialShips.get((trialShips.indexOf(playerShip) + 1) % trialShips.size());
                if (nextShip != playerShip) {
                    engine.setPlayerShipExternal(nextShip);
                    playerShip = engine.getPlayerShip();
                }
            } else if (event.getEventValue() == Keyboard.KEY_F9 && playerShip != null && trialIndex(playerShip) >= 0) {
                event.consume();
                refillAmmoAndClearFlux(playerShip);
            }
        }

        // Only the piloted trial ship may move and fire.
        for (ShipAPI trialShip : trialShips) {
            boolean controlled = trialShip == playerShip;
            trialShip.setHoldFire(!controlled);
            if (controlled) continue;
            holdStill(trialShip);
            for (WeaponAPI weapon : trialShip.getAllWeapons()) weapon.setForceNoFireOneFrame(true);
        }
        if (playerShip != null && trialIndex(playerShip) >= 0) {
            engine.maintainStatusForPlayerShip("pm_module_range", null, "Module Weapon Trial", "F8: next deployed ship | F9: ammo & flux", false);
        }
    }

    // Puts a trial ship in its slot of a 3x2 grid around the map centre, facing up.
    private static void placeTrialShip(ShipAPI ship, int trialIndex) {
        float x = (trialIndex % 3 - 1) * TRIAL_COLUMN_SPACING;
        float y = (trialIndex / 3 == 0 ? -TRIAL_ROW_OFFSET : TRIAL_ROW_OFFSET);
        ship.getLocation().set(x, y);
        ship.getVelocity().set(0, 0);
        ship.setFacing(90f);
    }

    // Puts a target on a ring diagonal facing the centre, strips its AI and weapons, and makes it nearly damage-proof.
    private static void placeTarget(ShipAPI ship, int targetIndex) {
        double angle = Math.toRadians(targetIndex * 90 + 45);
        ship.getLocation().set((float) Math.cos(angle) * TARGET_RING_RADIUS, (float) Math.sin(angle) * TARGET_RING_RADIUS);
        ship.setFacing(targetIndex * 90 + 225);
        ship.setShipAI(null);
        MutableShipStatsAPI stats = ship.getMutableStats();
        stats.getHullDamageTakenMult().modifyMult(DAMAGE_MODIFIER_ID, TARGET_DAMAGE_TAKEN_MULT);
        stats.getArmorDamageTakenMult().modifyMult(DAMAGE_MODIFIER_ID, TARGET_DAMAGE_TAKEN_MULT);
        for (WeaponAPI weapon : ship.getAllWeapons()) weapon.setForceDisabled(true);
    }

    // F9: refills every ammo-using weapon and empties the ship's flux.
    private static void refillAmmoAndClearFlux(ShipAPI ship) {
        for (WeaponAPI weapon : ship.getAllWeapons()) {
            if (weapon.usesAmmo()) weapon.setAmmo(weapon.getMaxAmmo());
        }
        ship.getFluxTracker().setHardFlux(0);
        ship.getFluxTracker().setCurrFlux(0);
    }

    // Stops the ship and blocks its movement, fire and system commands for this frame.
    private static void holdStill(ShipAPI ship) {
        ship.getVelocity().set(0, 0);
        ship.setAngularVelocity(0);
        for (ShipCommand command : BLOCKED_COMMANDS) ship.blockCommandForOneFrame(command);
    }

    // True for a living ship that is still on the battlefield (not a wreck, not retreated).
    private static boolean isLive(CombatEngineAPI engine, ShipAPI ship) {
        return ship.isAlive() && !ship.isHulk() && engine.isEntityInPlay(ship);
    }

    // Position of the ship's hull in TRIAL_HULL_ORDER, or -1 if it isn't a trial ship.
    private static int trialIndex(ShipAPI ship) {
        return indexOf(TRIAL_HULL_ORDER, ship.getHullSpec().getHullId());
    }

    // Position of the ship's variant in TARGET_VARIANT_ORDER, or -1 if it isn't a target.
    private static int targetIndex(ShipAPI ship) {
        return indexOf(TARGET_VARIANT_ORDER, ship.getVariant().getHullVariantId());
    }

    // Index of id in the array, or -1 if missing.
    private static int indexOf(String[] ids, String id) {
        for (int index = 0; index < ids.length; index++) {
            if (ids[index].equals(id)) return index;
        }
        return -1;
    }
}
