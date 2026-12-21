import pathmaker.campaign.PathmakerDiscovery;
import pathmaker.campaign.PathmakerRecoveryData;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import java.lang.reflect.*;
import java.util.*;

public class PathmakerDiscoveryTest {
    private static int count;
    private static void check(boolean ok, String text) {
        if (!ok) throw new AssertionError(text);
        System.out.println("PASS " + text); count++;
    }
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
    private static Object basic(Object obj, Method method, Object[] args) {
        if (method.getName().equals("hashCode")) return System.identityHashCode(obj);
        if (method.getName().equals("equals")) return obj == args[0];
        if (method.getName().equals("toString")) return method.getDeclaringClass().getSimpleName();
        Class<?> type = method.getReturnType();
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == float.class) return 0f;
        return null;
    }
    private static MarketAPI market(boolean conditionsOnly) {
        return proxy(MarketAPI.class, (obj, m, a) -> {
            if (m.getName().equals("isPlanetConditionMarketOnly")) return conditionsOnly;
            if (m.getName().equals("getSize")) return 4;
            return basic(obj,m,a);
        });
    }
    private static PlanetAPI planet(String id, String kind, MarketAPI market) {
        return proxy(PlanetAPI.class, (obj,m,a) -> {
            switch (m.getName()) {
                case "getId": return id;
                case "isStar": return "star".equals(kind);
                case "isMoon": return "moon".equals(kind);
                case "isGasGiant": return "gas".equals(kind);
                case "isExpired": return "expired".equals(kind);
                case "getMarket": return market;
                default: return basic(obj,m,a);
            }
        });
    }
    private static StarSystemAPI system(List<PlanetAPI> planets, boolean connected,
            boolean pulsar, boolean blackHole, String... tags) {
        Set<String> tagSet = new HashSet<>(Arrays.asList(tags));
        SectorEntityToken anchor = proxy(SectorEntityToken.class, PathmakerDiscoveryTest::basic);
        return proxy(StarSystemAPI.class, (obj,m,a) -> {
            switch (m.getName()) {
                case "hasTag": return tagSet.contains(a[0]);
                case "getHyperspaceAnchor": return connected ? anchor : null;
                case "hasPulsar": return pulsar;
                case "hasBlackHole": return blackHole;
                case "getPlanets": return planets;
                default: return basic(obj,m,a);
            }
        });
    }
    public static void main(String[] args) {
        PlanetAPI a = planet("a","normal",null);
        PlanetAPI b = planet("b","normal",market(true));
        PlanetAPI c = planet("c","normal",market(false));
        List<PlanetAPI> planets=Arrays.asList(a,b,c,planet("d","star",null),
            planet("e","gas",null),planet("f","moon",null),planet("g","expired",null));
        StarSystemAPI remote = system(planets,true,false,false);
        check(PathmakerDiscovery.eligiblePlanet(a),"uninhabited planet eligible");
        check(PathmakerDiscovery.eligiblePlanet(b),"condition-only planet eligible");
        check(!PathmakerDiscovery.eligiblePlanet(c),"colonized planet rejected");
        for (int i=3;i<planets.size();i++)
            check(!PathmakerDiscovery.eligiblePlanet(planets.get(i)),"unsuitable planet rejected "+i);
        check(PathmakerDiscovery.eligibleSystem(remote),"remote reachable system eligible");
        for (String tag : Arrays.asList(Tags.THEME_CORE, Tags.THEME_CORE_POPULATED, Tags.THEME_CORE_UNPOPULATED,
                Tags.THEME_HIDDEN, Tags.SYSTEM_CUT_OFF_FROM_HYPER, Tags.STAR_HIDDEN_ON_MAP)) {
            check(!PathmakerDiscovery.eligibleSystem(system(planets,true,false,false,tag)),"system exclusion: "+tag);
        }
        check(!PathmakerDiscovery.eligibleSystem(system(planets,false,false,false)),"unreachable system rejected");
        check(!PathmakerDiscovery.eligibleSystem(system(planets,true,true,false)),"pulsar system rejected");
        check(!PathmakerDiscovery.eligibleSystem(system(planets,true,false,true)),"black hole system rejected");
        Set<LocationAPI> occupied = new HashSet<>(); occupied.add(remote);
        check(PathmakerDiscovery.choosePlanet(Arrays.asList(remote),occupied,new Random(3))==null,"populated system rejected entirely");
        occupied.clear();
        PlanetAPI chosen = PathmakerDiscovery.choosePlanet(Arrays.asList(remote),occupied,new Random(3));
        check(chosen==a || chosen==b,"selection contains only eligible planets");
        check(chosen==PathmakerDiscovery.choosePlanet(Arrays.asList(remote),occupied,new Random(3)),"seed is deterministic");
        Set<PlanetAPI> selections = new HashSet<>();
        for (int i=0;i<100;i++) selections.add(PathmakerDiscovery.choosePlanet(Arrays.asList(remote),occupied,new Random(i*99991L)));
        check(selections.contains(a)&&selections.contains(b)&&selections.size()==2,"different seeds can select either planet");
        Map<String,Object> state=new HashMap<>();
        check(PathmakerDiscovery.shouldPlace(state),"new sector eligible");
        for (String value:Arrays.asList(PathmakerDiscovery.PLACED,PathmakerDiscovery.CUSTOM_START,PathmakerDiscovery.ALREADY_PRESENT)){
            state.put(PathmakerDiscovery.STATE,value);
            check(!PathmakerDiscovery.shouldPlace(state),"persistent state blocks repeat: "+value);
        }
        state.clear();
        SectorAPI sector=proxy(SectorAPI.class,(obj,m,args2)->m.getName().equals("getPersistentData")?state:basic(obj,m,args2));
        PathmakerDiscovery.markCustomStart(sector);
        check(!PathmakerDiscovery.shouldPlace(state),"custom start writes persistent exclusion");
        PathmakerRecoveryData data = new PathmakerRecoveryData();
        check(Boolean.FALSE.equals(data.storyPointRecovery), "no story point required");
        check(Boolean.TRUE.equals(data.notNowOptionExits), "leave without consuming wreck");
        FactionAPI faction = proxy(FactionAPI.class, (obj,m,a2) ->
            m.getName().equals("pickRandomShipName") ? "The Pathmaker" : basic(obj,m,a2));
        SectorAPI namingSector = proxy(SectorAPI.class, (obj,m,a2) ->
            m.getName().equals("getFaction") ? faction : basic(obj,m,a2));
        com.fs.starfarer.api.Global.setSector(namingSector);
        try {
            data.addShip(PathmakerDiscovery.VARIANT, ShipRecoverySpecial.ShipCondition.BATTERED, 0f);
        } finally {
            com.fs.starfarer.api.Global.setSector(null);
        }
        Object original = data.ships.get(0);
        Set<String> tags = new HashSet<>(Arrays.asList(Tags.EXPIRES, Tags.UNRECOVERABLE, PathmakerDiscovery.WRECK_TAG));
        SectorEntityToken wreck = proxy(SectorEntityToken.class, (obj,m,a2) -> {
            switch (m.getName()) {
                case "addTag": tags.add((String)a2[0]); return null;
                case "removeTag": tags.remove(a2[0]); return null;
                default: return basic(obj,m,a2);
            }
        });
        // Simulate the flags on an older serialized wreck and apply the migration twice.
        data.storyPointRecovery = null;
        data.notNowOptionExits = null;
        PathmakerDiscovery.protectWreck(wreck, data);
        PathmakerDiscovery.protectWreck(wreck, data);
        check(Boolean.FALSE.equals(data.storyPointRecovery), "old wreck gets guaranteed standard recovery");
        check(Boolean.TRUE.equals(data.notNowOptionExits), "old wreck can be left intact");
        check(tags.contains(Tags.SHIP_RECOVERABLE) && !tags.contains(Tags.UNRECOVERABLE), "explicit recoverable tags");
        check(!tags.contains(Tags.EXPIRES), "wreck does not expire");
        check(tags.contains(Tags.NOT_RANDOM_MISSION_TARGET), "exclude random mission reuse");
        check(tags.contains(PathmakerDiscovery.WRECK_TAG), "unique wreck identity preserved");
        check(data.ships.size()==1 && data.ships.get(0)==original, "migration preserves exactly one existing recovery entry");
        check(data.createSpecialPlugin() instanceof ShipRecoverySpecial,"native recovery implementation retained");
        check(PathmakerRecoveryData.INTRO[3].equals("Where there is no righteous path, one must be made."),"approved discovery motto");
        System.out.println("TOTAL "+count+" discovery assertions passed");
    }
}
