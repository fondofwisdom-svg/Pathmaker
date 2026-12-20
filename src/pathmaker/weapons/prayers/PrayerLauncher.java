package pathmaker.weapons.prayers;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.io.IOException;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

// Runs one Prayers launcher (doors, staggered launches); EveryFrameWeaponEffectPlugin named in pm_ludds_prayers.wpn.
public class PrayerLauncher implements EveryFrameWeaponEffectPlugin {
    private static final String DOOR_ART_PREFIX = "graphics/weapons/pathmaker/prayer_";
    private static final int CLOSED_FRAME = 0;
    private static final int OPEN_FRAME = 6;
    private static final int EMPTY_FRAME_KEY_OFFSET = OPEN_FRAME + 1;
    private static final String LOWER_LAUNCHER_SLOT = "WS 061";
    private static final float ATTACHED_CYCLE = 6f;
    private static final float DETACHED_CYCLE = 1.5f;
    private static final float DETACHED_TIMING_SCALE = .25f;
    private static final float STARBOARD_STAGGER = 1.5f;
    private static final float LOWER_SLOT_STAGGER = 3f;
    private static final float TARGET_RANGE = 5000f;
    private static final float DOOR_SWING_TIME = .4f;
    private static final float LAUNCH_TIME = .6f;
    private static final float DOOR_CLOSE_START = 1f;
    private static final float ANIMATION_END = 1.4f;
    private static final float LAUNCH_OFFSET = 15f;
    private static final float MISSILE_FLIGHT_TIME = 35;
    private static final float MISSILE_RANGE = 5000;

    private float cooldownRemaining = -1;
    private float animationTime = -1;
    private boolean launchedThisCycle = false;
    private int shownFrameKey = -1;
    private ShipAPI target;
    private boolean texturesLoaded;

    // Live, targetable, non-fighter ship on another side (owner: 0 player, 1 enemy, 100 neutral); also used by PrayerGuidance.
    static boolean isValidTarget(CombatEngineAPI engine, int owner, ShipAPI candidate) {
        return candidate != null
                && candidate.getOwner() != owner
                && candidate.getOwner() != PathmakerIds.NEUTRAL_OWNER
                && candidate.isAlive()
                && !candidate.isHulk()
                && !candidate.isFighter()
                && !candidate.isPhased()
                && candidate.isTargetable()
                && engine.isEntityInPlay(candidate);
    }

