package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseCombatLayeredRenderingPlugin;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEngineLayers;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;

// Retreat mode for a bare core: flips the hull so its stern becomes the bow and flees fast; run by Martyrdom.Controller each frame.
final class EmergencyRetreat {
    // Id for the stat modifiers and the player status line.
    private static final String MODIFIER_ID = "pm_emergency_retreat";
    private static final String RETREAT_SPRITE = "graphics/ships/pathmaker/pm2_core_retreat.png";
    private static final String STATUS_ICON = "graphics/ships/pathmaker/pm2_core.png";
    private static final float EXHAUST_INTERVAL = 0.035f;
    // Nozzle positions relative to the ship's centre, in the direction of the drawn nose.
    private static final float NOZZLE_FORWARD_OFFSET = 126f;
    private static final float[] NOZZLE_LATERAL_OFFSETS = {68f, 53f, 38f, -38f, -53f, -68f};
    private static final float EXHAUST_SPEED = 290f;

    private boolean activationAttempted = false;
    private boolean active = false;
    private float exhaustTimer = 0f;

    // Activates once (never retried after a failure), then keeps the core retreating with sound and exhaust.
    void advance(CombatEngineAPI engine, ShipAPI core, float amount) {
        if (!activationAttempted) {
            activationAttempted = true;
            try {
                activate(engine, core);
                active = true;
            } catch (Exception ex) {
                System.err.println("Pathmaker emergency retreat activation failed: " + ex);
                ex.printStackTrace();
                return;
            }
        }
        if (!active) return;

        // setRetreating(true, true) = retreat straight to this side's map edge.
        if (!core.isRetreating() && !core.isDirectRetreat()) core.setRetreating(true, true);
        core.setRenderEngines(false);
        if (engine.getPlayerShip() == core) {
            engine.maintainStatusForPlayerShip(MODIFIER_ID, STATUS_ICON, "Emergency propulsion", "Retreat configuration active", false);
        }
        Global.getSoundPlayer().playLoop("pm_retreat_thrust", core, .9f, .20f, core.getLocation(), core.getVelocity(), .15f, .25f);
        exhaustTimer += amount;
        if (exhaustTimer >= EXHAUST_INTERVAL) {
            exhaustTimer = 0f;
            spawnExhaust(engine, core);
        }
    }

    // Swaps in the reversed sprite, turns the facing 180 degrees, flips the collision outline to match, and adds speed.
    private void activate(CombatEngineAPI engine, ShipAPI core) throws Exception {
        Global.getSettings().loadTexture(RETREAT_SPRITE);
        SpriteAPI originalSprite = core.getSpriteAPI();
        SpriteAPI reversedSprite = Global.getSettings().getSprite(RETREAT_SPRITE);
        float spriteWidth = originalSprite.getWidth();
        float spriteHeight = originalSprite.getHeight();
        float centerX = originalSprite.getCenterX();
        float centerY = originalSprite.getCenterY();
        reversedSprite.setSize(spriteWidth, spriteHeight);
        // The image is turned around, so its pivot point mirrors too.
        reversedSprite.setCenter(spriteWidth - centerX, spriteHeight - centerY);
        reversedSprite.setColor(originalSprite.getColor());
        reversedSprite.setAlphaMult(originalSprite.getAlphaMult());
        float reversedFacing = (core.getFacing() + 180f) % 360f;

        core.setSprite(reversedSprite);
        // The engine stops drawing the hull; ReversedHullRenderer draws it instead.
        core.setDoNotRenderSprite(true);
        engine.addLayeredRenderingPlugin(new ReversedHullRenderer(engine, core, reversedSprite));
        core.getSpriteAPI().setSize(spriteWidth, spriteHeight);
        core.getSpriteAPI().setCenter(spriteWidth - centerX, spriteHeight - centerY);
        core.setFacing(reversedFacing);
        core.setAngularVelocity(0f);
        // Sprites point up while facing 0 points right, hence the -90.
        core.getSpriteAPI().setAngle(reversedFacing - 90f);

        // Exact and visual bounds may share segment objects; this set stops a segment being flipped twice.
        Set<BoundsAPI.SegmentAPI> flippedSegments = Collections.newSetFromMap(new IdentityHashMap<>());
        flipBounds(core.getExactBounds(), core, flippedSegments);
        flipBounds(core.getVisualBounds(), core, flippedSegments);

        MutableShipStatsAPI stats = core.getMutableStats();
        stats.getMaxSpeed().modifyFlat(MODIFIER_ID, 98f);
        stats.getAcceleration().modifyFlat(MODIFIER_ID, 61f);
        stats.getDeceleration().modifyFlat(MODIFIER_ID, 41f);
        stats.getMaxTurnRate().modifyFlat(MODIFIER_ID, 11f);
        stats.getTurnAcceleration().modifyFlat(MODIFIER_ID, 16f);
        core.setRenderEngines(false);
        core.setRetreating(true, true);
        engine.addFloatingText(core.getLocation(), "EMERGENCY PROPULSION", 28, Color.ORANGE, core, 1.5f, 1f);
    }

