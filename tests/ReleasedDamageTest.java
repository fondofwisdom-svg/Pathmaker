import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import java.lang.reflect.Method;
import java.util.Collections;
import org.lwjgl.util.vector.Vector2f;

/** Exercises the production transfer, including rotated and differently sized armor grids. */
public final class ReleasedDamageTest {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }
    private static boolean near(float a, float b) { return Math.abs(a-b)<.001f; }
    private static final class Grid {
        final float[][] cells;
        final float max;
        final ArmorGridAPI api;
        Grid(float[][] cells, float max, float angle, float spacing) {
            this.cells=cells; this.max=max;
            double radians=Math.toRadians(angle);
            api=BugRegressionTest.proxy(ArmorGridAPI.class,(name,args)->{
                switch(name) {
                    case "getGrid": return cells;
                    case "getMaxArmorInCell": return max;
                    case "getLocation":
                        float x=((Integer)args[0]-(cells.length-1)*.5f)*spacing;
                        float y=((Integer)args[1]-(cells[0].length-1)*.5f)*spacing;
                        return new Vector2f(100+(float)(x*Math.cos(radians)-y*Math.sin(radians)), 200+(float)(x*Math.sin(radians)+y*Math.cos(radians)));
                    case "setArmorValue": cells[(Integer)args[0]][(Integer)args[1]]=(Float)args[2]; break;
                }
                return null;
            });
        }
        float deficit() {
            float total=0; for(float[] row:cells) for(float v:row) total+=max-v; return total;
        }
    }
    private static final class Ship {
        float hp, engineHp=0;
        boolean disabled=true, armorSynced=false, decalsSynced=false;
        int repairs=0;
        final ShipAPI api;
        Ship(float hp,float max,Grid grid) {
            this.hp=hp;
            ShipEngineAPI nozzle=BugRegressionTest.proxy(ShipEngineAPI.class,(name,args)->{
                switch(name) {
                    case "getMaxHitpoints": return 100f;
                    case "getHitpoints": return engineHp;
                    case "isDisabled": return disabled;
                    case "repair": disabled=false; repairs++; break;
                    case "setHitpoints": engineHp=(Float)args[0]; break;
                } return null;
            });
            ShipEngineControllerAPI engines=BugRegressionTest.proxy(ShipEngineControllerAPI.class,(name,args)->
                name.equals("getShipEngines")?Collections.singletonList(nozzle):null);
            api=BugRegressionTest.proxy(ShipAPI.class,(name,args)->{
                switch(name) {
                    case "getMaxHitpoints": return max;
                    case "getHitpoints": return this.hp;
                    case "setHitpoints": this.hp=(Float)args[0]; break;
                    case "getArmorGrid": return grid.api;
                    case "getEngineController": return engines;
                    case "syncWithArmorGridState": armorSynced=true; break;
                    case "syncWeaponDecalsWithArmorDamage": decalsSynced=true; break;
                } return null;
            });
        }
    }
    public static void main(String[] args) throws Exception {
        Method transfer=BugRegressionTest.method(BugRegressionTest.cls("martyrdom.ReleasedDamage"),"transfer",ShipAPI.class,ShipAPI.class,boolean.class);
        Grid a=new Grid(new float[][]{{0,40},{25,50}},50,0,15);
        Grid b=new Grid(new float[][]{{50,50},{50,50}},50,0,15);
        Ship source=new Ship(2400,8000,a), target=new Ship(8000,8000,b);
        transfer.invoke(null,source.api,target.api,true);
        check("Rammer 2400 hull retained",near(target.hp,2400));
        check("identical armor grid preserves every damaged cell",near(b.cells[0][0],0)&&near(b.cells[0][1],40)&&near(b.cells[1][0],25)&&near(b.cells[1][1],50));
        check("armor and decals synchronized",target.armorSynced&&target.decalsSynced);
        check("released engine repaired to full health",target.repairs==1&&!target.disabled&&near(target.engineHp,100));
        check("attached hull armor and engine state not changed",near(source.hp,2400)&&near(a.deficit(),85)&&source.disabled&&source.repairs==0);
        for(float rotation:new float[]{90,-90}) {
            Grid old=new Grid(new float[][]{{0,50,50},{50,50,50}},50,0,15);
            Grid next=new Grid(new float[][]{{50,50},{50,50},{50,50}},50,rotation,15);
            transfer.invoke(null,new Ship(900,3000,old).api,new Ship(3000,3000,next).api,true);
            check("Hunter rotated "+rotation+" armor position and total loss",near(next.deficit(),50)&&near(rotation>0?next.cells[0][1]:next.cells[2][0],0));
        }
        Grid old=new Grid(new float[][]{{0,0},{50,50}},50,0,15);
        Grid next=new Grid(new float[][]{{50,50,50}},50,90,17);
        target=new Ship(6000,6000,next);
        transfer.invoke(null,new Ship(1234,6000,old).api,target.api,false);
        check("changed grid size conserves total armor deficit",near(next.deficit(),100));
        check("manual or later detachment preserves actual hull, not threshold reset",near(target.hp,1234));
        Grid clean=new Grid(new float[][]{{50}},50,0,15);
        Grid cleanDest=new Grid(new float[][]{{50}},50,0,15);
        target=new Ship(6000,6000,cleanDest);
        transfer.invoke(null,new Ship(6000,6000,clean).api,target.api,false);
        check("healthy retreat detach remains healthy",near(target.hp,6000)&&near(cleanDest.deficit(),0));
        Grid capped=new Grid(new float[][]{{50}},50,0,15);
        transfer.invoke(null,new Ship(1234,6000,old).api,new Ship(6000,6000,capped).api,false);
        check("grid capacity limit strips entire destination without negative armor",near(capped.cells[0][0],0));
        Grid one=new Grid(new float[][]{{50}},50,0,15);
        target=new Ship(8000,8000,one);
        transfer.invoke(null,new Ship(.25f,8000,clean).api,target.api,false);
        check("sub-one hull retained without minimum healing",near(target.hp,.25f));
        target=new Ship(9000,9000,one);
        transfer.invoke(null,new Ship(2400,8000,clean).api,target.api,false);
        check("different max hull retains absolute current HP on retreat",near(target.hp,2400));
        String[] roles = {"rammer","port hunter","starboard hunter","port cargo","starboard cargo"};
        float[] maxes = {8000,3000,3000,6000,6000};
        for (int i=0;i<roles.length;i++) {
            float maxHull = maxes[i];
            Grid stripped = new Grid(new float[][]{{0,25},{50,50}},50,0,15);
            Grid dest = new Grid(new float[][]{{50,50},{50,50}},50,0,15);
            Ship boosted = new Ship(maxHull*.9f,maxHull*3,stripped);
            Ship detached = new Ship(maxHull,maxHull,dest);
            transfer.invoke(null,boosted.api,detached.api,true);
            check(roles[i]+" boosted attached maximum cannot kill replacement",near(detached.hp,maxHull*.3f));
            check(roles[i]+" damage release preserves stripped and damaged armor cells",
                    near(dest.cells[0][0],0)&&near(dest.cells[0][1],25)&&near(dest.deficit(),75));
            detached = new Ship(maxHull*2,maxHull*2,new Grid(new float[][]{{50,50},{50,50}},50,0,15));
            transfer.invoke(null,boosted.api,detached.api,true);
            check(roles[i]+" damage release uses replacement maximum, even when boosted",near(detached.hp,maxHull*.6f));
            detached = new Ship(maxHull,maxHull,new Grid(new float[][]{{50,50},{50,50}},50,0,15));
            transfer.invoke(null,new Ship(maxHull*1.5f,maxHull*3,stripped).api,detached.api,false);
            check(roles[i]+" retreat current HP capped at replacement maximum",near(detached.hp,maxHull));
        }
        target=new Ship(8000,8000,new Grid(new float[][]{{50}},50,0,15));
        transfer.invoke(null,new Ship(1,8000,clean).api,target.api,true);
        check("damage release always starts at 30% even when attached HP was below threshold",near(target.hp,2400));
        System.out.println("PASS ReleasedDamage ("+passed+" assertions)");
    }
}