    static ShipAPI findNearestTarget(CombatEngineAPI engine, int owner, Vector2f from, float range) {
        ShipAPI nearest = null;
        float nearestDistanceSquared = range * range;
        for (ShipAPI candidate : engine.getShips()) {
            if (!isValidTarget(engine, owner, candidate)) continue;
            float dx = candidate.getLocation().x - from.x;
            float dy = candidate.getLocation().y - from.y;
            float distanceSquared = dx * dx + dy * dy;
            if (distanceSquared < nearestDistanceSquared) {
                nearest = candidate;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }

    // Every frame (amount = seconds): blocks normal firing, counts down the cycle and starts the door animation on a target.
    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI launcher) {
        if (engine == null || engine.isCombatOver()) return;
        ShipAPI ship = launcher.getShip();
        if (ship == null || !ship.isAlive() || ship.isHulk()) return;

        launcher.setForceNoFireOneFrame(true);
        float launchFacing = ship.getFacing() + launcher.getSlot().getAngle();
        launcher.setCurrAngle(launchFacing);
        if (engine.isPaused() || amount <= 0) return;

        String hullId = PathmakerShips.hullIdentity(ship);
        boolean detached = hullId.endsWith(PathmakerIds.RELEASED_SUFFIX);
        float cycle = detached ? DETACHED_CYCLE : ATTACHED_CYCLE;
        loadTextures();
        if (cooldownRemaining < 0) cooldownRemaining = initialCooldown(launcher, hullId, detached, cycle);
        cooldownRemaining = Math.max(0, cooldownRemaining - amount);

        if (isBlocked(launcher, ship)) {
            animationTime = -1;
            launchedThisCycle = false;
            showFrame(launcher, CLOSED_FRAME, false);
            launcher.setRemainingCooldownTo(cooldownRemaining);
            return;
        }
        if (animationTime < 0) {
            showFrame(launcher, CLOSED_FRAME, false);
            if (cooldownRemaining <= 0) {
                target = findNearestTarget(engine, ship.getOwner(), launcher.getLocation(), TARGET_RANGE);
                if (target != null) {
                    animationTime = 0;
                    launchedThisCycle = false;
                }
            }
        }
        if (animationTime >= 0) advanceAnimation(engine, launcher, ship, launchFacing, cycle, amount);
        launcher.setRemainingCooldownTo(cooldownRemaining);
    }

    // Loads the door images once so the sprite can be switched to them.
    private void loadTextures() {
        if (texturesLoaded) return;
        for (int emptyVariant = 0; emptyVariant <= 1; emptyVariant++) {
            for (int frame = CLOSED_FRAME; frame <= OPEN_FRAME; frame++) {
                try {
                    Global.getSettings().loadTexture(DOOR_ART_PREFIX + emptyVariant + "_" + frame + ".png");
                } catch (IOException ex) {
                    throw new IllegalStateException(ex);
                }
            }
        }
        texturesLoaded = true;
    }

    // First wait: staggers the four launchers across a cycle, or keeps the cooldown copied over on detaching.
    private static float initialCooldown(WeaponAPI launcher, String hullId, boolean detached, float cycle) {
        boolean starboard = hullId.equals(PathmakerIds.STARBOARD_TRANSPORT_HULL)
                || hullId.equals("pm_transport_r_released")
                || hullId.equals("pm_trial_transport_r_released");
        boolean lower = launcher.getSlot().getId().equals(LOWER_LAUNCHER_SLOT);
        float stagger = (starboard ? STARBOARD_STAGGER : 0) + (lower ? LOWER_SLOT_STAGGER : 0);
        if (detached) stagger *= DETACHED_TIMING_SCALE;
        float inheritedCooldown = launcher.getCooldownRemaining();
        if (inheritedCooldown > 0) return Math.min(cycle, inheritedCooldown * (detached ? DETACHED_TIMING_SCALE : 1f));
        return stagger;
    }

    private static boolean isBlocked(WeaponAPI launcher, ShipAPI ship) {
        ShipAPI parent = ship.getParentStation();
        return launcher.isDisabled()
                || launcher.isForceDisabled()
                || launcher.isPermanentlyDisabled()
                || ship.isHoldFire()
                || ship.getFluxTracker().isOverloadedOrVenting()
                || (parent != null && parent.isHoldFire());
    }

    // Advances the doors and launches once at LAUNCH_TIME, restarting the cycle.
    private void advanceAnimation(CombatEngineAPI engine, WeaponAPI launcher, ShipAPI ship, float launchFacing, float cycle, float amount) {
        animationTime += amount;
        if (!launchedThisCycle && animationTime >= LAUNCH_TIME) {
            if (!isValidTarget(engine, ship.getOwner(), target)) {
                target = findNearestTarget(engine, ship.getOwner(), launcher.getLocation(), TARGET_RANGE);
            }
            if (target == null || !launch(engine, launcher, ship, launchFacing)) {
                animationTime = -1;
                showFrame(launcher, CLOSED_FRAME, false);
                return;
            }
            launchedThisCycle = true;
            cooldownRemaining = cycle;
        }
        showFrame(launcher, doorFrame(), launchedThisCycle);
        if (animationTime >= ANIMATION_END) {
            animationTime = -1;
            showFrame(launcher, CLOSED_FRAME, false);
        }
    }

    // Door frame: opens over 0-0.4 s, stays open until 1 s, closes by 1.4 s.
    private int doorFrame() {
        if (animationTime < DOOR_SWING_TIME) return Math.min(OPEN_FRAME, Math.round(animationTime / DOOR_SWING_TIME * OPEN_FRAME));
        if (animationTime < DOOR_CLOSE_START) return OPEN_FRAME;
        return Math.max(CLOSED_FRAME, Math.round((ANIMATION_END - animationTime) / DOOR_SWING_TIME * OPEN_FRAME));
    }

    // Spawns a 0-damage Prayer missile (PrayerImpact does the effects) and gives it PrayerGuidance.
    private boolean launch(CombatEngineAPI engine, WeaponAPI launcher, ShipAPI ship, float launchFacing) {
        Vector2f launchLocation = Geometry.offset(launcher.getLocation(), launchFacing, LAUNCH_OFFSET);
        CombatEntityAPI shot = engine.spawnProjectile(ship, launcher, PathmakerIds.PRAYERS_WEAPON, launchLocation, launchFacing,
                new Vector2f(ship.getVelocity()));
        if (!(shot instanceof MissileAPI)) return false;
        MissileAPI missile = (MissileAPI) shot;
        missile.setDamageAmount(0);
        missile.setMaxFlightTime(MISSILE_FLIGHT_TIME);
        missile.setMaxRange(MISSILE_RANGE);
        missile.setMissileAI(new PrayerGuidance(missile, target));
        Global.getSoundPlayer().playSound("pilum_lrm_fire", 1f, .75f, launchLocation, ship.getVelocity());
        return true;
    }

    // Swaps the sprite to a door frame (prayer_0_N full, prayer_1_N empty) if it changed.
    private void showFrame(WeaponAPI launcher, int frame, boolean empty) {
        int frameKey = frame + (empty ? EMPTY_FRAME_KEY_OFFSET : 0);
        if (shownFrameKey == frameKey) return;
        SpriteAPI sprite = launcher.getSprite();
        if (sprite == null) return;
        float centerX = sprite.getCenterX();
        float centerY = sprite.getCenterY();
        float spriteWidth = sprite.getWidth();
        float spriteHeight = sprite.getHeight();
        sprite.setTexture(DOOR_ART_PREFIX + (empty ? 1 : 0) + "_" + frame + ".png");
        sprite.setSize(spriteWidth, spriteHeight);
        sprite.setCenter(centerX, centerY);
        shownFrameKey = frameKey;
    }
}
