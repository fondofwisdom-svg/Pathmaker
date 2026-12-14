package pathmaker.missions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

// Combat plugin for the pm_range_* missions (added via api.addPlugin): target dummies, weapon limits, F8/F9 release keys.
// BaseEveryFrameCombatPlugin: the engine calls advance() once per combat frame.
public class FiringRange extends BaseEveryFrameCombatPlugin {
    // Enemy ships whose variant id starts with this are treated as range targets.
    private static final String RANGE_VARIANT_PREFIX = "pm_range_";
    private static final String HOT_TARGET = "pm_range_hot";
    private static final String EXPOSED_TARGET = "pm_range_eagle";
    // Stat modifiers are stored under an id, so the same source can later change or remove them.
    private static final String STAT_MODIFIER_ID = "pm_range";
    private static final float RELEASE_HULL_FRACTION = .3f;
    private static final float HOT_FLUX_FRACTION = .9f;

    // Which range this is; each mission picks one through the constructor it calls.
    private final boolean shielded;
    private final boolean rammerTest;
    private final boolean prayerTest;
    private final boolean breathTest;
    private final Set<ShipAPI> placedTargets = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<ShipAPI> releasedModules = Collections.newSetFromMap(new IdentityHashMap<>());
    // Player ship's first position and facing; targets are laid out relative to it.
    private Vector2f rangeOrigin;
    private float rangeFacing;

    // Shorter constructors fill the remaining test flags with false (armor and shield ranges).
    public FiringRange(boolean shielded) {
        this(shielded, false);
    }

    // Used by the ram range.
    public FiringRange(boolean shielded, boolean rammerTest) {
        this(shielded, rammerTest, false);
    }

    // Used by the Prayers range.
    public FiringRange(boolean shielded, boolean rammerTest, boolean prayerTest) {
        this(shielded, rammerTest, prayerTest, false);
    }

    // Full constructor: stores which range this is (the Breath range calls it directly).
    public FiringRange(boolean shielded, boolean rammerTest, boolean prayerTest, boolean breathTest) {
        this.shielded = shielded;
        this.rammerTest = rammerTest;
        this.prayerTest = prayerTest;
        this.breathTest = breathTest;
    }

    // Each unpaused frame: limit weapons, place and hold targets, handle F8/F9, and show the status lines.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;
        disableUntestedPlayerWeapons(engine);

        ShipAPI playerShip = engine.getPlayerShip();
        if (playerShip == null || !PathmakerShips.isCore(playerShip) || !playerShip.isAlive()) return;
        if (rangeOrigin == null) {
            rangeOrigin = new Vector2f(playerShip.getLocation());
            rangeFacing = playerShip.getFacing();
        }

        // Copy the list so changes to the engine's ship list during the loop can't break it.
        for (ShipAPI ship : new ArrayList<>(engine.getShips())) {
            if (ship.getOwner() != PathmakerIds.ENEMY_OWNER || !ship.isAlive() || ship.isFighter()) continue;
            String variantId = ship.getVariant().getHullVariantId();
            if (variantId == null || !variantId.startsWith(RANGE_VARIANT_PREFIX)) continue;
            // add() returns true only the first time, so each target is placed once and held every frame.
            if (placedTargets.add(ship)) placeTarget(ship, variantId);
            holdTarget(ship, variantId, playerShip);
        }

