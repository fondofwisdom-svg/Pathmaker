package pathmaker.housings;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseCombatLayeredRenderingPlugin;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEngineLayers;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.loading.ProjectileWeaponSpecAPI;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;

// "Integrated Weapon Housings" hull mod (hull_mods.csv, built into the Pathmaker hulls): hides the
// real sprites of fitted ballistic and missile weapons and draws Pathmaker housings with recoil instead.
public class WeaponHousings extends BaseHullMod {
    private static final String RENDERER_KEY = "pm_housing_renderer";
    private static final String SPRITE_DIRECTORY = "graphics/weapons/pathmaker/housings/";
    private static final String TRANSPARENT_SPRITE = "transparent";
    private static final int FIRST_CONVENTIONAL_SLOT_NUMBER = 100;
    private static final float SPRITE_SOURCE_DIAMETER = 128f;
    private static final float SPRITE_DRAWN_SIZE = 192;
    private static final float SLOW_FIRE_RATE = 1.5f;
    private static final float BURST_FIRE_RATE = 5f;
    private static final float SHOT_DEDUPLICATION_TIME = .0001f;
    private static final float COOLDOWN_RESET_THRESHOLD = .015f;
    private static final Color DISABLED_TINT = new Color(115, 105, 95);

    // Housing look per weapon kind: sprite file prefix, muzzle distance and recoil distance in
    // source pixels, and recoil recovery time in seconds.
    private enum HousingStyle {
        SINGLE("single", 74, 9, .23f),
        BURST("burst", 72, 6, .12f),
        RAPID("rapid", 68, 3, .055f),
        MISSILE_SINGLE("missile_single", 58, 4, .16f),
        MISSILE_MULTI("missile_multi", 56, 4, .16f);

        final String spritePrefix;
        final float muzzleDistance;
        final float recoilDistance;
        final float recoilDuration;

        HousingStyle(String spritePrefix, float muzzleDistance, float recoilDistance, float recoilDuration) {
            this.spritePrefix = spritePrefix;
            this.muzzleDistance = muzzleDistance;
            this.recoilDistance = recoilDistance;
            this.recoilDuration = recoilDuration;
        }
    }

