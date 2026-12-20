package pathmaker.weapons.answer;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.List;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

// Ludd's Answer barrel recoil on the assault module's sprite; an EveryFrameCombatPlugin added by LuddsAnswer.onFire.
final class CannonRecoil extends BaseEveryFrameCombatPlugin {
    private static final String TEXTURE_BASE = "graphics/ships/pathmaker/pm2_front";
    private static final int RESTING_FRAME = 0;
    private static final int FULL_RECOIL_FRAME = 6;
    private static final float ANIMATION_DURATION = .9f;
    private static final float FULL_RECOIL_HOLD = .18f;
    private static final float RETURN_DURATION = .72f;

    private final CombatEngineAPI engine;
    private final ShipAPI assaultModule;
    private final int[] frameTextureIds = new int[FULL_RECOIL_FRAME + 1];
    private float elapsedTime;
    private int shownFrame = -1;

    private CannonRecoil(CombatEngineAPI engine, ShipAPI assaultModule) {
        this.engine = engine;
        this.assaultModule = assaultModule;
    }

    // Loads the frames, shows full recoil and registers the animation.
    static void start(CombatEngineAPI engine, WeaponAPI cannon) {
        if (cannon == null || cannon.getShip() == null) return;
        try {
            ShipAPI assaultModule = findAssaultModule(engine, cannon.getShip());
            if (assaultModule == null) return;
            CannonRecoil animation = new CannonRecoil(engine, assaultModule);
            for (int frame = 0; frame <= FULL_RECOIL_FRAME; frame++) {
                String path = texturePath(frame);
                Global.getSettings().loadTexture(path);
                animation.frameTextureIds[frame] = Global.getSettings().getSprite(path).getTextureId();
            }
            animation.showFrame(FULL_RECOIL_FRAME);
            engine.addPlugin(animation);
        } catch (Exception ex) {
            System.err.println("Pathmaker recoil: " + ex);
        }
    }

    private static ShipAPI findAssaultModule(CombatEngineAPI engine, ShipAPI core) {
        for (ShipAPI module : core.getChildModulesCopy()) {
            if (module.isAlive() && engine.isEntityInPlay(module) && PathmakerIds.ASSAULT_HULL.equals(PathmakerShips.hullIdentity(module))) {
                return module;
            }
        }
        return null;
    }

    private static String texturePath(int frame) {
        return TEXTURE_BASE + (frame == RESTING_FRAME ? "" : "_recoil_" + frame) + ".png";
    }

    private void showFrame(int frame) {
        SpriteAPI sprite = assaultModule.getSpriteAPI();
        if (shownFrame == frame && sprite.getTextureId() == frameTextureIds[frame]) return;
        float spriteWidth = sprite.getWidth();
        float spriteHeight = sprite.getHeight();
        float centerX = sprite.getCenterX();
        float centerY = sprite.getCenterY();
        sprite.setTexture(texturePath(frame));
        sprite.setSize(spriteWidth, spriteHeight);
        sprite.setCenter(centerX, centerY);
        shownFrame = frame;
    }

    // Every frame (amount = seconds): steps the animation, removing itself when done.
    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        if (!engine.isEntityInPlay(assaultModule) || !assaultModule.isAlive() || engine.isCombatOver()) {
            engine.removePlugin(this);
            return;
        }
        if (engine.isPaused()) return;
        elapsedTime += amount;
        if (elapsedTime >= ANIMATION_DURATION) {
            showFrame(RESTING_FRAME);
            engine.removePlugin(this);
            return;
        }
        showFrame(currentFrame());
    }

    // Holds full recoil briefly, then counts frames down evenly to resting.
    private int currentFrame() {
        if (elapsedTime < FULL_RECOIL_HOLD) return FULL_RECOIL_FRAME;
        int frame = (int) Math.ceil(FULL_RECOIL_FRAME * (ANIMATION_DURATION - elapsedTime) / RETURN_DURATION);
        return Math.max(RESTING_FRAME, Math.min(FULL_RECOIL_FRAME, frame));
    }
}
