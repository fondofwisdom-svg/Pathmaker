import com.fs.starfarer.api.combat.*;
import pathmaker.martyrdom.Martyrdom;

public class SensorBaseTest {
    public static void main(String[] args) throws Exception {
        MutableStat profile = new MutableStat(90f), strength = new MutableStat(90f);
        String id = "pm_martyrdom";
        profile.modifyFlat(id, 60f); strength.modifyFlat(id, 60f);
        MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class, (n,a) ->
                n.equals("getSensorProfile") ? profile : n.equals("getSensorStrength") ? strength : null);
        Martyrdom mod = new Martyrdom();
        mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER, stats, id);
        BugRegressionTest.check("sensor profile base and effective value 150", profile.getBaseValue()==150f && profile.getModifiedValue()==150f);
        BugRegressionTest.check("sensor strength base and effective value 150", strength.getBaseValue()==150f && strength.getModifiedValue()==150f);
        strength.modifyPercent("external",20f);
        mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER, stats, id);
        BugRegressionTest.check("external sensor bonus applied to new base without stacking", strength.getModifiedValue()==180f);
        java.lang.reflect.Field layerField = Class.forName("pathmaker.housings.WeaponHousings").getDeclaredField("HOUSING_LAYER");
        layerField.setAccessible(true);
        CombatEngineLayers layer = (CombatEngineLayers) layerField.get(null);
        BugRegressionTest.check("housing layer is before station weapons and fighters, after normal hulls",
                CombatEngineLayers.FRIGATES_LAYER.ordinal()<layer.ordinal() &&
                layer.ordinal()<CombatEngineLayers.STATION_WEAPONS_LAYER.ordinal() &&
                layer.ordinal()<CombatEngineLayers.FIGHTERS_LAYER.ordinal());
        System.out.println("PASS sensor and layer suite (4 assertions)");
    }
}
