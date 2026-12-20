import com.fs.starfarer.api.combat.*;
import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

/** Uses actual MutableStat and the production controller with simulated combat entities. */
public final class PropulsionTest {
    private static int passed;
    private static void check(String label, boolean ok) { if (!ok) throw new AssertionError(label); System.out.println("PASS " + label); passed++; }
    private static boolean near(float a,float b) { return Math.abs(a-b)<.001f; }
    private static final class State {
        final Map<String,MutableStat> stats = new HashMap<>();
        final MutableShipStatsAPI api = BugRegressionTest.proxy(MutableShipStatsAPI.class,(n,a)->stats.get(n));
        State() { stats.put("getMaxSpeed",new MutableStat(22)); stats.put("getAcceleration",new MutableStat(9)); stats.put("getDeceleration",new MutableStat(9)); stats.put("getMaxTurnRate",new MutableStat(4)); stats.put("getTurnAcceleration",new MutableStat(4)); }
        boolean matches(float speed,float acceleration) { return near(stats.get("getMaxSpeed").getModifiedValue(),speed) && near(stats.get("getAcceleration").getModifiedValue(),acceleration); }
    }
    private static final class Cargo {
        boolean alive=true, hulk=false, inPlay=true, flamedOut=false;
        final boolean[] disabled={false,false,false,false};
        final List<ShipEngineControllerAPI.ShipEngineAPI> engines=new ArrayList<>();
        final ShipAPI ship;
        Cargo(String hullId) {
            for (int i=0;i<disabled.length;i++) { final int index=i; engines.add(BugRegressionTest.proxy(ShipEngineControllerAPI.ShipEngineAPI.class,(n,a)->n.equals("isDisabled")?disabled[index]:null)); }
            ShipHullSpecAPI hull=BugRegressionTest.proxy(ShipHullSpecAPI.class,(n,a)->n.equals("getHullId")?hullId:null);
            ShipEngineControllerAPI controller=BugRegressionTest.proxy(ShipEngineControllerAPI.class,(n,a)->n.equals("getShipEngines")?engines:n.equals("isFlamedOut")?flamedOut:null);
            ship=BugRegressionTest.proxy(ShipAPI.class,(n,a)->{switch(n){case "getHullSpec":return hull;case "isAlive":return alive;case "isHulk":return hulk;case "getEngineController":return controller;}return null;});
        }
    }
    public static void main(String[] args) throws Exception {
        State state=new State();
        Cargo left=new Cargo("pm_transport_default_D"),right=new Cargo("pm_transport_r"),hunter=new Cargo("pm_port");
        List<ShipAPI> children=new ArrayList<>(Arrays.asList(left.ship,right.ship,hunter.ship));
        ShipEngineControllerAPI idleController=BugRegressionTest.proxy(ShipEngineControllerAPI.class,(n,a)->null);
        boolean[] renderRear={true}, retreat={false};
        float[] facing={90f}; int[] owner={0};
        Vector2f location=new Vector2f(), velocity=new Vector2f();
        boolean[] alive={true}, hulk={false};
        List<ShipCommand> commands=new ArrayList<>(), blocked=new ArrayList<>();
        ShipAPI core=BugRegressionTest.proxy(ShipAPI.class,(n,a)->{switch(n){case "getFacing":return facing[0];case "getOwner":return owner[0];case "giveCommand":commands.add((ShipCommand)a[0]);break;case "blockCommandForOneFrame":blocked.add((ShipCommand)a[0]);break;case "getMutableStats":return state.api;case "getChildModulesCopy":return children;case "getEngineController":return idleController;case "getLocation":return location;case "getVelocity":return velocity;case "getCollisionRadius":return 251f;case "isAlive":return alive[0];case "isHulk":return hulk[0];case "setRetreating":retreat[0]=(Boolean)a[0];break;case "isRetreating":return retreat[0];case "setRenderEngines":renderRear[0]=(Boolean)a[0];break;}return null;});
        CombatEngineAPI engine=BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->n.equals("isEntityInPlay")?(a[0]==left.ship?left.inPlay:a[0]==right.ship?right.inPlay:true):null);
        Class<?> controllerType=Class.forName("pathmaker.martyrdom.Martyrdom$Controller");
        Object controller=controllerType.getConstructor().newInstance();
        Method update=BugRegressionTest.method(controllerType,"updateCargoPropulsion",CombatEngineAPI.class,ShipAPI.class,float.class);
        update.invoke(controller,engine,core,.1f);
        check("damaged-id and ordinary healthy cargo modules add 50 speed and 27.5 acceleration; hunters excluded",state.matches(72,36.5f));
        check("healthy cargo maneuverability",near(state.stats.get("getDeceleration").getModifiedValue(),15)&&near(state.stats.get("getMaxTurnRate").getModifiedValue(),6)&&near(state.stats.get("getTurnAcceleration").getModifiedValue(),8));
        update.invoke(controller,engine,core,.1f);
        check("unchanged contribution does not stack",state.matches(72,36.5f));
        left.disabled[0]=left.disabled[1]=true;
        update.invoke(controller,engine,core,.1f);
        check("damaged engines reduce only their own module's contribution",state.matches(59.5f,29.625f));
        check("damaged cargo maneuverability scales",near(state.stats.get("getDeceleration").getModifiedValue(),13.5f)&&near(state.stats.get("getMaxTurnRate").getModifiedValue(),5.5f)&&near(state.stats.get("getTurnAcceleration").getModifiedValue(),7));
        right.flamedOut=true;
        update.invoke(controller,engine,core,.1f);
        check("flamed-out module contributes no thrust",state.matches(34.5f,15.875f));
        right.flamedOut=false; left.inPlay=false;
        update.invoke(controller,engine,core,.1f);
        check("removed module stops contributing immediately",state.matches(47,22.75f));
        children.remove(left.ship); children.remove(right.ship);
        update.invoke(controller,engine,core,.1f);
        check("both cargo modules detached restores original core stats",state.matches(22,9));
        check("cargo modifier is removed rather than left at zero",state.stats.get("getMaxSpeed").getFlatStatMod("pm_cargo_propulsion")==null && state.stats.get("getAcceleration").getFlatStatMod("pm_cargo_propulsion")==null);
        check("detachment restores maneuverability",near(state.stats.get("getDeceleration").getModifiedValue(),9)&&near(state.stats.get("getMaxTurnRate").getModifiedValue(),4)&&near(state.stats.get("getTurnAcceleration").getModifiedValue(),4));
        Class<?> retreatType=Class.forName("pathmaker.martyrdom.EmergencyRetreat");
        Method boost=BugRegressionTest.method(retreatType,"applyPropulsion",MutableShipStatsAPI.class);
        boost.invoke(null,state.api); boost.invoke(null,state.api);
        check("emergency bonus is +98 speed and +61 acceleration, does not stack",state.matches(120,70));
        check("emergency braking and turn bonuses retained",near(state.stats.get("getDeceleration").getModifiedValue(),50)&&near(state.stats.get("getMaxTurnRate").getModifiedValue(),15)&&near(state.stats.get("getTurnAcceleration").getModifiedValue(),20));
        Object emergency=BugRegressionTest.construct(retreatType,new Class<?>[0]);
        Method advance=BugRegressionTest.method(retreatType,"advance",CombatEngineAPI.class,ShipAPI.class,float.class);
        state.stats.values().forEach(MutableStat::unmodify);
        List<Vector2f> exhaustOrigins=new ArrayList<>();
        CombatEngineAPI particles=BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->{if(n.equals("addSmoothParticle"))exhaustOrigins.add(new Vector2f((Vector2f)a[0]));return null;});
        advance.invoke(emergency,particles,core,.1f);
        check("activation orders retreat and boosts without native graphics or reflection",retreat[0]&&state.matches(120,70));
        check("aligned core commands backwards and blocks forward",commands.contains(ShipCommand.ACCELERATE_BACKWARDS)&&blocked.contains(ShipCommand.ACCELERATE));
        check("activation suppresses native rear engines and emits six front trails",!renderRear[0]&&exhaustOrigins.size()==6);
        check("exhaust originates on unchanged nose",exhaustOrigins.stream().allMatch(v->near(v.y,122f)));
        check("activation preserves actual hull heading",near(facing[0],90f));
        commands.clear();blocked.clear();exhaustOrigins.clear();facing[0]=0f;
        advance.invoke(emergency,particles,core,.1f);
        check("misaligned core turns and brakes instead of thrusting away from exit",commands.contains(ShipCommand.TURN_LEFT)&&commands.contains(ShipCommand.DECELERATE)&&!commands.contains(ShipCommand.ACCELERATE_BACKWARDS)&&exhaustOrigins.isEmpty());
        commands.clear();blocked.clear();facing[0]=270f;owner[0]=1;
        advance.invoke(emergency,particles,core,.1f);
        check("enemy core reverses toward opposite edge",commands.contains(ShipCommand.ACCELERATE_BACKWARDS));
        check("repeated advance does not stack boost",state.matches(120,70));
        Method edge=BugRegressionTest.method(retreatType,"atExitEdge",ShipAPI.class,float.class,int.class);
        owner[0]=0; facing[0]=90f; velocity.y=-170f; location.y=-9600f;
        check("no exit before reaching boundary envelope",!(Boolean)edge.invoke(null,core,20000f,-1));
        location.y=-9750f;
        check("player stern-first exit qualifies at boundary",(Boolean)edge.invoke(null,core,20000f,-1));
        velocity.y=1f;
        check("inward travel cannot trigger exit",!(Boolean)edge.invoke(null,core,20000f,-1));
        velocity.y=-170f; retreat[0]=false;
        check("uncommitted core cannot trigger exit",!(Boolean)edge.invoke(null,core,20000f,-1));
        retreat[0]=true; alive[0]=false;
        check("dead core cannot escape",!(Boolean)edge.invoke(null,core,20000f,-1));
        alive[0]=true; hulk[0]=true;
        check("hulk cannot escape",!(Boolean)edge.invoke(null,core,20000f,-1));
        hulk[0]=false; owner[0]=1; location.y=9750f; velocity.y=170f;
        check("enemy exit uses positive edge",(Boolean)edge.invoke(null,core,20000f,1));
        check("opposite boundary cannot trigger exit",!(Boolean)edge.invoke(null,core,20000f,-1));
        Method direction=BugRegressionTest.method(retreatType,"exitDirection",int.class,com.fs.starfarer.api.fleet.FleetGoal.class,com.fs.starfarer.api.fleet.FleetGoal.class);
        check("escape goal uses positive Y regardless of side",(Integer)direction.invoke(null,0,com.fs.starfarer.api.fleet.FleetGoal.ESCAPE,com.fs.starfarer.api.fleet.FleetGoal.ATTACK)==1);
        check("pursuer retreats toward negative Y",(Integer)direction.invoke(null,1,com.fs.starfarer.api.fleet.FleetGoal.ATTACK,com.fs.starfarer.api.fleet.FleetGoal.ESCAPE)==-1);
        Method handoff=BugRegressionTest.method(retreatType,"handOffAtExit",ShipAPI.class,float.class,int.class);
        location.y=-9750f; retreat[0]=false;
        handoff.invoke(null,core,20000f,-1);
        check("handoff sets native retreat and crosses RC10 exit margin",retreat[0]&&near(location.y,-10550f));
        location.y=-10600f;
        handoff.invoke(null,core,20000f,-1);
        check("handoff does not move an already farther-out ship inward",near(location.y,-10600f));
        location.y=9750f;
        handoff.invoke(null,core,20000f,1);
        check("positive edge handoff crosses native margin",near(location.y,10550f));
        System.out.println("PASS propulsion suite ("+passed+" assertions)");
    }
}
