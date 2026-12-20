package pathmaker.weapons.breath;

import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import com.fs.starfarer.api.combat.listeners.DamageListener;
import com.fs.starfarer.api.combat.listeners.DamageTakenModifier;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.PathmakerIds;

// Per-ship damage listener for Breath packets: scales shield hits, and collects hull-side hits
// per armour cell to apply them later in one go. Added to every ship by install().
// DamageTakenModifier can change incoming damage before it lands; DamageListener is told afterwards.
public final class BreathDamage implements DamageTakenModifier, DamageListener {
    private static final String MODIFIER_ID = "pm_breath_purification";
    private static final String INSTALLED_KEY = "pm_breath_damage_flush";
    private static final float SHIELD_DAMAGE_MULT = 1.5f;
    private static final float ARMOR_DAMAGE_MULT = 1.5f;
    private static final float HULL_DAMAGE_MULT = .25f;
    private static final float FLUSH_INTERVAL = .12f;

    private final ShipAPI ship;
    private final List<Batch> pendingBatches = new ArrayList<>();
    private boolean multipliersApplied;
    private boolean replaying;

    // Damage collected from one attacker on one armour cell.
    private static class Batch {
        final ShipAPI source;
        final int cellX;
        final int cellY;
        final Vector2f firstHitPoint;
        float damage;

        Batch(ShipAPI source, int cellX, int cellY, Vector2f firstHitPoint) {
            this.source = source;
            this.cellX = cellX;
            this.cellY = cellY;
            this.firstHitPoint = new Vector2f(firstHitPoint);
        }
    }

    public BreathDamage(ShipAPI ship) {
        this.ship = ship;
    }

    // Adds the heat and flush plugins once per battle and a listener to every ship without one.
    // Called by BreathShot and, every frame, by BreathEffect.
    public static void install(final CombatEngineAPI engine) {
        if (!engine.getCustomData().containsKey(INSTALLED_KEY)) {
            engine.getCustomData().put(INSTALLED_KEY, true);
            engine.addPlugin(new BreathHeat());
            engine.addPlugin(new FlushPlugin(engine));
        }
        for (ShipAPI ship : engine.getShips()) {
            if (!ship.hasListenerOfClass(BreathDamage.class)) ship.addListener(new BreathDamage(ship));
        }
    }

    // Removes the temporary armour and hull damage-taken multipliers from the ship, if set.
    public void clear() {
        if (!multipliersApplied) return;
        ship.getMutableStats().getArmorDamageTakenMult().unmodify(MODIFIER_ID);
        ship.getMutableStats().getHullDamageTakenMult().unmodify(MODIFIER_ID);
        multipliersApplied = false;
    }

    // Called before each hit on this ship lands. Breath shield hits are boosted; hull-side hits are
    // zeroed and added to a batch, or get the armour/hull multipliers when no armour cell is found.
    @Override
    public String modifyDamageTaken(Object param, CombatEntityAPI target, DamageAPI damage, Vector2f point, boolean shieldHit) {
        clear();
        damage.getModifier().unmodify(MODIFIER_ID);
        if (replaying) {
            applyArmorAndHullMultipliers();
            return MODIFIER_ID;
        }
        if (!(param instanceof DamagingProjectileAPI)) return null;
        DamagingProjectileAPI projectile = (DamagingProjectileAPI) param;
        if (!PathmakerIds.BREATH_PROJECTILE.equals(projectile.getProjectileSpecId())) return null;

        BreathHeat.contact(ship, point, shieldHit);
        if (shieldHit) {
            // Preserve hard flux through the native hit callback, including copied damage objects.
            damage.setSoftFlux(false);
            damage.setForceHardFlux(true);
            damage.getModifier().modifyMult(MODIFIER_ID, SHIELD_DAMAGE_MULT);
            return MODIFIER_ID;
        }
        int[] armorCell = point == null ? null : ship.getArmorGrid().getCellAtLocation(point);
        if (armorCell == null || armorCell.length < 2) {
            applyArmorAndHullMultipliers();
            return MODIFIER_ID;
        }
        // Note: only the base damage is batched; multipliers other listeners set on this hit are lost.
        batchFor(projectile.getSource(), armorCell, point).damage += damage.getDamage();
        damage.getModifier().modifyMult(MODIFIER_ID, 0f);
        return MODIFIER_ID;
    }

    // Called after a hit lands; removes the multipliers set for it.
    @Override
    public void reportDamageApplied(Object source, CombatEntityAPI target, ApplyDamageResultAPI result) {
        clear();
    }

    // Temporarily changes how much armour and hull damage this ship takes, until clear().
    private void applyArmorAndHullMultipliers() {
        MutableShipStatsAPI stats = ship.getMutableStats();
        stats.getArmorDamageTakenMult().modifyMult(MODIFIER_ID, ARMOR_DAMAGE_MULT);
        stats.getHullDamageTakenMult().modifyMult(MODIFIER_ID, HULL_DAMAGE_MULT);
        multipliersApplied = true;
    }

    private Batch batchFor(ShipAPI source, int[] armorCell, Vector2f point) {
        for (Batch batch : pendingBatches) {
            if (batch.source == source && batch.cellX == armorCell[0] && batch.cellY == armorCell[1]) return batch;
        }
        Batch created = new Batch(source, armorCell[0], armorCell[1], point);
        pendingBatches.add(created);
        return created;
    }

    // Applies each collected batch as one energy hit at its armour cell, then empties the list.
    private void flush(CombatEngineAPI engine) {
        clear();
        if (pendingBatches.isEmpty()) return;
        List<Batch> batches = new ArrayList<>(pendingBatches);
        pendingBatches.clear();
        if (!ship.isAlive() || !engine.isEntityInPlay(ship)) return;
        for (Batch batch : batches) {
            if (!ship.isAlive()) break;
            if (batch.damage <= 0) continue;
            Vector2f hitPoint = ship.getArmorGrid().getLocation(batch.cellX, batch.cellY);
            if (hitPoint == null) hitPoint = batch.firstHitPoint;
            replaying = true;
            try {
                engine.applyDamage(ship, hitPoint, batch.damage, DamageType.ENERGY, 0f, true, false, batch.source);
            } finally {
                replaying = false;
                clear();
            }
        }
    }

    // Battle-wide script (an EveryFrameCombatPlugin runs every frame of combat) that flushes every
    // ship's batches; added once per battle by install().
    private static final class FlushPlugin extends BaseEveryFrameCombatPlugin {
        private final CombatEngineAPI engine;
        private float flushClock;

        FlushPlugin(CombatEngineAPI engine) {
            this.engine = engine;
        }

        // Every FLUSH_INTERVAL seconds (amount = seconds since last frame), flushes all listeners.
        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            if (engine.isPaused() || engine.isCombatOver()) return;
            flushClock += amount;
            if (flushClock < FLUSH_INTERVAL) return;
            flushClock %= FLUSH_INTERVAL;
            for (ShipAPI ship : new ArrayList<>(engine.getShips())) {
                for (BreathDamage listener : ship.getListeners(BreathDamage.class)) listener.flush(engine);
            }
        }
    }
}
