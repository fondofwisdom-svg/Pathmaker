import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.util.DynamicStatsAPI;
import pathmaker.martyrdom.Martyrdom;

public class SensorBaseTest {
    public static void main(String[] args) throws Exception {
        MutableStat profile = new MutableStat(90f), strength = new MutableStat(90f);
        String id = "pm_martyrdom";
        profile.modifyFlat(id, 60f); strength.modifyFlat(id, 60f);
        MutableStat supplies = new MutableStat(80f);
        StatBonus dp = new StatBonus();
        dp.modifyFlat(id,15f); // legacy surcharge
        DynamicStatsAPI dynamic = BugRegressionTest.proxy(DynamicStatsAPI.class,(n,a) ->
                n.equals("getMod") && Stats.DEPLOYMENT_POINTS_MOD.equals(a[0]) ? dp : null);
        MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class, (n,a) ->
                n.equals("getSensorProfile") ? profile : n.equals("getSensorStrength") ? strength :
                        n.equals("getDynamic") ? dynamic : n.equals("getSuppliesToRecover") ? supplies : null);
        Martyrdom mod = new Martyrdom();
        mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER, stats, id);
        BugRegressionTest.check("sensor profile base and effective value 150", profile.getBaseValue()==150f && profile.getModifiedValue()==150f);
        BugRegressionTest.check("sensor strength base and effective value 150", strength.getBaseValue()==150f && strength.getModifiedValue()==150f);
        strength.modifyPercent("external",20f);
        mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER, stats, id);
        BugRegressionTest.check("external sensor bonus applied to new base without stacking", strength.getModifiedValue()==180f);
        BugRegressionTest.check("Pathmaker native deployment cost is 80 DP after repeated stat application",
                Math.round(dp.computeEffective(supplies.getBaseValue()))==80 && dp.isUnmodified());
        BugRegressionTest.check("recovery supply cost remains 65", supplies.getBaseValue()==80f && supplies.getModifiedValue()==65f);
        dp.unmodify(id);
        supplies.unmodify(id);
        mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.DESTROYER, stats, id);
        BugRegressionTest.check("non-core hull size does not receive deployment surcharge",dp.isUnmodified() && supplies.getModifiedValue()==80f);
        java.lang.reflect.Field layerField = Class.forName("pathmaker.housings.WeaponHousings").getDeclaredField("HOUSING_LAYER");
        layerField.setAccessible(true);
        CombatEngineLayers layer = (CombatEngineLayers) layerField.get(null);
        BugRegressionTest.check("housing layer is before station weapons and fighters, after normal hulls",
                CombatEngineLayers.FRIGATES_LAYER.ordinal()<layer.ordinal() &&
                layer.ordinal()<CombatEngineLayers.STATION_WEAPONS_LAYER.ordinal() &&
                layer.ordinal()<CombatEngineLayers.FIGHTERS_LAYER.ordinal());
        System.out.println("PASS sensor, deployment cost and layer suite (7 assertions)");
    }
}
