package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ArmorGridAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

/** Transfers damage once, after the replacement is positioned and before it separates. */
final class ReleasedDamage {
    private ReleasedDamage() {}

    static void transfer(ShipAPI attached, ShipAPI released, boolean damageTriggered) {
        // Damage release starts at 30% of the replacement's own hull, even when mods change max HP.
        // Retreat preserves current absolute HP, not damage taken relative to an unrelated hull maximum.
        float maxHull = released.getMaxHitpoints();
        float remainingHull = damageTriggered ? maxHull * Martyrdom.RELEASE_HULL_LEVEL : attached.getHitpoints();
        released.setHitpoints(Math.max(0f, Math.min(maxHull, remainingHull)));
        copyArmor(attached.getArmorGrid(), released.getArmorGrid());
        released.syncWithArmorGridState();
        released.syncWeaponDecalsWithArmorDamage();

        // Engine damage is the explicit exception: the sacrificial charge starts with healthy engines.
        for (ShipEngineAPI engine : released.getEngineController().getShipEngines()) {
            engine.repair();
            engine.setHitpoints(engine.getMaxHitpoints());
        }
    }

    private static void copyArmor(ArmorGridAPI source, ArmorGridAPI destination) {
        float[][] sourceGrid = source.getGrid();
        float[][] targetGrid = destination.getGrid();
        float sourceMax = source.getMaxArmorInCell();
        float targetMax = destination.getMaxArmorInCell();
        List<Cell> targets = new ArrayList<>();
        for (int x = 0; x < targetGrid.length; x++) {
            for (int y = 0; y < targetGrid[x].length; y++) {
                targets.add(new Cell(x, y, destination.getLocation(x, y), targetMax));
            }
        }

        // The Hunters' released hulls rotate and may use a different native cell size.
        // Both grids are in world coordinates at this instant, so transfer each cell's
        // actual armor deficit to the nearest physical cells, spreading overflow locally.
        for (int x = 0; x < sourceGrid.length; x++) {
            for (int y = 0; y < sourceGrid[x].length; y++) {
                float remaining = Math.max(0f, sourceMax - sourceGrid[x][y]);
                if (remaining == 0f) continue;
                Vector2f position = source.getLocation(x, y);
                while (remaining > 0f) {
                    Cell nearest = null;
                    float nearestDistance = Float.POSITIVE_INFINITY;
                    for (Cell cell : targets) {
                        if (cell.armor <= 0f) continue;
                        float dx = cell.position.x - position.x;
                        float dy = cell.position.y - position.y;
                        float distance = dx * dx + dy * dy;
                        if (distance < nearestDistance) {
                            nearest = cell;
                            nearestDistance = distance;
                        }
                    }
                    if (nearest == null) break; // Destination is already completely stripped.
                    float damage = Math.min(nearest.armor, remaining);
                    nearest.armor -= damage;
                    remaining -= damage;
                }
            }
        }
        for (Cell cell : targets) destination.setArmorValue(cell.x, cell.y, cell.armor);
    }

    // Only called in the isolated Detachment Trial, once per actual release.
    static void logTransfer(ShipAPI attached, ShipAPI released) {
        Global.getLogger(ReleasedDamage.class).info("[Pathmaker Detachment] "
                + attached.getHullSpec().getHullId()
                + "; hull=" + attached.getHitpoints() + "/" + attached.getMaxHitpoints()
                + " -> " + released.getHitpoints() + "/" + released.getMaxHitpoints()
                + "; armor loss=" + armorLoss(attached.getArmorGrid())
                + " -> " + armorLoss(released.getArmorGrid())
                + "; healthy engines=" + healthyEngines(attached) + " -> " + healthyEngines(released));
        for (WeaponAPI old : attached.getAllWeapons()) {
            if (old.getSlot() == null) continue;
            for (WeaponAPI replacement : released.getAllWeapons()) {
                if (replacement.getSlot() == null || !old.getSlot().getId().equals(replacement.getSlot().getId())
                        || !old.getId().equals(replacement.getId())) continue;
                Global.getLogger(ReleasedDamage.class).info("[Pathmaker Detachment Weapon] " + old.getId()
                        + "; slot=" + old.getSlot().getId() + "; health=" + old.getCurrHealth() + " -> " + replacement.getCurrHealth()
                        + "; disabled=" + old.isDisabled() + " -> " + replacement.isDisabled());
            }
        }
    }

    private static float armorLoss(ArmorGridAPI grid) {
        float total = 0f;
        float max = grid.getMaxArmorInCell();
        for (float[] column : grid.getGrid()) {
            for (float armor : column) total += Math.max(0f, max - armor);
        }
        return total;
    }

    private static String healthyEngines(ShipAPI ship) {
        List<ShipEngineAPI> engines = ship.getEngineController().getShipEngines();
        int healthy = 0;
        for (ShipEngineAPI engine : engines) {
            if (!engine.isDisabled() && engine.getHitpoints() >= engine.getMaxHitpoints()) healthy++;
        }
        return healthy + "/" + engines.size();
    }

    private static final class Cell {
        final int x, y;
        final Vector2f position;
        float armor;

        Cell(int x, int y, Vector2f position, float armor) {
            this.x = x;
            this.y = y;
            this.position = new Vector2f(position);
            this.armor = armor;
        }
    }
}
