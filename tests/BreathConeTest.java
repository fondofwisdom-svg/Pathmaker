import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import java.awt.geom.Line2D;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.weapons.breath.BreathAI;

/** Exact rectangular hull outlines and active shield arcs; no bounding-circle hits. */
public final class BreathConeTest {
    private static final FluxTrackerAPI FLUX = BugRegressionTest.proxy(FluxTrackerAPI.class,(n,a)->null);

    private static final class Hull {
        final Vector2f centre;
        final List<BoundsAPI.SegmentAPI> edges = new ArrayList<>();
        final float x0,y0,x1,y1;
        final ShipAPI ship;
        ShieldAPI shield;
        boolean fighter;
        Hull(float cx,float cy,float x0,float y0,float x1,float y1) {
            centre=new Vector2f(cx,cy);
            this.x0=x0; this.x1=x1; this.y0=y0; this.y1=y1;
            Vector2f[] corners = {new Vector2f(x0,y0),new Vector2f(x1,y0),new Vector2f(x1,y1),new Vector2f(x0,y1)};
            for(int i=0;i<4;i++) {
                final Vector2f start=corners[i], end=corners[(i+1)%4];
                edges.add(BugRegressionTest.proxy(BoundsAPI.SegmentAPI.class,(n,a)->n.equals("getP1")?start:n.equals("getP2")?end:null));
            }
            BoundsAPI bounds=BugRegressionTest.proxy(BoundsAPI.class,(n,a)->n.equals("getSegments")?edges:null);
            ship=BugRegressionTest.proxy(ShipAPI.class,(n,a)->{
                switch(n) {
                    case "getLocation": return centre;
                    case "getOwner": return 1;
                    case "isAlive": case "isTargetable": return true;
                    case "isFighter": return fighter;
                    case "getExactBounds": return bounds;
                    case "getCollisionRadius": return 500f; // intentionally oversized
                    case "getCollisionClass": return CollisionClass.SHIP;
                    case "getFluxTracker": return FLUX;
                    case "getShield": return shield;
                    case "isPointInBounds":
                        Vector2f point=(Vector2f)a[0];
                        return point.x>=x0&&point.x<=x1&&point.y>=y0&&point.y<=y1;
                    case "checkCollisionVsRay":
                        Vector2f from=(Vector2f)a[0],to=(Vector2f)a[1];
                        for(BoundsAPI.SegmentAPI edge:edges) {
                            if(Line2D.linesIntersect(from.x,from.y,to.x,to.y,edge.getP1().x,edge.getP1().y,edge.getP2().x,edge.getP2().y)) return edge.getP1();
                        }
                        return null;
                }
                return null;
            });
        }
    }
    public static void main(String[] args) throws Exception {
        java.lang.reflect.Method hits=BugRegressionTest.method(BreathAI.class,"coneHits",ShipAPI.class,Vector2f.class,float.class,float.class);
        Vector2f muzzle=new Vector2f(34,0);
        Hull irrelevantCircle=new Hull(800,0,750,150,850,250);
        BugRegressionTest.check("Breath rejects empty collision circle in current cone",!(Boolean)hits.invoke(null,irrelevantCircle.ship,muzzle,0f,1000f));
        Hull edge=new Hull(800,240,750,55,850,90);
        BugRegressionTest.check("Breath hits exposed hull edge in inner lane while centre outside cone",(Boolean)hits.invoke(null,edge.ship,muzzle,0f,1000f));
        Hull outOfRange=new Hull(1200,0,1050,-20,1300,20);
        BugRegressionTest.check("Breath rejects real hull outside muzzle range",!(Boolean)hits.invoke(null,outOfRange.ship,muzzle,0f,1000f));
        Hull barelyInRange=new Hull(1300,0,1020,-10,1400,10);
        BugRegressionTest.check("Breath accepts hull edge in range although centre out of range",(Boolean)hits.invoke(null,barelyInRange.ship,muzzle,0f,1000f));
        Hull shieldTarget=new Hull(1200,0,1150,-20,1250,20);
        boolean[] raised={true},arcFacing={true};
        shieldTarget.shield=BugRegressionTest.proxy(ShieldAPI.class,(n,a)->{
            switch(n){
                case "isOn": return raised[0];
                case "getLocation": return new Vector2f(1200,0);
                case "getRadius": return 250f;
                case "isWithinArc": return arcFacing[0];
            }
            return null;
        });
        BugRegressionTest.check("Breath accepts real raised shield contact",(Boolean)hits.invoke(null,shieldTarget.ship,muzzle,0f,1000f));
        arcFacing[0]=false;
        BugRegressionTest.check("Breath rejects uncovered shield arc",!(Boolean)hits.invoke(null,shieldTarget.ship,muzzle,0f,1000f));
        arcFacing[0]=true; raised[0]=false;
        BugRegressionTest.check("Breath rejects lowered shield",!(Boolean)hits.invoke(null,shieldTarget.ship,muzzle,0f,1000f));

        List<ShipAPI> ships=new ArrayList<>();
        float[] shipFacing={0},localArc={0};
        String[] hullId={"pm_port"};
        int[] forcedFire={0};
        ShipHullSpecAPI sourceSpec=BugRegressionTest.proxy(ShipHullSpecAPI.class,(n,a)->n.equals("getHullId")?hullId[0]:null);
        ShipAPI source=BugRegressionTest.proxy(ShipAPI.class,(n,a)->{
            if(n.equals("getFacing")) return shipFacing[0];
            if(n.equals("getHullSpec")) return sourceSpec;
            if(n.equals("isAlive")) return true;
            if(n.equals("getFluxTracker")) return FLUX;
            return null;
        });
        CombatEngineAPI engine=BugRegressionTest.proxy(CombatEngineAPI.class,(n,a)->n.equals("getShips")?ships:n.equals("isEntityInPlay")?(a[0]==source || ships.contains(a[0])):null);
        float[] bearing={0},arc={20};
        WeaponAPI weapon=BugRegressionTest.proxy(WeaponAPI.class,(n,a)->{
            switch(n) {
                case "getShip": return source;
                case "getLocation": return new Vector2f();
                case "getFirePoint": return pathmaker.Geometry.offset(new Vector2f(),bearing[0],34);
                case "getArc": return arc[0];
                case "getArcFacing": return localArc[0];
                case "setForceFireOneFrame": if((Boolean)a[0]) forcedFire[0]++; break;
                case "getCurrAngle": return bearing[0];
                case "getRange": return 1000f;
            }
            return null;
        });
        Global.setCombatEngine(engine);
        try {
            ships.add(irrelevantCircle.ship);
            BreathAI ai=new BreathAI(weapon);
            ai.advance(.2f);
            BugRegressionTest.check("Autofire holds while aimed at empty circle",!ai.shouldFire());
            ships.clear(); ships.add(edge.ship);
            ai.advance(.2f);
            BugRegressionTest.check("Autofire finds accessible edge of off-centre hull",ai.getTargetShip()==edge.ship && ai.getTarget()!=null && ai.shouldFire());
            bearing[0]=-20;
            ai.advance(.2f);
            BugRegressionTest.check("Autofire holds while actual muzzle faces away",!ai.shouldFire());
            bearing[0]=0;
            ai.advance(.2f);
            BugRegressionTest.check("Autofire resumes when real inner spray intersects",ai.shouldFire());
            // This station-like outline has a nominal centre that is not a good
            // aim point; a reachable exposed side takes more of the actual spray.
            Hull awkward=new Hull(800,0,750,60,850,180);
            ships.clear(); ships.add(awkward.ship);
            arc[0]=90f; ai.advance(.2f);
            java.lang.reflect.Method coverage=BugRegressionTest.method(BreathAI.class,"coneCoverage",ShipAPI.class,Vector2f.class,float.class,float.class);
            float selected=pathmaker.Geometry.angleTo(new Vector2f(),ai.getTarget());
            Vector2f selectedMuzzle=pathmaker.Geometry.offset(new Vector2f(),selected,34);
            int selectedCoverage=(Integer)coverage.invoke(null,awkward.ship,selectedMuzzle,selected,1000f);
            int centreCoverage=(Integer)coverage.invoke(null,awkward.ship,muzzle,0f,1000f);
            BugRegressionTest.check("Breath aims at the actual exposed hull to improve spray coverage",selectedCoverage>centreCoverage && selected>0);
            ships.clear(); ships.add(edge.ship);
            edge.fighter=true;
            ai.advance(.2f);
            BugRegressionTest.check("Autofire still rejects fighters",!ai.shouldFire());

            // Native arc facing is local to the ship. Test rotated combat headings,
            // across both attached and detached Hunter variants, including D-hulls.
            arc[0]=200f;
            String[] variants={"pm_port","pm_starboard","pm_port_released","pm_starboard_released","pm_starboard_default_D","pm_starboard_released_default_D"};
            float[] arcCenters={75,-75,-15,15,-75,15};
            for(int i=0;i<variants.length;i++) {
                hullId[0]=variants[i];
                localArc[0]=arcCenters[i];
                boolean starboard=variants[i].contains("starboard");
                for(float heading:new float[]{0,90,180,270}) {
                    shipFacing[0]=heading;
                    bearing[0]=heading+localArc[0];
                    Vector2f enemy=pathmaker.Geometry.offset(new Vector2f(),bearing[0],800f);
                    Hull rotatedTarget=new Hull(enemy.x,enemy.y,enemy.x-15,enemy.y-15,enemy.x+15,enemy.y+15);
                    ships.clear(); ships.add(rotatedTarget.ship);
                    forcedFire[0]=0;
                    BreathAI rotatedAI=new BreathAI(weapon);
                    rotatedAI.advance(.2f);
                    BugRegressionTest.check(variants[i]+" heading "+heading+" targets world-space arc",
                        rotatedAI.shouldFire() && rotatedAI.getTargetShip()==rotatedTarget.ship
                        && Math.abs(pathmaker.Geometry.aimError(bearing[0],pathmaker.Geometry.angleTo(new Vector2f(),rotatedAI.getTarget())))<10f);
                    BugRegressionTest.check(variants[i]+" heading "+heading+" force-fire respects side",
                        starboard?forcedFire[0]==1:forcedFire[0]==0);
                    bearing[0]+=60f;
                    rotatedAI.advance(.2f);
                    BugRegressionTest.check(variants[i]+" heading "+heading+" does not force-fire away from actual enemy",
                        !rotatedAI.shouldFire() && (starboard?forcedFire[0]==1:forcedFire[0]==0));
                }
            }
        } finally { Global.setCombatEngine(null); }
    }
}
