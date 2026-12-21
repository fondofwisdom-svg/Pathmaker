import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import pathmaker.PathmakerIds;
import pathmaker.housings.RefitSlotOverlay;

public class RefitSlotOverlayTest {
    private static ShipHullSpecAPI hull(String id, boolean damaged) {
        return BugRegressionTest.proxy(ShipHullSpecAPI.class, (n,a) -> {
            if (n.equals("getHullId")) return id;
            if (n.equals("isDHull")) return damaged;
            return null;
        });
    }

    public static void main(String[] args) {
        String[] moduleIds = { PathmakerIds.ASSAULT_HULL, PathmakerIds.PORT_HULL,
                PathmakerIds.STARBOARD_HULL, PathmakerIds.TRANSPORT_HULL,
                PathmakerIds.STARBOARD_TRANSPORT_HULL };
        for (String id : moduleIds) {
            BugRegressionTest.check(id + " selected module gets overlay",
                    RefitSlotOverlay.appliesTo(hull(id, false), true));
            BugRegressionTest.check(id + " damaged module gets overlay",
                    RefitSlotOverlay.appliesTo(hull(id + "_default_D", true), true));
            BugRegressionTest.check(id + " unselected module unaffected",
                    !RefitSlotOverlay.appliesTo(hull(id, false), false));
            BugRegressionTest.check(id + " released module unaffected",
                    !RefitSlotOverlay.appliesTo(hull(id + "_released", false), true));
        }
        BugRegressionTest.check("core unaffected", !RefitSlotOverlay.appliesTo(hull(PathmakerIds.CORE_HULL, false), true));
        BugRegressionTest.check("other mods unaffected", !RefitSlotOverlay.appliesTo(hull("other_module", false), true));
        BugRegressionTest.check("null hull safe", !RefitSlotOverlay.appliesTo(null, true));
        BugRegressionTest.check("RC10 enabled", RefitSlotOverlay.supportedVersion("Starsector 0.98.5a-RC10"));
        BugRegressionTest.check("other release disabled", !RefitSlotOverlay.supportedVersion("0.98.5a-RC9"));
        BugRegressionTest.check("unknown release disabled", !RefitSlotOverlay.supportedVersion(null));
        System.out.println("PASS refit overlay policy (26 assertions)");
    }
}
