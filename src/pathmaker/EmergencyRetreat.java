package pathmaker;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

/** Irreversible, battle-local transformation of the original deployed ship. */
final class EmergencyRetreat {
    private static final String ID="pm_emergency_retreat";
    private static final String SPRITE="graphics/ships/pathmaker/pm2_core_retreat.png";
    private boolean attempted=false, active=false;
    private float exhaustTimer=0f;

    void advance(CombatEngineAPI engine, ShipAPI ship, float amount) {
        if (!attempted) {
            attempted=true;
            try {
                activate(engine,ship);
                active=true;
            } catch (Exception ex) {
                // Do not respawn or repeatedly rotate a partially transformed ship.
                System.err.println("Pathmaker emergency retreat activation failed: "+ex);
                ex.printStackTrace();
                return;
            }
        }
        if (!active) return;
        // Reassert the retreat state if the original assignment has been cancelled.
        if (!ship.isRetreating() && !ship.isDirectRetreat()) ship.setRetreating(true,true);
        ship.setRenderEngines(false);
        if (engine.getPlayerShip()==ship) engine.maintainStatusForPlayerShip(ID,
                "graphics/ships/pathmaker/pm2_core.png", "Emergency propulsion",
                "Retreat configuration active", false);
        Global.getSoundPlayer().playLoop("pm_retreat_thrust",ship,.9f,.20f,ship.getLocation(),ship.getVelocity(),.15f,.25f);
        exhaustTimer+=amount;
        if (exhaustTimer>=0.035f) {
            exhaustTimer=0f;
            exhaust(engine,ship);
        }
    }

    private void activate(CombatEngineAPI engine, ShipAPI ship) throws Exception {
        // Resolve the texture before making any changes to the live entity.
        Global.getSettings().loadTexture(SPRITE);
        SpriteAPI old=ship.getSpriteAPI();
        SpriteAPI reversed=Global.getSettings().getSprite(SPRITE);
        float width=old.getWidth(),height=old.getHeight(),cx=old.getCenterX(),cy=old.getCenterY();
        reversed.setSize(width,height);
        reversed.setCenter(width-cx,height-cy);
        reversed.setColor(old.getColor());
        reversed.setAlphaMult(old.getAlphaMult());
        float facing=(ship.getFacing()+180f)%360f;
        // Preserve the original hull, fleet member, armor grid, weapon state, flux and CR.
        // Only the visual orientation and movement modifiers are changed.
        ship.setSprite(reversed);
        // Render the retreat hull ourselves: the native renderer can cache the old texture.
        // The reversed art follows logical facing, keeping the visible nose unchanged.
        ship.setDoNotRenderSprite(true);
        engine.addLayeredRenderingPlugin(new BaseCombatLayeredRenderingPlugin(CombatEngineLayers.CAPITAL_SHIPS_LAYER) {
            @Override public float getRenderRadius(){return 100000f;}
            @Override public boolean isExpired(){return !engine.isEntityInPlay(ship)||!ship.isAlive();}
            @Override public void advance(float amount){ship.setDoNotRenderSprite(true);}
            @Override public void cleanup(){ship.setDoNotRenderSprite(false);}
            @Override public void render(CombatEngineLayers layer, ViewportAPI viewport){
                if(isExpired()||ship.isDoNotRender())return;
                reversed.setAngle(ship.getFacing()-90f);
                reversed.setColor(ship.getSpriteAPI().getColor());
                reversed.setAlphaMult(ship.getSpriteAPI().getAlphaMult());
                Vector2f offset=ship.getRenderOffset();
                reversed.renderAtCenter(ship.getLocation().x+(offset==null?0:offset.x),ship.getLocation().y+(offset==null?0:offset.y));
            }
        });
        ship.getSpriteAPI().setSize(width,height);
        ship.getSpriteAPI().setCenter(width-cx,height-cy);
        ship.setFacing(facing);
        ship.setAngularVelocity(0f);
        ship.getSpriteAPI().setAngle(facing-90f);
        // Rotate runtime collision polygons, so the rotated sprite still occupies the same footprint.
        Set<BoundsAPI.SegmentAPI> visited=Collections.newSetFromMap(new IdentityHashMap<BoundsAPI.SegmentAPI,Boolean>());
        flipBounds(ship.getExactBounds(),ship,visited);
        flipBounds(ship.getVisualBounds(),ship,visited);
        MutableShipStatsAPI stats=ship.getMutableStats();
        stats.getMaxSpeed().modifyFlat(ID,98f);
        stats.getAcceleration().modifyFlat(ID,61f);
        stats.getDeceleration().modifyFlat(ID,41f);
        stats.getMaxTurnRate().modifyFlat(ID,11f);
        stats.getTurnAcceleration().modifyFlat(ID,16f);
        ship.setRenderEngines(false);
        ship.setRetreating(true,true);
        engine.addFloatingText(ship.getLocation(),"EMERGENCY PROPULSION",28,Color.ORANGE,ship,1.5f,1f);
    }

    private static void flipBounds(BoundsAPI bounds,ShipAPI ship,Set<BoundsAPI.SegmentAPI> visited) {
        if(bounds==null || bounds.getOrigSegments()==null)return;
        for(BoundsAPI.SegmentAPI segment:bounds.getOrigSegments()) if(visited.add(segment)) {
            Vector2f a=segment.getP1(),b=segment.getP2();
            segment.set(-a.x,-a.y,-b.x,-b.y);
        }
        bounds.update(ship.getLocation(),ship.getFacing());
    }

    private static void exhaust(CombatEngineAPI engine, ShipAPI ship) {
        // Original artwork has six concealed nozzles at the visual nose. After the
        // logical reversal the visible nose is 180 degrees from the new facing.
        float nose=ship.getFacing()+180f;
        float[] offsets={68f,53f,38f,-38f,-53f,-68f};
        for(float lateral:offsets) {
            Vector2f origin=Martyrdom.point(Martyrdom.point(ship.getLocation(),nose,126f),nose+90f,lateral);
            Vector2f velocity=Martyrdom.point(new Vector2f(ship.getVelocity()),nose,290f);
            engine.addSmoothParticle(origin,velocity,26f,0.85f,0.20f,new Color(255,159,53,220));
            engine.addHitParticle(origin,velocity,11f,1f,0.11f,new Color(255,239,182,255));
        }
    }
}
