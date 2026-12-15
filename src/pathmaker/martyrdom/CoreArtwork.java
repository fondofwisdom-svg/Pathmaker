package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.io.IOException;

/** The emergency engine hardware is revealed only after the rammer is removed. */
final class CoreArtwork {
    private static final String ARTWORK_KEY = "pm_exposed_core_artwork";
    private static final String NO_ASSAULT_SPRITE = "graphics/ships/pathmaker/pm2_core_no_assault.png";
    private static final String BARE_CORE_SPRITE = "graphics/ships/pathmaker/pm2_core_exposed.png";
    static final String RETREAT_SPRITE = "graphics/ships/pathmaker/pm2_core_retreat.png";

    private CoreArtwork() {}

    static void expose(ShipAPI core, boolean bareCore) {
        String texturePath = bareCore ? BARE_CORE_SPRITE : NO_ASSAULT_SPRITE;
        if (texturePath.equals(core.getCustomData().get(ARTWORK_KEY))) return;
        core.setCustomData(ARTWORK_KEY, texturePath); // attempt only once per state
        try {
            Global.getSettings().loadTexture(texturePath);
            SpriteAPI hullSprite = core.getSpriteAPI();
            float spriteWidth = hullSprite.getWidth(), spriteHeight = hullSprite.getHeight();
            float pivotX = hullSprite.getCenterX(), pivotY = hullSprite.getCenterY();
            hullSprite.setTexture(texturePath);
            hullSprite.setSize(spriteWidth, spriteHeight);
            hullSprite.setCenter(pivotX, pivotY);
            updateBounds(core, bareCore ? ExposedCoreBounds.BARE_CORE : ExposedCoreBounds.NO_ASSAULT, false);
        } catch (IOException | RuntimeException failure) {
            Global.getLogger(CoreArtwork.class).warn("Pathmaker exposed core texture could not be applied", failure);
        }
    }

    static void setBareBounds(ShipAPI core, boolean reversed) {
        updateBounds(core, ExposedCoreBounds.BARE_CORE, reversed);
    }

    private static void updateBounds(ShipAPI core, float[] outline, boolean reversed) {
        BoundsAPI exactBounds = core.getExactBounds();
        BoundsAPI visualBounds = core.getVisualBounds();
        replaceBounds(exactBounds, core, outline, reversed);
        if (visualBounds != exactBounds) replaceBounds(visualBounds, core, outline, reversed);
    }

    // Rebuild from original local geometry instead of mutating potentially shared segment objects.
    static void replaceBounds(BoundsAPI bounds, ShipAPI core, float[] outline, boolean reversed) {
        if (bounds == null) return;
        float sign = reversed ? -1f : 1f;
        bounds.clear();
        for (int i = 0; i < outline.length; i += 2) {
            int next = (i + 2) % outline.length;
            bounds.addSegment(sign * outline[i], sign * outline[i+1], sign * outline[next], sign * outline[next+1]);
        }
        bounds.update(core.getLocation(), core.getFacing());
    }
}
