package pathmaker;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.combat.*;
public class StareModPlugin extends BaseModPlugin {
 @Override public PluginPick<AutofireAIPlugin> pickWeaponAutofireAI(WeaponAPI w) {
  if ("pm_ludds_breath".equals(w.getId())) return new PluginPick<AutofireAIPlugin>(new BreathAI(w), PickPriority.MOD_SPECIFIC);
  if (!"pm_ludds_stare".equals(w.getId())) return null;
  return new PluginPick<AutofireAIPlugin>(new StareAI(w), PickPriority.MOD_SPECIFIC);
 }
}