    // Hull mod hook run every combat frame for the ship (amount = seconds since last frame); adds this
    // ship's renderer once, as a layered rendering plugin the engine draws on a chosen layer.
    @Override
    public void advanceInCombat(ShipAPI ship, float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || !ship.isAlive() || ship.isHulk() || !engine.isEntityInPlay(ship)) return;
        if (ship.getCustomData().containsKey(RENDERER_KEY)) return;
        Renderer renderer = new Renderer(ship, engine);
        ship.setCustomData(RENDERER_KEY, renderer);
        engine.addLayeredRenderingPlugin(renderer);
    }

    // True for a normal ballistic or missile slot whose id ends in a number of 100 or more.
    private static boolean isConventionalSlot(WeaponSlotAPI slot) {
        if (slot == null || slot.isBuiltIn() || slot.isDecorative() || !slot.isWeaponSlot()) return false;
        try {
            int slotNumber = Integer.parseInt(slot.getId().substring(slot.getId().lastIndexOf(' ') + 1));
            return slotNumber >= FIRST_CONVENTIONAL_SLOT_NUMBER
                    && (slot.getWeaponType() == WeaponAPI.WeaponType.BALLISTIC || slot.getWeaponType() == WeaponAPI.WeaponType.MISSILE);
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static float housingDiameter(WeaponSlotAPI slot) {
        switch (slot.getSlotSize()) {
            case SMALL:
                return 16f;
            case MEDIUM:
                return 30f;
            default:
                return 40f;
        }
    }

    private static List<Vector2f> fireOffsets(WeaponAPI weapon, WeaponSpecAPI spec) {
        if (weapon.getSlot().isHardpoint()) return spec.getHardpointFireOffsets();
        if (weapon.getSlot().isHidden()) return spec.getHiddenFireOffsets();
        return spec.getTurretFireOffsets();
    }

    private static float shotsPerSecond(WeaponAPI weapon) {
        if (weapon.isBeam()) return Float.POSITIVE_INFINITY;
        WeaponSpecAPI spec = weapon.getSpec();
        if (spec instanceof ProjectileWeaponSpecAPI) {
            ProjectileWeaponSpecAPI projectileSpec = (ProjectileWeaponSpecAPI) spec;
            int burstSize = Math.max(1, projectileSpec.getBurstSize());
            float cycleTime = Math.max(0, projectileSpec.getChargeTime())
                    + Math.max(0, projectileSpec.getRefireDelay())
                    + (burstSize - 1) * Math.max(0, projectileSpec.getBurstDelay());
            return burstSize / Math.max(.001f, cycleTime);
        }
        return 1f / Math.max(.001f, weapon.getCooldown());
    }

    // Picks the housing style: missiles by barrel count, everything else by fire rate.
    private static HousingStyle housingStyleFor(WeaponAPI weapon) {
        if (weapon.getSlot().getWeaponType() == WeaponAPI.WeaponType.MISSILE) {
            int burstSize = Math.max(1, weapon.getSpec().getBurstSize());
            List<Vector2f> offsets = fireOffsets(weapon, weapon.getSpec());
            boolean multiBarrel = burstSize > 1 || (hasLinkedBarrels(weapon) && offsets != null && offsets.size() > 1);
            return multiBarrel ? HousingStyle.MISSILE_MULTI : HousingStyle.MISSILE_SINGLE;
        }
        float fireRate = shotsPerSecond(weapon);
        if (fireRate < SLOW_FIRE_RATE) return HousingStyle.SINGLE;
        if (fireRate <= BURST_FIRE_RATE) return HousingStyle.BURST;
        return HousingStyle.RAPID;
    }

    // True if the weapon fires all barrels at once ("barrelMode": "LINKED").
    private static boolean hasLinkedBarrels(WeaponAPI weapon) {
        try {
            Object barrelMode = weapon.getSpec().getClass().getMethod("getBarrelModeString").invoke(weapon.getSpec());
            return "LINKED".equals(String.valueOf(barrelMode));
        } catch (Exception ignored) {
            return false;
        }
    }

    // Makes one of the weapon's own sprites invisible by swapping in a transparent image and zero alpha.
    private static void hideSprite(SpriteAPI sprite) {
        if (sprite == null) return;
        String transparentPath = SPRITE_DIRECTORY + TRANSPARENT_SPRITE + ".png";
        SpriteAPI transparent = Global.getSettings().getSprite(transparentPath);
        if (sprite.getTextureId() != transparent.getTextureId()) {
            float spriteWidth = sprite.getWidth();
            float spriteHeight = sprite.getHeight();
            float centerX = sprite.getCenterX();
            float centerY = sprite.getCenterY();
            sprite.setTexture(transparentPath);
            sprite.setSize(spriteWidth, spriteHeight);
            sprite.setCenter(centerX, centerY);
        }
        sprite.setAlphaMult(0f);
    }

    // Moves every barrel's firing point to the housing's muzzle, so shots leave from the drawn barrel.
    private static void moveFireOffsetsToMuzzle(WeaponAPI weapon, float muzzleDistance) {
        weapon.ensureClonedSpec();
        WeaponSpecAPI clonedSpec = weapon.getSpec();
        WeaponSpecAPI originalSpec = weapon.getOriginalSpec();
        if (clonedSpec == originalSpec) return;
        replaceOffsets(clonedSpec.getTurretFireOffsets(), originalSpec.getTurretFireOffsets(), muzzleDistance);
        replaceOffsets(clonedSpec.getHardpointFireOffsets(), originalSpec.getHardpointFireOffsets(), muzzleDistance);
        replaceOffsets(clonedSpec.getHiddenFireOffsets(), originalSpec.getHiddenFireOffsets(), muzzleDistance);
        if (weapon.isBeam()) weapon.updateBeamFromPoints();
    }

    // Sets each offset to muzzleDistance straight ahead; skips lists still shared with the original spec.
    private static void replaceOffsets(List<Vector2f> clonedOffsets, List<Vector2f> originalOffsets, float muzzleDistance) {
        if (clonedOffsets == null || clonedOffsets == originalOffsets) return;
        for (int index = 0; index < clonedOffsets.size(); index++) clonedOffsets.set(index, new Vector2f(muzzleDistance, 0));
    }

    // Loads a housing image into memory and returns a sprite for it; images not listed in settings
    // must be loaded like this before use.
    private static SpriteAPI loadSprite(String name) {
        String path = SPRITE_DIRECTORY + name + ".png";
        try {
            Global.getSettings().loadTexture(path);
        } catch (IOException ex) {
            throw new IllegalStateException(path, ex);
        }
        return Global.getSettings().getSprite(path);
    }

    // Draws one housing part at a location and angle, pushed back along the aim by recoilOffset.
    private static void drawPart(SpriteAPI sprite, Vector2f location, float angle, float scale, float recoilOffset, Color tint) {
        if (sprite == null) return;
        double angleRadians = Math.toRadians(angle);
        sprite.setNormalBlend();
        sprite.setAlphaMult(1f);
        sprite.setColor(tint);
        sprite.setSize(SPRITE_DRAWN_SIZE * scale, SPRITE_DRAWN_SIZE * scale);
        sprite.setAngle(angle - 90f);
        sprite.renderAtCenter(location.x - (float) Math.cos(angleRadians) * recoilOffset, location.y - (float) Math.sin(angleRadians) * recoilOffset);
    }

    // One housed slot: its sprites and recoil state, or an empty-slot cover when nothing is fitted.
    private static class Mount {
        final WeaponSlotAPI slot;
        final WeaponAPI weapon;
        final HousingStyle style;
        final float scale;
        final SpriteAPI ringSprite;
        final SpriteAPI houseSprite;
        final SpriteAPI barrelSprite;
        final SpriteAPI secondBarrelSprite;
        final SpriteAPI emptyCoverSprite;
        float barrelRecoil = 0;
        float secondBarrelRecoil = 0;
        float lastShotTime = -100;
        float lastCooldown = 0;
        int burstShotCount = 0;

        // Loads the sprites for this slot, moves the weapon's firing points to the muzzle and hides its own sprites.
        Mount(WeaponSlotAPI slot, WeaponAPI weapon) {
            this.slot = slot;
            this.weapon = weapon;
            scale = housingDiameter(slot) / SPRITE_SOURCE_DIAMETER;
            if (weapon == null) {
                style = null;
                ringSprite = null;
                houseSprite = null;
                barrelSprite = null;
                secondBarrelSprite = null;
                emptyCoverSprite = loadSprite("empty_" + (slot.isHardpoint() ? "hardpoint" : "turret") + "_"
                        + slot.getSlotSize().name().toLowerCase(Locale.ROOT));
                return;
            }
            emptyCoverSprite = null;
            style = housingStyleFor(weapon);
            ringSprite = loadSprite("ring");
            houseSprite = loadSprite(style.spritePrefix + "_house");
            barrelSprite = loadSprite(style.spritePrefix + "_barrel0");
            secondBarrelSprite = style == HousingStyle.BURST ? loadSprite(style.spritePrefix + "_barrel1") : null;
            moveFireOffsetsToMuzzle(weapon, style.muzzleDistance * scale);
            lastCooldown = weapon.getCooldownRemaining();
            hideNativeSprites();
        }

        void hideNativeSprites() {
            if (weapon == null) return;
            hideSprite(weapon.getSprite());
            hideSprite(weapon.getUnderSpriteAPI());
            hideSprite(weapon.getBarrelSpriteAPI());
            hideSprite(weapon.getGlowSpriteAPI());
        }

        // Kicks the barrel back for a shot; burst housings alternate between their two barrels.
        void recordShot(float time) {
            if (time - lastShotTime < SHOT_DEDUPLICATION_TIME) return;
            lastShotTime = time;
            if (style != HousingStyle.BURST) {
                barrelRecoil = 1;
                return;
            }
            boolean secondBarrelsTurn = (burstShotCount & 1) != 0;
            burstShotCount++;
            if (secondBarrelsTurn) {
                secondBarrelRecoil = 1;
            } else {
                barrelRecoil = 1;
            }
        }

        // Per frame: re-hides the weapon's sprites, detects a new shot and eases recoil back to 0.
        void advance(float amount, float now, boolean spawnedProjectile) {
            if (weapon == null) return;
            hideNativeSprites();
            float cooldown = weapon.getCooldownRemaining();
            boolean firing = weapon.isFiring() && !weapon.isDisabled();
            boolean cooldownRestarted = !weapon.isBeam() && firing && cooldown > lastCooldown + COOLDOWN_RESET_THRESHOLD;
            if (spawnedProjectile || cooldownRestarted) recordShot(now);
            if (weapon.isBeam() && firing) {
                barrelRecoil = .35f + .10f * (float) Math.sin(now * 45);
            } else {
                barrelRecoil = Math.max(0, barrelRecoil - amount / style.recoilDuration);
                secondBarrelRecoil = Math.max(0, secondBarrelRecoil - amount / style.recoilDuration);
            }
            lastCooldown = cooldown;
        }

        // Draws the empty cover, or the ring (turning with the ship), house and barrels (turning with the aim).
        void render(ShipAPI ship) {
            if (weapon == null) {
                if (emptyCoverSprite == null) return;
                Vector2f slotLocation = slot.computePosition(ship);
                emptyCoverSprite.setAngle(slot.computeMidArcAngle(ship) - 90f);
                emptyCoverSprite.setNormalBlend();
                emptyCoverSprite.setAlphaMult(1f);
                emptyCoverSprite.renderAtCenter(slotLocation.x, slotLocation.y);
                return;
            }
            Vector2f weaponLocation = weapon.getLocation();
            float weaponAngle = weapon.getCurrAngle();
            Color tint = weapon.isDisabled() ? DISABLED_TINT : Color.WHITE;
            drawPart(ringSprite, weaponLocation, ship.getFacing(), scale, 0, Color.WHITE);
            drawPart(houseSprite, weaponLocation, weaponAngle, scale, 0, tint);
            drawPart(barrelSprite, weaponLocation, weaponAngle, scale, barrelRecoil * style.recoilDistance * scale, tint);
            if (secondBarrelSprite != null) {
                drawPart(secondBarrelSprite, weaponLocation, weaponAngle, scale, secondBarrelRecoil * style.recoilDistance * scale, tint);
            }
        }
    }

    // Draws and animates all housings of one ship; created by advanceInCombat and run by the engine.
    private static class Renderer extends BaseCombatLayeredRenderingPlugin {
        final ShipAPI ship;
        final CombatEngineAPI engine;
        final List<Mount> mounts = new ArrayList<>();
        final Map<WeaponAPI, Mount> mountsByWeapon = new IdentityHashMap<>();
        final Set<DamagingProjectileAPI> seenProjectiles = Collections.newSetFromMap(new IdentityHashMap<>());

        // Builds a Mount for every conventional slot on the hull, fitted or empty, drawn above the ships.
        Renderer(ShipAPI ship, CombatEngineAPI engine) {
            super(CombatEngineLayers.ABOVE_SHIPS_LAYER);
            this.ship = ship;
            this.engine = engine;
            loadSprite(TRANSPARENT_SPRITE);
            Map<String, WeaponAPI> weaponsBySlotId = new HashMap<>();
            for (WeaponAPI weapon : ship.getAllWeapons()) {
                if (isConventionalSlot(weapon.getSlot())) weaponsBySlotId.put(weapon.getSlot().getId(), weapon);
            }
            for (WeaponSlotAPI slot : ship.getHullSpec().getAllWeaponSlotsCopy()) {
                if (!isConventionalSlot(slot)) continue;
                try {
                    Mount mount = new Mount(slot, weaponsBySlotId.get(slot.getId()));
                    mounts.add(mount);
                    if (mount.weapon != null) mountsByWeapon.put(mount.weapon, mount);
                } catch (RuntimeException ex) {
                    System.err.println("Pathmaker housing unavailable for " + slot.getId() + ": " + ex);
                }
            }
        }

        @Override
        public float getRenderRadius() {
            return 100000f;
        }

        // The engine removes the plugin once this returns true (ship gone or wrecked).
        @Override
        public boolean isExpired() {
            return !engine.isEntityInPlay(ship) || ship.isHulk();
        }

        // Called every frame (amount = seconds since last frame); updates every mount's recoil.
        @Override
        public void advance(float amount) {
            if (engine.isPaused() || isExpired()) return;
            Set<WeaponAPI> weaponsThatFired = findWeaponsWithNewProjectiles();
            float now = engine.getTotalElapsedTime(false);
            for (Mount mount : mounts) mount.advance(amount, now, weaponsThatFired.contains(mount.weapon));
        }

        // Returns this ship's housed weapons that have a projectile on the field not seen before.
        // Note: getProjectiles() already includes missiles, so the missile loop finds nothing new.
        private Set<WeaponAPI> findWeaponsWithNewProjectiles() {
            Set<WeaponAPI> weaponsThatFired = Collections.newSetFromMap(new IdentityHashMap<>());
            Iterator<DamagingProjectileAPI> iterator = seenProjectiles.iterator();
            while (iterator.hasNext()) {
                if (!engine.isEntityInPlay(iterator.next())) iterator.remove();
            }
            for (DamagingProjectileAPI projectile : engine.getProjectiles()) {
                if (mountsByWeapon.containsKey(projectile.getWeapon()) && seenProjectiles.add(projectile)) weaponsThatFired.add(projectile.getWeapon());
            }
            for (MissileAPI missile : engine.getMissiles()) {
                if (mountsByWeapon.containsKey(missile.getWeapon()) && seenProjectiles.add(missile)) weaponsThatFired.add(missile.getWeapon());
            }
            return weaponsThatFired;
        }

        // Called by the engine to draw on this plugin's layer; housings are hidden while the ship is phased.
        @Override
        public void render(CombatEngineLayers layer, ViewportAPI viewport) {
            if (isExpired() || ship.isPhased()) return;
            for (Mount mount : mounts) mount.render(ship);
        }
    }
}
