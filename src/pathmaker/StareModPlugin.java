package pathmaker;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import pathmaker.weapons.breath.BreathAI;
import pathmaker.weapons.stare.StareAI;

// Mod plugin named in mod_info.json ("modPlugin"); BaseModPlugin hooks are game callbacks we override as needed.
public class StareModPlugin extends BaseModPlugin {
    // Game asks which autofire AI each weapon uses; we supply ours for Breath and Stare, null means "use default".
    // PluginPick pairs the AI with a PickPriority; MOD_SPECIFIC outranks general picks from other mods.
    @Override
    public PluginPick<AutofireAIPlugin> pickWeaponAutofireAI(WeaponAPI weapon) {
        if (PathmakerIds.BREATH_WEAPON.equals(weapon.getId())) {
            return new PluginPick<>(new BreathAI(weapon), PickPriority.MOD_SPECIFIC);
        }
        if (PathmakerIds.STARE_WEAPON.equals(weapon.getId())) {
            return new PluginPick<>(new StareAI(weapon), PickPriority.MOD_SPECIFIC);
        }
        return null;
    }
}