    // Rotates the ship-relative outline 180 degrees (negates x and y) so it still covers the hull after the facing flip.
    private static void flipBounds(BoundsAPI bounds, ShipAPI core, Set<BoundsAPI.SegmentAPI> flippedSegments) {
        if (bounds == null || bounds.getOrigSegments() == null) return;
        for (BoundsAPI.SegmentAPI segment : bounds.getOrigSegments()) {
            if (!flippedSegments.add(segment)) continue;
            Vector2f start = segment.getP1();
            Vector2f end = segment.getP2();
            segment.set(-start.x, -start.y, -end.x, -end.y);
        }
        bounds.update(core.getLocation(), core.getFacing());
    }

    // Spawns exhaust particles from six nozzles at the drawn nose, blowing opposite the direction of travel.
    private static void spawnExhaust(CombatEngineAPI engine, ShipAPI core) {
        float visibleNoseAngle = core.getFacing() + 180f;
        for (float lateralOffset : NOZZLE_LATERAL_OFFSETS) {
            Vector2f nozzle = Geometry.offset(Geometry.offset(core.getLocation(), visibleNoseAngle, NOZZLE_FORWARD_OFFSET),
                    visibleNoseAngle + 90f, lateralOffset);
            Vector2f velocity = Geometry.offset(new Vector2f(core.getVelocity()), visibleNoseAngle, EXHAUST_SPEED);
            engine.addSmoothParticle(nozzle, velocity, 26f, 0.85f, 0.20f, new Color(255, 159, 53, 220));
            engine.addHitParticle(nozzle, velocity, 11f, 1f, 0.11f, new Color(255, 239, 182, 255));
        }
    }

    // Layered rendering plugin (engine.addLayeredRenderingPlugin) that draws the reversed hull in the capital ship layer.
    private static final class ReversedHullRenderer extends BaseCombatLayeredRenderingPlugin {
        private final CombatEngineAPI engine;
        private final ShipAPI core;
        private final SpriteAPI reversedSprite;

        // Draws in the capital ship layer, alongside the other big ships.
        ReversedHullRenderer(CombatEngineAPI engine, ShipAPI core, SpriteAPI reversedSprite) {
            super(CombatEngineLayers.CAPITAL_SHIPS_LAYER);
            this.engine = engine;
            this.core = core;
            this.reversedSprite = reversedSprite;
        }

        // A huge radius so the engine never skips drawing it as off-screen.
        @Override
        public float getRenderRadius() {
            return 100000f;
        }

        // Removed once the core dies or leaves the battle.
        @Override
        public boolean isExpired() {
            return !engine.isEntityInPlay(core) || !core.isAlive();
        }

        // Keeps the engine's own hull drawing switched off every frame.
        @Override
        public void advance(float amount) {
            core.setDoNotRenderSprite(true);
        }

        // Hands drawing back to the engine when this plugin is removed.
        @Override
        public void cleanup() {
            core.setDoNotRenderSprite(false);
        }

        // Draws the reversed sprite at the core's position and angle with its current colour and fade.
        @Override
        public void render(CombatEngineLayers layer, ViewportAPI viewport) {
            if (isExpired() || core.isDoNotRender()) return;
            reversedSprite.setAngle(core.getFacing() - 90f);
            reversedSprite.setColor(core.getSpriteAPI().getColor());
            reversedSprite.setAlphaMult(core.getSpriteAPI().getAlphaMult());
            Vector2f renderOffset = core.getRenderOffset();
            reversedSprite.renderAtCenter(core.getLocation().x + (renderOffset == null ? 0 : renderOffset.x),
                    core.getLocation().y + (renderOffset == null ? 0 : renderOffset.y));
        }
    }
}