        handleReleaseKeys(events, playerShip);
        // Status lines above the ship HUD only last one frame, so they are re-sent every frame.
        engine.maintainStatusForPlayerShip("pm_range_keys", null, "Test range", keyHint(), false);
        showTargetReadout(engine, playerShip);
    }

    // Switches off player-side weapons this range isn't testing (re-applied every frame).
    private void disableUntestedPlayerWeapons(CombatEngineAPI engine) {
        for (ShipAPI ally : engine.getShips()) {
            if (ally.getOwner() != PathmakerIds.PLAYER_OWNER) continue;
            for (WeaponAPI weapon : ally.getAllWeapons()) {
                if (!isDisabledInThisTest(weapon.getId())) continue;
                weapon.setForceDisabled(true);
                weapon.setForceNoFireOneFrame(true);
            }
        }
    }

    // Breath and Prayers ranges allow only that weapon; the others turn off Stare, Prayers and Breath.
    private boolean isDisabledInThisTest(String weaponId) {
        if (breathTest) return !PathmakerIds.BREATH_WEAPON.equals(weaponId);
        if (prayerTest) return !PathmakerIds.PRAYERS_WEAPON.equals(weaponId);
        return PathmakerIds.STARE_WEAPON.equals(weaponId)
                || PathmakerIds.PRAYERS_WEAPON.equals(weaponId)
                || PathmakerIds.BREATH_WEAPON.equals(weaponId);
    }

    // Once per target: moves it into place, strips its AI and weapons, freezes its stats, pre-fills flux on the hot one.
    private void placeTarget(ShipAPI target, String variantId) {
        boolean hot = variantId.equals(HOT_TARGET);
        boolean exposed = variantId.equals(EXPOSED_TARGET);
        // Spot relative to the player's start: "forward" along its facing, "lateral" to its left (negative is right).
        float lateral = 0;
        float forward = 1500;
        if (breathTest) {
            lateral = hot ? 650 : exposed ? 0 : -650;
            forward = exposed ? 850 : 550;
        } else if (prayerTest) {
            lateral = hot ? 600 : exposed ? 0 : -600;
            forward = exposed ? 4100 : 3300;
        } else if (rammerTest) {
            forward = 4000;
        } else if (shielded) {
            lateral = hot ? 450 : -450;
        } else if (variantId.endsWith("lasher")) {
            lateral = -950;
            forward = 1300;
        } else if (variantId.endsWith("hammerhead")) {
            lateral = -340;
        } else if (variantId.endsWith("eagle")) {
            lateral = 340;
        } else {
            lateral = 1050;
            forward = 1850;
        }

        Vector2f position = Geometry.offset(Geometry.offset(rangeOrigin, rangeFacing, forward), rangeFacing + 90, lateral);
        target.getLocation().set(position);
        if (rammerTest) target.getVelocity().set(0, 0);
        target.setFacing(Geometry.angleTo(position, rangeOrigin));
        target.setShipAI(null);
        target.setHoldFire(true);
        for (WeaponAPI weapon : target.getAllWeapons()) weapon.setForceDisabled(true);

        // A x0 multiplier freezes each stat; the ram target keeps its max speed so impacts can push it.
        MutableShipStatsAPI stats = target.getMutableStats();
        if (!rammerTest) stats.getMaxSpeed().modifyMult(STAT_MODIFIER_ID, 0f);
        stats.getAcceleration().modifyMult(STAT_MODIFIER_ID, 0f);
        stats.getMaxTurnRate().modifyMult(STAT_MODIFIER_ID, 0f);
        stats.getFluxDissipation().modifyMult(STAT_MODIFIER_ID, 0f);
        stats.getShieldUpkeepMult().modifyMult(STAT_MODIFIER_ID, 0f);
        if (hot) {
            float flux = target.getMaxFlux() * HOT_FLUX_FRACTION;
            target.getFluxTracker().setCurrFlux(flux);
            target.getFluxTracker().setHardFlux(flux);
        }
    }

    // Every frame: keeps a target still (the ram target brakes instead), stops it firing or venting, and sets its shield.
    private void holdTarget(ShipAPI target, String variantId, ShipAPI playerShip) {
        if (!rammerTest) {
            target.getVelocity().set(0, 0);
            target.setAngularVelocity(0);
        } else {
            target.giveCommand(ShipCommand.DECELERATE, null, 0);
        }
        target.setHoldFire(true);
        target.blockCommandForOneFrame(ShipCommand.FIRE);
        target.blockCommandForOneFrame(ShipCommand.USE_SYSTEM);
        target.blockCommandForOneFrame(ShipCommand.VENT_FLUX);

        ShieldAPI shield = target.getShield();
        if (shield == null) return;
        boolean shieldDown = !shielded || ((prayerTest || breathTest) && variantId.equals(EXPOSED_TARGET));
        if (shieldDown) {
            shield.toggleOff();
        } else if (!target.getFluxTracker().isOverloadedOrVenting()) {
            // Point the shield at the player ship and keep it up.
            shield.forceFacing(Geometry.angleTo(target.getLocation(), playerShip.getLocation()));
            if (shield.isOff()) shield.toggleOn();
        }
    }

    // F8 releases the next module this range allows; F9 (ram range only) releases the next hunter.
    // consume() marks a key event as handled so the game and other plugins ignore it.
    private void handleReleaseKeys(List<InputEventAPI> events, ShipAPI playerShip) {
        for (InputEventAPI event : events) {
            if (isFreshKeyPress(event, Keyboard.KEY_F8)) {
                event.consume();
                releaseNextModule(playerShip, this::isReleasedByF8);
            }
        }
        if (!rammerTest) return;
        for (InputEventAPI event : events) {
            if (isFreshKeyPress(event, Keyboard.KEY_F9)) {
                event.consume();
                releaseNextModule(playerShip, FiringRange::isHunter);
            }
        }
    }

    // True for a new, unhandled press of the given key (not a held-key repeat).
    private static boolean isFreshKeyPress(InputEventAPI event, int key) {
        return !event.isConsumed() && event.isKeyDownEvent() && !event.isRepeat() && event.getEventValue() == key;
    }

    // Which modules F8 may release: cargo in the Prayers range, hunters in Breath, the rammer in Ram, any otherwise.
    private boolean isReleasedByF8(ShipAPI module) {
        if (!PathmakerShips.isDetachableModule(module)) return false;
        String hullId = module.getHullSpec().getHullId();
        if (prayerTest && !hullId.contains("transport")) return false;
        if (breathTest && !isHunter(module)) return false;
        return !rammerTest || hullId.equals(PathmakerIds.ASSAULT_HULL);
    }

    // True for the port or starboard hunter module.
    private static boolean isHunter(ShipAPI module) {
        String hullId = module.getHullSpec().getHullId();
        return hullId.equals(PathmakerIds.PORT_HULL) || hullId.equals(PathmakerIds.STARBOARD_HULL);
    }

    // Drops the first eligible, still-healthy module to 30% hull, which makes the Martyrdom hull mod release it.
    private void releaseNextModule(ShipAPI playerShip, Predicate<ShipAPI> eligible) {
        for (ShipAPI module : playerShip.getChildModulesCopy()) {
            if (eligible.test(module) && module.isAlive() && !releasedModules.contains(module)
                    && module.getHitpoints() > module.getMaxHitpoints() * RELEASE_HULL_FRACTION) {
                releasedModules.add(module);
                module.setHitpoints(module.getMaxHitpoints() * RELEASE_HULL_FRACTION);
                return;
            }
        }
    }

    // Key help text for the status line, worded for this range.
    private String keyHint() {
        if (breathTest) return "F8: release next hunter";
        if (prayerTest) return "F8: release next cargo module";
        if (rammerTest) return "F8: rammer | F9: next hunter";
        return "F8: release next intact module";
    }

    // Shows hull, flux and armor of the range target the player has selected (R key) as a status line.
    private void showTargetReadout(CombatEngineAPI engine, ShipAPI playerShip) {
        ShipAPI target = playerShip.getShipTarget();
        if (target == null || !placedTargets.contains(target) || !target.isAlive()) return;
        String readout = String.format(Locale.US, "Hull %.0f / %.0f | Flux %.0f%% | Armor %.0f",
                target.getHitpoints(), target.getMaxHitpoints(), 100 * target.getFluxLevel(), PathmakerShips.totalArmor(target));
        engine.maintainStatusForPlayerShip("pm_range_target", null, "Target readout", readout, false);
    }
}
