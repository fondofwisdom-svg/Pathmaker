package pathmaker;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.combat.AutofireAIPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import pathmaker.weapons.prayers.PrayerGuidance;
import pathmaker.weapons.breath.BreathAI;
import pathmaker.weapons.answer.AnswerAI;
import pathmaker.weapons.stare.StareAI;

// Mod plugin named in mod_info.json ("modPlugin"); BaseModPlugin hooks are game callbacks we override as needed.
public class StareModPlugin extends BaseModPlugin {
    @Override public void onGameLoad(boolean newGame) {
        if (newGame) pathmaker.nex.PathmakerStart.finish();
        com.fs.starfarer.api.campaign.SectorAPI sector = com.fs.starfarer.api.Global.getSector();
        try {
            pathmaker.campaign.PathmakerDiscovery.ensure(sector);
        } catch (RuntimeException ex) {
            com.fs.starfarer.api.Global.getLogger(StareModPlugin.class).warn("Pathmaker discovery could not initialize; will retry on load.", ex);
        }
        // Refit-only UI attachment; neither registration is serialized.
        sector.getListenerManager().removeListenerOfClass(pathmaker.housings.RefitSlotOverlay.class);
        sector.removeTransientScriptsOfClass(pathmaker.housings.RefitSlotOverlay.class);
        pathmaker.housings.RefitSlotOverlay slotOverlay = new pathmaker.housings.RefitSlotOverlay();
        sector.addTransientScript(slotOverlay);
        sector.getListenerManager().addListener(slotOverlay, true);
        if (!sector.hasScript(pathmaker.campaign.FlockRecruitment.class)) {
            sector.addScript(new pathmaker.campaign.FlockRecruitment());
        }
    }

    // Register Prayers at native AI selection as well as in the manual launcher.
    // Never override guidance for another mod's missile or a conventional weapon.
    @Override
    public PluginPick<MissileAIPlugin> pickMissileAI(MissileAPI missile, ShipAPI launchingShip) {
        if (missile != null && PathmakerIds.PRAYERS_PROJECTILE.equals(missile.getProjectileSpecId())) {
            return new PluginPick<>(new PrayerGuidance(missile, null), PickPriority.MOD_SPECIFIC);
        }
        return null;
    }

    // Game asks which autofire AI each weapon uses; we supply ours for Answer, Breath and Stare, null means "use default".
    // PluginPick pairs the AI with a PickPriority; MOD_SPECIFIC outranks general picks from other mods.
    @Override
    public PluginPick<AutofireAIPlugin> pickWeaponAutofireAI(WeaponAPI weapon) {
        if (PathmakerIds.ANSWER_WEAPON.equals(weapon.getId())) {
            return new PluginPick<>(new AnswerAI(weapon), PickPriority.MOD_SPECIFIC);
        }
        if (PathmakerIds.BREATH_WEAPON.equals(weapon.getId())) {
            return new PluginPick<>(new BreathAI(weapon), PickPriority.MOD_SPECIFIC);
        }
        if (PathmakerIds.STARE_WEAPON.equals(weapon.getId())) {
            return new PluginPick<>(new StareAI(weapon), PickPriority.MOD_SPECIFIC);
        }
        return null;
    }
}
