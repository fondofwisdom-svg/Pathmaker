import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.PathmakerIds;
import pathmaker.StareModPlugin;
import pathmaker.weapons.prayers.PrayerGuidance;

/** Native command selection and target handling using simulated combat entities. */
public final class PrayerGuidanceTest {
    static class Target {
        final Vector2f location;
        boolean alive = true, phased, targetable = true;
        int owner = 1;
        final ShipAPI ship;
        Target(float x, float y) {
            location = new Vector2f(x,y);
            ship = BugRegressionTest.proxy(ShipAPI.class,(n,a)->{
                switch(n) {
                    case "getLocation": return location;
                    case "getVelocity": return new Vector2f();
                    case "getOwner": return owner;
                    case "isAlive": return alive;
                    case "isPhased": return phased;
                    case "isTargetable": return targetable;
                }
                return null;
            });
        }
    }
    public static void main(String[] args) {
        List<ShipAPI> ships = new ArrayList<>();
        List<ShipCommand> commands = new ArrayList<>();
        Target left = new Target(1000,1000), right = new Target(1000,-1000), friend = new Target(10,0);
        friend.owner = 0;
        Collections.addAll(ships,left.ship,right.ship,friend.ship);
        CombatEngineAPI engine = BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->{
            if(n.equals("getShips")) return ships;
            if(n.equals("isEntityInPlay")) return ships.contains(a[0]);
            return null;
        });
        float[] facing = {0}, angularVelocity = {0};
        String[] projectile = {PathmakerIds.PRAYERS_PROJECTILE};
        MissileAPI missile = BugRegressionTest.proxy(MissileAPI.class,(n,a)->{
            switch(n) {
                case "getLocation": case "getVelocity": return new Vector2f();
                case "getOwner": return 0;
                case "getFacing": return facing[0];
                case "getAngularVelocity": return angularVelocity[0];
                case "getMaxSpeed": return 200f;
                case "getMaxTurnRate": return 80f;
                case "getTurnAcceleration": return 120f;
                case "getProjectileSpecId": return projectile[0];
                case "giveCommand": commands.add((ShipCommand)a[0]); break;
                case "setAngularVelocity": throw new AssertionError("Should use native steering");
            }
            return null;
        });
        Global.setCombatEngine(engine);
        try {
            PrayerGuidance guidance = new PrayerGuidance(missile,left.ship);
            guidance.advance(.64f);
            BugRegressionTest.check("Prayers ejection stays straight and accelerates",commands.equals(Collections.singletonList(ShipCommand.ACCELERATE)));
            commands.clear(); guidance.advance(.02f);
            BugRegressionTest.check("Prayers turn left after ejection",commands.contains(ShipCommand.TURN_LEFT));
            commands.clear(); guidance.setTarget(right.ship); guidance.advance(.02f);
            BugRegressionTest.check("Prayers turn right after ejection",commands.contains(ShipCommand.TURN_RIGHT));
            commands.clear(); guidance.setTarget(friend.ship);
            BugRegressionTest.check("Friendly redirect cannot replace valid lock",guidance.getTarget()==right.ship);
            right.alive=false; guidance.advance(.32f);
            BugRegressionTest.check("Prayers reacquire after target dies",guidance.getTarget()==left.ship && commands.contains(ShipCommand.TURN_LEFT));
            commands.clear(); facing[0]=45; guidance.advance(.02f);
            BugRegressionTest.check("Aligned Prayers maintain straight thrust",commands.equals(Collections.singletonList(ShipCommand.ACCELERATE)));
            commands.clear(); angularVelocity[0]=30; guidance.advance(.02f);
            BugRegressionTest.check("Prayers counter-steer to arrest angular momentum",commands.contains(ShipCommand.TURN_RIGHT));
            commands.clear(); angularVelocity[0]=0; left.phased=true; guidance.advance(.32f);
            BugRegressionTest.check("No valid targets: no turn or friendly lock",guidance.getTarget()==null && commands.equals(Collections.singletonList(ShipCommand.ACCELERATE)));
            commands.clear(); left.phased=false; facing[0]=0; guidance.advance(.32f);
            BugRegressionTest.check("Prayers reacquire after phase ends",guidance.getTarget()==left.ship && commands.contains(ShipCommand.TURN_LEFT));
            StareModPlugin plugin = new StareModPlugin();
            BugRegressionTest.check("Native AI hook selects PrayerGuidance",plugin.pickMissileAI(missile,null).plugin instanceof PrayerGuidance);
            projectile[0]="other_missile";
            BugRegressionTest.check("Native AI hook leaves other missiles alone",plugin.pickMissileAI(missile,null)==null);
        } finally { Global.setCombatEngine(null); }
    }
}
