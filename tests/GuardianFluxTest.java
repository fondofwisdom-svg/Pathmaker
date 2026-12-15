import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import pathmaker.guardians.GuardianFlux;

/** Exercises the actual native-stat configuration without a combat engine. */
public final class GuardianFluxTest {
    public static void main(String[] args) {
        MutableStat hard = new MutableStat(0f);
        MutableStat dissipation = new MutableStat(50f);
        MutableShipStatsAPI stats = BugRegressionTest.proxy(MutableShipStatsAPI.class,
            (name, values) -> name.equals("getHardFluxDissipationFraction") ? hard :
                name.equals("getFluxDissipation") ? dissipation : null);
        GuardianFlux mod = new GuardianFlux();
        mod.applyEffectsBeforeShipCreation(HullSize.CRUISER, stats, "guardian");
        if (hard.getModifiedValue() != 0f) throw new AssertionError("non-fighter unaffected");
        mod.applyEffectsBeforeShipCreation(HullSize.FIGHTER, stats, "guardian");
        if (hard.getModifiedValue() != 1f) throw new AssertionError("full native hard flux recovery");
        mod.applyEffectsBeforeShipCreation(HullSize.FIGHTER, stats, "guardian");
        if (hard.getModifiedValue() != 1f) throw new AssertionError("no stacking on repeated stat application");
        if (dissipation.getModifiedValue() != 50f) throw new AssertionError("normal 50 flux budget unchanged");
        System.out.println("PASS Guardian flux: non-fighter excluded, fraction 1, no stacking, normal budget unchanged (4 assertions)");
    }
}
