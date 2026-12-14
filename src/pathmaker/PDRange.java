package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.List;
public class PDRange extends BaseEveryFrameCombatPlugin {
 public void advance(float amount,List<InputEventAPI> events){
  CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isCombatOver())return;
  for(ShipAPI s:e.getShips())if(s.getOwner()==0)for(WeaponAPI w:s.getAllWeapons())if(!"pm_ludds_stare".equals(w.getId())){w.setForceDisabled(true);w.setForceNoFireOneFrame(true);}
 }
}
