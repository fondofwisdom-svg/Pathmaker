import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import java.lang.reflect.Method;
import java.util.*;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;
import pathmaker.martyrdom.Martyrdom;
import pathmaker.guardians.GuardianFormation;

/** Regression: a damaged campaign ship must keep its scripted role in subsequent combats. */
public final class DamagedHullIdentityTest {

    private static ShipHullSpecAPI spec(String id, boolean damaged, String parent, String base) {
        return BugRegressionTest.proxy(ShipHullSpecAPI.class, (n,a) -> {
            switch(n) {
                case "getHullId": return id;
                case "isDHull": return damaged;
                case "getDParentHullId": return parent;
                case "getBaseHullId": return base;
            }
            return null;
        });
    }

    private static ShipAPI ship(ShipHullSpecAPI hull) {
        return BugRegressionTest.proxy(ShipAPI.class, (n,a) -> n.equals("getHullSpec") ? hull : null);
    }

    public static void main(String[] args) throws Exception {
        String coreId = PathmakerIds.CORE_HULL;
        String[] moduleIds = {PathmakerIds.ASSAULT_HULL, PathmakerIds.PORT_HULL,
                PathmakerIds.STARBOARD_HULL, PathmakerIds.TRANSPORT_HULL, PathmakerIds.STARBOARD_TRANSPORT_HULL};
        BugRegressionTest.check("ordinary core recognized", PathmakerShips.isCore(ship(spec(coreId,false,null,coreId))));
        BugRegressionTest.check("default D-hull core recognized even without parent metadata",
                PathmakerShips.isCore(ship(spec(coreId+"_default_D",true,null,null))));
        BugRegressionTest.check("repeated damaged suffix still recognized",
                PathmakerShips.isCore(ship(spec(coreId+"_default_D_default_D",true,null,null))));
        BugRegressionTest.check("explicit D-parent core recognized", PathmakerShips.isCore(ship(spec("pm_damaged",true,coreId,null))));
        BugRegressionTest.check("D-hull base fallback recognized", PathmakerShips.isCore(ship(spec("pm_damaged",true,null,coreId))));
        BugRegressionTest.check("unrelated damaged cruiser not treated as core", !PathmakerShips.isCore(ship(spec("eagle_default_D",true,null,"eagle"))));
        BugRegressionTest.check("unrelated derivative not treated as core", !PathmakerShips.isCore(ship(spec("some_custom_skin",false,null,coreId))));
        BugRegressionTest.check("null ship is not a core", !PathmakerShips.isCore(null));
        for (String id : moduleIds) {
            BugRegressionTest.check(id+" ordinary module recognized", PathmakerShips.isDetachableModule(ship(spec(id,false,null,id))));
            BugRegressionTest.check(id+" damaged module recognized", PathmakerShips.isDetachableModule(ship(spec(id+"_default_D",true,null,id))));
            BugRegressionTest.check(id+" damaged module resolves original release hull id",
                    (PathmakerShips.hullIdentity(spec(id+"_default_D",true,null,id))+PathmakerIds.RELEASED_SUFFIX).equals(id+"_released"));
            BugRegressionTest.check(id+" damaged released hull not mistaken for attached module",
                    !PathmakerShips.isDetachableModule(ship(spec(id+"_released_default_D",true,null,id+"_released"))));
            BugRegressionTest.check(id+" damaged released identity stays released",
                    PathmakerShips.hullIdentity(spec(id+"_released_default_D",true,null,id+"_released")).equals(id+"_released"));
        }
        // Use the actual controller entry points, registered afresh per combat. Simulate
        // a core with an increasing number of D-mods but no hull-id changes beyond the native D spec.
        Martyrdom hullmod = new Martyrdom();
        Set<EveryFrameCombatPlugin> uniqueControllers = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int dmods=0; dmods<=5; dmods++) {
            final int count = dmods;
            ShipHullSpecAPI assaultSpec = spec("pm_assault"+(count>0?"_default_D":""),count>0,null,"pm_assault");
            ShipHullSpecAPI coreSpec = spec(coreId+(count>0?"_default_D":""),count>0,null,coreId);
            List<String> damagedMods = new ArrayList<>();
            for (int i=0;i<count;i++) damagedMods.add("test_dmod_"+i);
            int[] variantAccesses = {0};
            int[] listenerAdds = {0};
            ShipAPI assault = BugRegressionTest.proxy(ShipAPI.class,(n,a) -> {
                switch(n) {
                    case "getHullSpec": return assaultSpec;
                    case "isAlive": return true;
                    case "getHullLevel": return 1f;
                    case "addListener": listenerAdds[0]++; break;
                }
                return null;
            });
            Map<String, MutableStat> stats = new HashMap<>();
            MutableShipStatsAPI statApi = BugRegressionTest.proxy(MutableShipStatsAPI.class,(n,a)->stats.computeIfAbsent(n,k->new MutableStat(22)));
            ShipEngineControllerAPI engines = BugRegressionTest.proxy(ShipEngineControllerAPI.class,(n,a)->null);
            boolean[] regroup = {false};
            ShipAPI core = BugRegressionTest.proxy(ShipAPI.class,(n,a) -> {
                switch(n) {
                    case "getHullSpec": return coreSpec;
                    case "getVariant": variantAccesses[0]++; return null;
                    case "isAlive": return true;
                    case "getChildModulesCopy": return Collections.singletonList(assault);
                    case "getEngineController": return engines;
                    case "getMutableStats": return statApi;
                    case "setPullBackFighters": regroup[0]=(Boolean)a[0]; break;
                }
                return null;
            });
            CombatFleetManagerAPI fleetManager = BugRegressionTest.proxy(CombatFleetManagerAPI.class,(n,a)->null);
            Map<String,Object> custom = new HashMap<>();
            List<EveryFrameCombatPlugin> plugins = new ArrayList<>();
            CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,(n,a) -> {
                switch(n) {
                    case "getCustomData": return custom;
                    case "getShips": return Arrays.asList(core,assault);
                    case "isEntityInPlay": return true;
                    case "getFleetManager": return fleetManager;
                    case "addPlugin": plugins.add((EveryFrameCombatPlugin)a[0]); break;
                }
                return null;
            });
            Global.setCombatEngine(engine);
            try {
                hullmod.advanceInCombat(core,.1f);
                hullmod.advanceInCombat(core,.1f);
                BugRegressionTest.check(count+" D-mods: exactly one controller of each kind registered",
                        plugins.size()==2 && uniqueControllers.add(plugins.get(0)) && uniqueControllers.add(plugins.get(1)));
                for (EveryFrameCombatPlugin plugin : plugins) plugin.advance(.1f,Collections.emptyList());
                BugRegressionTest.check(count+" D-mods: Guardians locked in formation mode",regroup[0]);
                BugRegressionTest.check(count+" D-mods: sacrificial architecture attaches module listener",listenerAdds[0]==1);
                BugRegressionTest.check(count+" D-mods: damage list untouched",damagedMods.size()==count && variantAccesses[0]==0);
                Method find = BugRegressionTest.method(BugRegressionTest.cls("weapons.answer.CannonRecoil"),"findAssaultModule",CombatEngineAPI.class,ShipAPI.class);
                BugRegressionTest.check(count+" D-mods: cannon recoil recognizes assault",find.invoke(null,engine,core)==assault);
            } finally { Global.setCombatEngine(null); }
        }
        System.out.println("PASS damaged hull identity suite (63 assertions)");
    }
}
