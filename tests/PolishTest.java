import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import java.lang.reflect.*;
import java.util.*;
import pathmaker.guardians.GuardianFormation;

/** Headless checks for the alpha polish patch; rendering and native map behavior require the game. */
public final class PolishTest {
    private static int passed;
    private static void check(String label, boolean result) {
        if (!result) throw new AssertionError(label);
        passed++;
        System.out.println("PASS " + label);
    }
    private static boolean near(float a, float b) { return Math.abs(a-b) < .001f; }
    public static void main(String[] args) throws Exception {
        Class<?> slotType = BugRegressionTest.cls("guardians.GuardianFormation$OrbitSlot");
        Object slot = BugRegressionTest.construct(slotType, new Class<?>[]{float.class}, 0f);
        Method move = BugRegressionTest.method(slotType,"advance",float.class,float.class);
        float first = (Float) move.invoke(slot, 90f, .1f);
        check("redistribution eases in", first > 0 && first < 1);
        float last = first, peak = 0, finalStep = 0;
        boolean monotonic = true;
        for (int i=0; i<30; i++) {
            float next = (Float) move.invoke(slot, 90f, .1f);
            finalStep = next-last;
            peak = Math.max(peak, finalStep/.1f);
            monotonic &= next >= last && next <= 90f;
            last = next;
        }
        check("redistribution is monotonic and reaches its slot", monotonic && near(last,90));
        check("redistribution caps relative correction speed", peak <= 45.1f);
        check("settled slot stays fixed relative to orbit", near((Float)move.invoke(slot,90f,1f),90f));
        Object wrap = BugRegressionTest.construct(slotType, new Class<?>[]{float.class},350f);
        float wrapped = (Float)move.invoke(wrap,10f,.1f);
        check("redistribution chooses shorter wrapped route",wrapped>350f && wrapped<360f);
        check("paused redistribution does not advance",near((Float)move.invoke(wrap,10f,0f),wrapped));
        boolean[] regroup = {false}; int[] calls = {0};
        ShipHullSpecAPI coreHull = BugRegressionTest.proxy(ShipHullSpecAPI.class,(n,a)->n.equals("getHullId")?"pm_pathmaker":null);
        ShipAPI core = BugRegressionTest.proxy(ShipAPI.class,(n,a)->{
            if(n.equals("getHullSpec")) return coreHull;
            if(n.equals("isAlive")) return true;
            if(n.equals("setPullBackFighters")){regroup[0]=(Boolean)a[0]; calls[0]++;}
            return null;
        });
        CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->n.equals("getShips")?Collections.singletonList(core):null);
        Global.setCombatEngine(engine);
        GuardianFormation formation = new GuardianFormation();
        formation.advance(.1f,Collections.emptyList());
        check("core locked to Regroup even before replacement launches",regroup[0] && calls[0]==1);
        regroup[0]=false;
        formation.advance(.1f,Collections.emptyList());
        check("Engage override is reset",regroup[0] && calls[0]==2);
        Global.setCombatEngine(null);
        Class<?> controller = BugRegressionTest.cls("martyrdom.Martyrdom$Controller");
        Method flame = BugRegressionTest.method(controller,"nextCargoFlame",float.class,boolean.class,float.class);
        float idle = (Float)flame.invoke(null,.18f,false,1f);
        check("idle exhaust retained",near(idle,.18f));
        float ramp = (Float)flame.invoke(null,idle,true,.1f);
        check("exhaust ramps up rather than jumping",ramp>idle && ramp<1);
        float full = (Float)flame.invoke(null,ramp,true,5f);
        check("sustained acceleration reaches full exhaust",near(full,1f));
        float coast = (Float)flame.invoke(null,full,false,.1f);
        check("exhaust fades gradually",coast>idle && coast<full);
        check("idle exhaust restored",near((Float)flame.invoke(null,coast,false,5f),idle));
        Class<?> martyr = BugRegressionTest.cls("martyrdom.Martyrdom");
        Method allied = BugRegressionTest.method(martyr,"releasedIsAlly",ShipAPI.class);
        check("player detached craft becomes allied",(Boolean)allied.invoke(null,core));
        ShipAPI enemy = BugRegressionTest.proxy(ShipAPI.class,(n,a)->n.equals("getOwner")?1:null);
        check("enemy craft does not become player ally",!(Boolean)allied.invoke(null,enemy));
        ShipAPI ally = BugRegressionTest.proxy(ShipAPI.class,(n,a)->n.equals("isAlly")?true:n.equals("getOwner")?0:null);
        check("allied parent retains allied designation",(Boolean)allied.invoke(null,ally));
        MutableStat speed = new MutableStat(200);
        speed.modifyFlat("pm_ram_charge",400);
        boolean[] deactivated = {false};
        MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class,(n,a)->n.equals("getMaxSpeed")?speed:null);
        ShipSystemAPI system = BugRegressionTest.proxy(ShipSystemAPI.class,(n,a)->{if(n.equals("isActive"))return true;if(n.equals("deactivate"))deactivated[0]=true;return null;});
        ShipAPI ram = BugRegressionTest.proxy(ShipAPI.class,(n,a)->n.equals("getMutableStats")?stats:n.equals("getSystem")?system:null);
        Class<?> pursuit = BugRegressionTest.cls("martyrdom.Pursuit");
        Object ai = BugRegressionTest.construct(pursuit,new Class<?>[]{ShipAPI.class,ShipAPI.class,String.class,float.class},ram,core,"pm_assault",0f);
        BugRegressionTest.method(pursuit,"cancelCharge").invoke(ai);
        check("Rammer charge cancellation removes +400 bonus and stops Burn Drive",near(speed.getModifiedValue(),200f)&&deactivated[0]);
        System.out.println("PASS polish suite ("+passed+" assertions)");
    }
}
