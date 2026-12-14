package pathmaker.weapons.breath;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.lwjgl.util.vector.Vector2f;

// Glowing heat patches where Breath packets hit; an EveryFrameCombatPlugin added once per battle
// by BreathDamage.install(), fed by BreathDamage through contact().
public final class BreathHeat extends BaseEveryFrameCombatPlugin {
    private static final String PATCHES_KEY = "pm_breath_heat_patches";
    private static final int MAX_PATCHES_PER_SHIP = 32;
    private static final float MERGE_DISTANCE = 32;
    private static final float UPDATE_INTERVAL = .065f;
    private static final float SHIELD_PATCH_LIFETIME = .23f;
    private static final float HULL_PATCH_LIFETIME = .85f;
    private static final float SPARK_SPREAD = 110;
    private static final Random RANDOM = new Random();

    private float updateClock;

    // One hot spot, stored relative to the ship so it moves and turns with it; heat runs 1 to 0.
    private static class Patch {
        final ShipAPI ship;
        final boolean onShield;
        float localX;
        float localY;
        float heat = 1f;

        Patch(ShipAPI ship, float localX, float localY, boolean onShield) {
            this.ship = ship;
            this.localX = localX;
            this.localY = localY;
            this.onShield = onShield;
        }
    }

    // unchecked: PATCHES_KEY is only ever written by this method, always as a List<Patch>
    @SuppressWarnings("unchecked")
    private static List<Patch> patches(CombatEngineAPI engine) {
        Object stored = engine.getCustomData().get(PATCHES_KEY);
        if (stored instanceof List) return (List<Patch>) stored;
        List<Patch> created = new ArrayList<>();
        engine.getCustomData().put(PATCHES_KEY, created);
        return created;
    }

    // Records a hit: reheats a nearby patch on the same surface, or adds a new one, replacing the
    // ship's coolest patch when it already has the maximum.
    public static void contact(ShipAPI ship, Vector2f point, boolean onShield) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || point == null) return;
        double facingRadians = Math.toRadians(ship.getFacing());
        float dx = point.x - ship.getLocation().x;
        float dy = point.y - ship.getLocation().y;
        float localX = (float) (dx * Math.cos(facingRadians) + dy * Math.sin(facingRadians));
        float localY = (float) (-dx * Math.sin(facingRadians) + dy * Math.cos(facingRadians));

        List<Patch> allPatches = patches(engine);
        int shipPatchCount = 0;
        Patch coolestPatch = null;
        for (Patch patch : allPatches) {
            if (patch.ship != ship) continue;
            shipPatchCount++;
            if (coolestPatch == null || patch.heat < coolestPatch.heat) coolestPatch = patch;
            if (patch.onShield == onShield && Math.hypot(patch.localX - localX, patch.localY - localY) < MERGE_DISTANCE) {
                patch.localX = .75f * patch.localX + .25f * localX;
                patch.localY = .75f * patch.localY + .25f * localY;
                patch.heat = 1f;
                return;
            }
        }
        if (shipPatchCount >= MAX_PATCHES_PER_SHIP) allPatches.remove(coolestPatch);
        allPatches.add(new Patch(ship, localX, localY, onShield));
    }

    // Runs every frame (amount = seconds since last frame); every UPDATE_INTERVAL it cools all patches,
    // removes cold or orphaned ones and draws the rest.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || engine.isCombatOver()) return;
        updateClock += amount;
        if (updateClock < UPDATE_INTERVAL) return;
        float elapsed = updateClock;
        updateClock = 0;

        Iterator<Patch> iterator = patches(engine).iterator();
        while (iterator.hasNext()) {
            Patch patch = iterator.next();
            ShipAPI ship = patch.ship;
            patch.heat -= elapsed / (patch.onShield ? SHIELD_PATCH_LIFETIME : HULL_PATCH_LIFETIME);
            if (patch.heat <= 0 || !engine.isEntityInPlay(ship) || !ship.isAlive()
                    || (patch.onShield && (ship.getShield() == null || ship.getShield().isOff()))) {
                iterator.remove();
                continue;
            }
            Vector2f worldLocation = worldLocation(patch);
            Vector2f shipVelocity = new Vector2f(ship.getVelocity());
            if (patch.onShield) {
                if (ship.getShield().isWithinArc(worldLocation)) drawShieldPatch(engine, worldLocation, shipVelocity, patch.heat);
            } else {
                drawHullPatch(engine, worldLocation, shipVelocity, patch.heat);
            }
        }
    }

    private static Vector2f worldLocation(Patch patch) {
        double facingRadians = Math.toRadians(patch.ship.getFacing());
        Vector2f location = new Vector2f(patch.ship.getLocation());
        location.translate(
                (float) (patch.localX * Math.cos(facingRadians) - patch.localY * Math.sin(facingRadians)),
                (float) (patch.localX * Math.sin(facingRadians) + patch.localY * Math.cos(facingRadians)));
        return location;
    }

    // Adds a short yellow glow on the shield; particles are visual-only effects the engine fades out itself.
    private static void drawShieldPatch(CombatEngineAPI engine, Vector2f location, Vector2f velocity, float heat) {
        engine.addSmoothParticle(location, velocity, 44 + 22 * heat, .65f * heat, .13f, new Color(255, 211, 95, 160));
        engine.addHitParticle(location, velocity, 16, .55f * heat, .09f, new Color(255, 245, 195, 140));
    }

    // Adds a red-orange glow on the hull, plus a spark and puff that get rarer as the patch cools.
    private static void drawHullPatch(CombatEngineAPI engine, Vector2f location, Vector2f velocity, float heat) {
        engine.addSmoothParticle(location, velocity, 48 + 20 * heat, .75f * heat, .19f, new Color(255, 54, 12, 185));
        engine.addSmoothParticle(location, velocity, 21 + 17 * heat, .65f * heat, .13f, new Color(255, 170, 35, 200));
        if (RANDOM.nextFloat() >= .5f * heat) return;
        Vector2f sparkVelocity = new Vector2f(velocity);
        sparkVelocity.translate((RANDOM.nextFloat() - .5f) * SPARK_SPREAD, (RANDOM.nextFloat() - .5f) * SPARK_SPREAD);
        engine.addHitParticle(location, sparkVelocity, 3 + RANDOM.nextFloat() * 5, .8f, .2f, new Color(255, 210, 65, 215));
        engine.addNebulaParticle(location, sparkVelocity, 18, 1.5f, .05f, .4f, .23f, new Color(255, 118, 24, 135));
    }
}
