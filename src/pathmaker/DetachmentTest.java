package pathmaker;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.*;
public class DetachmentTest extends BaseEveryFrameCombatPlugin {
 float elapsed=0,next=5;Set<ShipAPI> triggered=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
 public void advance(float amount,List<InputEventAPI> events){CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused()||e.isCombatOver())return;elapsed+=amount;if(elapsed<next)return;for(ShipAPI root:e.getShips())if(Martyrdom.core(root)&&root.isAlive())for(ShipAPI m:root.getChildModulesCopy())if(Martyrdom.module(m)&&m.isAlive()&&!triggered.contains(m)){triggered.add(m);m.setHitpoints(m.getMaxHitpoints()*.30f);next=elapsed+6;return;}}
}
