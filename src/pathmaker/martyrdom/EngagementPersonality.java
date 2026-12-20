package pathmaker.martyrdom;

import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import java.util.IdentityHashMap;
import java.util.Map;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;

/** Native AI, with an aggressive default only while an attached Breath is available. */
final class EngagementPersonality {
    private final Map<ShipAPI, String> originalOverrides = new IdentityHashMap<>();
    private final Map<ShipAPI, ShipAIConfig> changedConfigs = new IdentityHashMap<>();

    static String desired(String personality, boolean defaultCaptain) {
        if (defaultCaptain) return "aggressive";
        if ("timid".equals(personality)) return "cautious";
        if ("cautious".equals(personality)) return "steady";
        return null;
    }

    void update(ShipAPI core, boolean retreating) {
        ShipAIPlugin ai = core.getShipAI();
        ShipAIConfig config = ai == null ? null : ai.getConfig();
        ShipAIConfig previous = changedConfigs.get(core);
        if (previous != null && previous != config) restore(core);
        if (config == null) return;
        boolean attachedBreath = false;
        if (!retreating) for (ShipAPI module : core.getChildModulesCopy()) {
            String hullId = PathmakerShips.hullIdentity(module);
            if (module.isAlive() && (PathmakerIds.PORT_HULL.equals(hullId) || PathmakerIds.STARBOARD_HULL.equals(hullId))) {
                attachedBreath = true;
                break;
            }
        }
        PersonAPI captain = core.getCaptain();
        String personality = captain == null || captain.getPersonalityAPI() == null ? null : captain.getPersonalityAPI().getId();
        String override = attachedBreath ? desired(personality, captain == null || captain.isDefault()) : null;
        if (override == null) { restore(core); return; }
        if (!changedConfigs.containsKey(core)) {
            originalOverrides.put(core, config.personalityOverride);
            changedConfigs.put(core, config);
        }
        if (!override.equals(config.personalityOverride)) {
            config.personalityOverride = override;
            ai.forceCircumstanceEvaluation();
        }
    }

    private void restore(ShipAPI core) {
        ShipAIConfig previous = changedConfigs.remove(core);
        if (previous != null) previous.personalityOverride = originalOverrides.remove(core);
    }
}
