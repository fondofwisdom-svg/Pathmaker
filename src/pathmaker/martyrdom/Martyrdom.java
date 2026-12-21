package pathmaker.martyrdom;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SoundAPI;
import com.fs.starfarer.api.SoundPlayerAPI;
import com.fs.starfarer.api.combat.BaseCombatLayeredRenderingPlugin;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatAssignmentType;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatFleetManagerAPI;
import com.fs.starfarer.api.combat.CombatTaskManagerAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.listeners.HullDamageAboutToBeTakenListener;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.loading.VariantSource;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;
import pathmaker.Geometry;
import pathmaker.PathmakerIds;
import pathmaker.PathmakerShips;
import pathmaker.guardians.GuardianFormation;

// "Sacrificial Architecture" hull mod on the Pathmaker core: damaged modules break off and become suicide ships.
// The game makes one shared instance of a hull mod class for all ships, so per-battle state lives in Controller.
public class Martyrdom extends BaseHullMod {
    public static final String KEY = "pm_martyrdom_controller";
    public static final String DAMAGE_TEST_KEY = "pm_detachment_damage_test";
    // Modifier id for the damage reduction a module gets while it detaches.
    public static final String PROTECT = "pm_release_protection";
    static final float RELEASE_HULL_LEVEL = .30f;
    private static final float PROTECTION_DAMAGE_MULT = .1f;
    private static final float RELEASED_CR = .7f;

    @Override
    public void applyEffectsBeforeShipCreation(ShipAPI.HullSize hullSize, MutableShipStatsAPI stats, String id) {
        if (hullSize != ShipAPI.HullSize.CRUISER) return;
        // Native DP uses the recovery-supply base (80); actual recovery costs use the modified stat.
        // Remove any legacy DP bonus and retain the approved 65-supply recovery cost.
        stats.getDynamic().getMod(Stats.DEPLOYMENT_POINTS_MOD).unmodify(id);
        stats.getSuppliesToRecover().modifyFlat(id, -15f);
        stats.getSensorProfile().unmodifyFlat(id);
        stats.getSensorProfile().setBaseValue(150f);
        stats.getSensorStrength().unmodifyFlat(id);
        stats.getSensorStrength().setBaseValue(150f);
    }

    // Called every frame for each ship with this hull mod (amount = seconds since last frame).
    // Adds one Controller per battle; engine custom data is a map that lasts for the battle.
    @Override
    public void advanceInCombat(ShipAPI ship, float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused() || !ship.isAlive()) return;
        if (!engine.getCustomData().containsKey(KEY)) {
            Controller controller = new Controller();
            engine.getCustomData().put(KEY, controller);
            engine.addPlugin(controller);
            GuardianFormation.install(engine);
        }
    }

    // Turns the 90% damage reduction on or off. Stat modifiers are keyed by id, so unmodify(PROTECT) removes only ours.
    static void setReleaseProtection(ShipAPI ship, boolean protectedNow) {
        MutableShipStatsAPI stats = ship.getMutableStats();
        MutableStat[] damageTakenStats = {
                stats.getHullDamageTakenMult(),
                stats.getArmorDamageTakenMult(),
                stats.getEmpDamageTakenMult(),
                stats.getEngineDamageTakenMult(),
                stats.getWeaponDamageTakenMult()
        };
        for (MutableStat damageTaken : damageTakenStats) {
            if (protectedNow) damageTaken.modifyMult(PROTECT, PROTECTION_DAMAGE_MULT);
            else damageTaken.unmodify(PROTECT);
        }
    }

    // Disables the core's Ludd's Answer cannon, used once the assault module is gone.
    static void disableCannon(ShipAPI core) {
        for (WeaponAPI weapon : core.getAllWeapons()) {
            if (!PathmakerIds.ANSWER_WEAPON.equals(weapon.getId())) continue;
            weapon.setForceDisabled(true);
            weapon.setForceNoFireOneFrame(true);
        }
    }

    // Damage listener on each module that keeps it alive until it has detached.
    static class Threshold implements HullDamageAboutToBeTakenListener {
        boolean releasePending = false;
        boolean spent = false;

        // Clamp the triggering hit to 30%, then cancel hull hits until the replacement has spawned.
        // Never restore hull that was already lost.
        @Override
        public boolean notifyAboutToTakeHullDamage(Object param, ShipAPI ship, Vector2f point, float damageAmount) {
            if (spent) return false;
            if (releasePending) return true;
            if (ship.getHitpoints() - damageAmount <= ship.getMaxHitpoints() * RELEASE_HULL_LEVEL) {
                ship.setHitpoints(Math.min(ship.getHitpoints(), ship.getMaxHitpoints() * RELEASE_HULL_LEVEL));
                releasePending = true;
                return true;
            }
            return false;
        }
    }

    // Per-module release progress; releaseTimer is -1 until the release starts.
    static class ModuleState {
        final Threshold threshold = new Threshold();
        float releaseTimer = -1;
        boolean released = false;
        boolean damageTriggered = false;
    }

    // Combat plugin (engine.addPlugin), so advance() runs every frame; handles every Pathmaker core in the battle.
    public static class Controller extends BaseEveryFrameCombatPlugin {
        private static final String RETREAT_AUDIO_KEY = "pm_retreat_audio_once";
        private static final float RELEASE_DELAY = .8f;
        private static final float RETREAT_RELEASE_DELAY = .12f;
        private static final float RELEASE_FLUX_FRACTION = .25f;
        private static final String CARGO_PROPULSION_ID = "pm_cargo_propulsion";
        // One healthy attached cargo bank contributes 25% of its released hull's baseline
        // propulsion (100 speed, 55 acceleration). Never use temporary pursuit boosts.
        private static final float CARGO_SPEED_BONUS = 25f;
        private static final float CARGO_ACCELERATION_BONUS = 13.75f;
        private static final float CARGO_DECELERATION_BONUS = 3f;
        private static final float CARGO_TURN_RATE_BONUS = 1f;
        private static final float CARGO_TURN_ACCELERATION_BONUS = 2f;
        private final Map<ShipAPI, Float> cargoContributions = new IdentityHashMap<>();
        private final Map<ShipAPI, Float> cargoFlames = new IdentityHashMap<>();
        private static final float CARGO_IDLE_FLAME = .18f;
        private static final float CARGO_FLAME_RESPONSE = 3f;

        private final EngagementPersonality engagement = new EngagementPersonality();
        private final List<Pursuit> releasedModules = new ArrayList<>();
        // IdentityHashMap compares ships with ==, the safe choice for game objects as keys.
        private final Map<ShipAPI, ModuleState> moduleStates = new IdentityHashMap<>();
        private final Map<ShipAPI, EmergencyRetreat> emergencyRetreats = new IdentityHashMap<>();
        // Cores stay in here for the rest of the battle once ordered to retreat.
        private final Set<ShipAPI> retreatCommitted = Collections.newSetFromMap(new IdentityHashMap<>());

        // Each frame: explode released modules that died, then update every living core.
        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine == null) return;
            if (engine.isPaused() && !engine.isCombatOver()) return;
            for (Iterator<Map.Entry<ShipAPI, EmergencyRetreat>> iterator = emergencyRetreats.entrySet().iterator(); iterator.hasNext(); ) {
                Map.Entry<ShipAPI, EmergencyRetreat> entry = iterator.next();
                if (!engine.isEntityInPlay(entry.getKey())) {
                    entry.getValue().reportDeparture();
                    retreatCommitted.remove(entry.getKey());
                    iterator.remove();
                }
            }
            if (engine.isCombatOver()) {
                stopRetreatAudio(engine);
                return;
            }

            cargoFlames.keySet().removeIf(module -> !module.isAlive() || !engine.isEntityInPlay(module));
            detonateDestroyedReleasedModules(engine);
            // Copy the list: releasing a module spawns a ship while we loop.
            for (ShipAPI core : new ArrayList<>(engine.getShips())) {
                if (PathmakerShips.isCore(core) && core.isAlive()) advanceCore(engine, core, amount);
            }
        }

        // Gives killed released modules their weaker death blast and drops finished or departed ones.
        private void detonateDestroyedReleasedModules(CombatEngineAPI engine) {
            for (Iterator<Pursuit> iterator = releasedModules.iterator(); iterator.hasNext(); ) {
                Pursuit pursuit = iterator.next();
                if (pursuit.finished) {
                    iterator.remove();
                    continue;
                }
                ShipAPI releasedShip = pursuit.releasedShip;
                if (!releasedShip.isAlive() || releasedShip.isHulk() || releasedShip.getHitpoints() <= 0) {
                    pursuit.blast(engine, null, false);
                    iterator.remove();
                } else if (!engine.isEntityInPlay(releasedShip)) {
                    iterator.remove();
                }
            }
        }

        // Per-core update: retreat check and music, cannon, modules, transport thrust, emergency retreat.
        private void advanceCore(CombatEngineAPI engine, ShipAPI core, float amount) {
            if (isRetreatOrdered(engine, core)) retreatCommitted.add(core);
            boolean retreating = retreatCommitted.contains(core);
            engagement.update(core, retreating);
            // Owner is the side: 0 player, 1 enemy, 100 neutral.
            if (retreating && core.getOwner() == PathmakerIds.PLAYER_OWNER && !engine.getCustomData().containsKey(RETREAT_AUDIO_KEY)) {
                try {
                    startRetreatAudio(engine);
                } catch (RuntimeException ex) {
                    System.err.println("Pathmaker retreat audio failed: " + ex);
                }
            }
            if (!hasLiveAssaultModule(engine, core)) disableCannon(core);
            for (ShipAPI module : core.getChildModulesCopy()) {
                if (PathmakerShips.isDetachableModule(module) && module.isAlive()) advanceModule(engine, core, module, retreating, amount);
            }
            updateCargoPropulsion(engine, core, amount);
            boolean bareCore = !hasAttachedModule(core);
            if (!hasLiveAssaultModule(engine, core)) CoreArtwork.expose(core, bareCore);
            if (retreating && bareCore) {
                EmergencyRetreat emergencyRetreat = emergencyRetreats.get(core);
                if (emergencyRetreat == null) {
                    emergencyRetreat = new EmergencyRetreat();
                    emergencyRetreats.put(core, emergencyRetreat);
                }
                emergencyRetreat.advance(engine, core, amount);
            }
        }

        // True if a living assault module is still attached.
        private static boolean hasLiveAssaultModule(CombatEngineAPI engine, ShipAPI core) {
            for (ShipAPI module : core.getChildModulesCopy()) {
                if (PathmakerIds.ASSAULT_HULL.equals(PathmakerShips.hullIdentity(module)) && module.isAlive() && engine.isEntityInPlay(module)) {
                    return true;
                }
            }
            return false;
        }

        // True if any detachable module is still attached.
        private static boolean hasAttachedModule(ShipAPI core) {
            for (ShipAPI module : core.getChildModulesCopy()) {
                if (PathmakerShips.isDetachableModule(module) && module.isAlive()) return true;
            }
            return false;
        }

        // Starts a module's release at 30% hull or on retreat, waits out the delay, then releases it.
        private void advanceModule(CombatEngineAPI engine, ShipAPI core, ShipAPI module, boolean retreating, float amount) {
            ModuleState state = moduleStates.get(module);
            if (state == null) {
                state = new ModuleState();
                moduleStates.put(module, state);
                module.addListener(state.threshold);
            }
            if (state.released) return;

            if (state.releaseTimer < 0) {
                boolean damageTriggered = state.threshold.releasePending || module.getHullLevel() <= RELEASE_HULL_LEVEL;
                if (damageTriggered || retreating) beginRelease(engine, module, state, damageTriggered);
            }
            if (state.releaseTimer < 0) return;
            state.releaseTimer += amount;
            module.setHoldFireOneFrame(true);
            if (state.releaseTimer < (retreating ? RETREAT_RELEASE_DELAY : RELEASE_DELAY)) return;

            // Set before trying so a failed release is not retried every frame.
            state.released = true;
            try {
                releasedModules.add(release(engine, core, module, state));
            } catch (RuntimeException ex) {
                // The replacement is cleaned up by release() if setup fails.
                System.err.println("Pathmaker module release failed: " + ex);
                ex.printStackTrace();
                state.threshold.spent = true;
                module.removeListener(state.threshold);
                setReleaseProtection(module, false);
            }
        }

        // Protects the module, forces a vent as the visible warning and shows floating text.
        private static void beginRelease(CombatEngineAPI engine, ShipAPI module, ModuleState state, boolean damageTriggered) {
            // Latch the cause before setting the pending flag; later retreat orders do not change it.
            state.damageTriggered = damageTriggered;
            state.releaseTimer = 0;
            state.threshold.releasePending = true;
            setReleaseProtection(module, true);
            // Raise flux to at least 25% so the vent is visible even on an empty module.
            module.getFluxTracker().setCurrFlux(Math.max(module.getFluxTracker().getCurrFlux(), module.getMaxFlux() * RELEASE_FLUX_FRACTION));
            module.getFluxTracker().ventFlux();
            engine.addFloatingText(module.getLocation(), "MARTYR RELEASE", 24, Color.ORANGE, module, 1, 1);
        }

        // True if the core is retreating, its side is in full retreat, or it has a retreat order.
        boolean isRetreatOrdered(CombatEngineAPI engine, ShipAPI core) {
            if (core.isRetreating() || core.isDirectRetreat()) return true;
            CombatTaskManagerAPI taskManager = engine.getFleetManager(core.getOwner()).getTaskManager(core.isAlly());
            if (taskManager == null) return false;
            CombatFleetManagerAPI.AssignmentInfo assignment = taskManager.getAssignmentFor(core);
            return taskManager.isInFullRetreat() || (assignment != null && assignment.getType() == CombatAssignmentType.RETREAT);
        }

        // Lights the transport modules' engines while the core thrusts and adds speed per working nozzle share.
        private void updateCargoPropulsion(CombatEngineAPI engine, ShipAPI core, float amount) {
            float propulsionContribution = 0f;
            boolean thrusting = core.getEngineController().isAccelerating() && !core.getEngineController().isFlamedOut();
            for (ShipAPI module : core.getChildModulesCopy()) {
                String hullId = PathmakerShips.hullIdentity(module);
                if (!hullId.equals(PathmakerIds.TRANSPORT_HULL) && !hullId.equals(PathmakerIds.STARBOARD_TRANSPORT_HULL)) continue;
                if (!module.isAlive() || module.isHulk() || !engine.isEntityInPlay(module)) continue;
                ShipEngineControllerAPI engineController = module.getEngineController();
                if (engineController == null || engineController.isFlamedOut()) { cargoFlames.remove(module); continue; }
                float flame = nextCargoFlame(cargoFlames.getOrDefault(module, CARGO_IDLE_FLAME), thrusting, amount);
                cargoFlames.put(module, flame);

                float nozzleCount = 0f;
                float workingNozzles = 0f;
                for (ShipEngineControllerAPI.ShipEngineAPI nozzle : engineController.getShipEngines()) {
                    nozzleCount++;
                    if (!nozzle.isDisabled() && !nozzle.isPermanentlyDisabled()) {
                        workingNozzles++;
                        engineController.setFlameLevel(nozzle.getEngineSlot(), flame);
                    }
                }
                if (nozzleCount > 0f) propulsionContribution += workingNozzles / nozzleCount;
                if (thrusting && workingNozzles > 0f) {
                    // Loops must be requested every frame to keep playing.
                    Global.getSoundPlayer().playLoop("pm_cargo_thrust", module, 1f, .18f * (workingNozzles / nozzleCount),
                            module.getLocation(), core.getVelocity(), .15f, .25f);
                }
            }
            Float previousContribution = cargoContributions.get(core);
            if (previousContribution == null || Float.compare(previousContribution, propulsionContribution) != 0) {
                applyCargoContribution(core.getMutableStats(), propulsionContribution);
                cargoContributions.put(core, propulsionContribution);
                Global.getLogger(Martyrdom.class).info("[Pathmaker Propulsion] cargo contribution=" + propulsionContribution
                        + "; speed=" + core.getMutableStats().getMaxSpeed().getModifiedValue()
                        + "; acceleration=" + core.getMutableStats().getAcceleration().getModifiedValue());
            }
        }

        static float nextCargoFlame(float current, boolean thrusting, float amount) {
            float target = thrusting ? 1f : CARGO_IDLE_FLAME;
            return target + (current - target) * (float) Math.exp(-CARGO_FLAME_RESPONSE * Math.max(0f, amount));
        }

        static void applyCargoContribution(MutableShipStatsAPI stats, float contribution) {
            contribution = Math.max(0f, Math.min(2f, contribution));
            if (contribution == 0f) {
                stats.getMaxSpeed().unmodify(CARGO_PROPULSION_ID);
                stats.getAcceleration().unmodify(CARGO_PROPULSION_ID);
                stats.getDeceleration().unmodify(CARGO_PROPULSION_ID);
                stats.getMaxTurnRate().unmodify(CARGO_PROPULSION_ID);
                stats.getTurnAcceleration().unmodify(CARGO_PROPULSION_ID);
            } else {
                stats.getMaxSpeed().modifyFlat(CARGO_PROPULSION_ID, CARGO_SPEED_BONUS * contribution);
                stats.getAcceleration().modifyFlat(CARGO_PROPULSION_ID, CARGO_ACCELERATION_BONUS * contribution);
                stats.getDeceleration().modifyFlat(CARGO_PROPULSION_ID, CARGO_DECELERATION_BONUS * contribution);
                stats.getMaxTurnRate().modifyFlat(CARGO_PROPULSION_ID, CARGO_TURN_RATE_BONUS * contribution);
                stats.getTurnAcceleration().modifyFlat(CARGO_PROPULSION_ID, CARGO_TURN_ACCELERATION_BONUS * contribution);
            }
        }

        // Plays the retreat music once per battle; the key is set first so a failure is never retried.
        private static void startRetreatAudio(CombatEngineAPI engine) {
            if (engine.getCustomData().containsKey(RETREAT_AUDIO_KEY)) return;
            engine.getCustomData().put(RETREAT_AUDIO_KEY, Boolean.TRUE);
            SoundPlayerAPI soundPlayer = Global.getSoundPlayer();
            SoundAPI sound = soundPlayer.playSound("pm_ludds_dream_retreat", 1f, 1f, soundPlayer.getListenerPos(), new Vector2f());
            if (sound == null) return;
            engine.addLayeredRenderingPlugin(new RetreatAudioFollower(engine, soundPlayer, sound));
            engine.getCustomData().put(RETREAT_AUDIO_KEY, sound);
        }

        // Stops the retreat music at battle end, leaving TRUE under the key so it never restarts.
        private static void stopRetreatAudio(CombatEngineAPI engine) {
            Object audio = engine.getCustomData().get(RETREAT_AUDIO_KEY);
            if (audio instanceof SoundAPI) {
                ((SoundAPI) audio).stop();
                engine.getCustomData().put(RETREAT_AUDIO_KEY, Boolean.TRUE);
            }
        }
    }

    // Keeps the retreat music on the camera; a rendering plugin used only for its per-frame advance(), draws nothing.
    private static final class RetreatAudioFollower extends BaseCombatLayeredRenderingPlugin {
        private final CombatEngineAPI engine;
        private final SoundPlayerAPI soundPlayer;
        private final SoundAPI sound;
        private boolean stopped = false;

        // Stores the battle, sound player and sound to follow.
        RetreatAudioFollower(CombatEngineAPI engine, SoundPlayerAPI soundPlayer, SoundAPI sound) {
            this.engine = engine;
            this.soundPlayer = soundPlayer;
            this.sound = sound;
        }

        // Stops the sound once.
        private void stop() {
            if (stopped) return;
            stopped = true;
            sound.stop();
        }

        // Moves the sound to the camera each frame; stops when the battle ends or the track finishes.
        @Override
        public void advance(float amount) {
            if (engine.isCombatOver() || Global.getCombatEngine() != engine) {
                stop();
                return;
            }
            if (!sound.isPlaying()) {
                stopped = true;
                return;
            }
            Vector2f listenerLocation = soundPlayer.getListenerPos();
            sound.setLocation(listenerLocation.x, listenerLocation.y);
        }

        // Returning true makes the engine remove this plugin.
        @Override
        public boolean isExpired() {
            if (engine.isCombatOver()) stop();
            return stopped;
        }

        // Called on removal; makes sure the sound stops.
        @Override
        public void cleanup() {
            stop();
        }
    }

    // Replaces an attached module with a free "_released" ship carrying its state, then hands it to a Pursuit AI.
    static Pursuit release(CombatEngineAPI engine, ShipAPI core, ShipAPI attachedModule, ModuleState state) {
        String hullId = PathmakerShips.hullIdentity(attachedModule);
        Vector2f releaseLocation = new Vector2f(attachedModule.getLocation());
        float releaseFacing = attachedModule.getFacing() + releaseTurn(hullId);
        Map<String, WeaponAPI> attachedWeaponsBySlot = new HashMap<>();
        for (WeaponAPI weapon : attachedModule.getAllWeapons()) {
            if (weapon.getSlot() != null) attachedWeaponsBySlot.put(weapon.getSlot().getId(), weapon);
        }

        ShipAPI releasedShip = spawnReleasedShip(engine, core, attachedModule, hullId, releaseLocation, releaseFacing);
        try {
            releasedShip.getLocation().set(releaseLocation);
            releasedShip.setFacing(releaseFacing);
            releasedShip.setCurrentCR(RELEASED_CR);
            releasedShip.setCRAtDeployment(RELEASED_CR);
            releasedShip.setInvalidTransferCommandTarget(true);
            releasedShip.setHulkChanceOverride(0f);
            releasedShip.setExplosionScale(.35f);
            releasedShip.setOwner(core.getOwner());
            releasedShip.setAlly(releasedIsAlly(core));
            releasedShip.setHoldFire(false);
            ReleasedDamage.transfer(attachedModule, releasedShip, state.damageTriggered);
            copyWeaponState(releasedShip, attachedWeaponsBySlot);
            if (engine.getCustomData().containsKey(DAMAGE_TEST_KEY)) {
                ReleasedDamage.logTransfer(attachedModule, releasedShip);
            }
            // Cap at 95% so the new ship does not start overloaded.
            releasedShip.getFluxTracker().setCurrFlux(Math.min(releasedShip.getMaxFlux() * .95f, attachedModule.getFluxTracker().getCurrFlux()));
            setReleaseProtection(releasedShip, true);


            float releaseAngle = Geometry.distance(core.getLocation(), releaseLocation) > 1f
                    ? Geometry.angleTo(core.getLocation(), releaseLocation)
                    : core.getFacing();
            Pursuit pursuit = new Pursuit(releasedShip, core, hullId, releaseAngle);
            // No collisions while it separates, so it can pass through the core.
            releasedShip.setCollisionClass(CollisionClass.NONE);
            pursuit.pushAway();
            releasedShip.setShipAI(pursuit);
            engine.addFloatingText(releasedShip.getLocation(), "RELEASED", 20, Color.ORANGE, releasedShip, 1, 1);
            removeAttachedModule(engine, attachedModule, state);
            if (hullId.equals(PathmakerIds.ASSAULT_HULL)) disableCannon(core);
            return pursuit;
        } catch (RuntimeException failure) {
            cleanupFailedRelease(engine, releasedShip);
            throw failure;
        }
    }

    static void cleanupFailedRelease(CombatEngineAPI engine, ShipAPI releasedShip) {
        try { setReleaseProtection(releasedShip, false); }
        finally { engine.removeEntity(releasedShip); }
    }

    // Side modules turn outwards on release; angles run counter-clockwise, so +90 is left (port).
    private static float releaseTurn(String hullId) {
        if (hullId.equals(PathmakerIds.PORT_HULL)) return 90f;
        if (hullId.equals(PathmakerIds.STARBOARD_HULL)) return -90f;
        return 0f;
    }

    // Preserve allegiance; only the player-side craft become non-commandable allies.
    static boolean releasedIsAlly(ShipAPI core) {
        return core.getOwner() == PathmakerIds.PLAYER_OWNER || core.isAlly();
    }

    // Builds a fleet member from the module's loadout on the "_released" hull and spawns it with spawnFleetMember.
    private static ShipAPI spawnReleasedShip(CombatEngineAPI engine, ShipAPI core, ShipAPI attachedModule, String hullId,
                                             Vector2f releaseLocation, float releaseFacing) {
        String releasedHullId = hullId + PathmakerIds.RELEASED_SUFFIX;
        ShipVariantAPI variant = attachedModule.getVariant().clone();
        variant.setHullSpecAPI(Global.getSettings().getHullSpec(releasedHullId));
        variant.setHullVariantId(releasedHullId + "_runtime");
        variant.setSource(VariantSource.REFIT);
        for (String tag : new ArrayList<>(variant.getTags())) {
            if (tag.toLowerCase(Locale.ROOT).contains("module")) variant.removeTag(tag);
        }

        FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, variant);
        member.setOwner(core.getOwner());
        member.setAlly(releasedIsAlly(core));
        member.setShipName(attachedModule.getHullSpec().getHullName());
        member.getRepairTracker().setCR(RELEASED_CR);

        CombatFleetManagerAPI fleetManager = engine.getFleetManager(core.getOwner());
        // Hide the "ship deployed" message, then restore the old setting even if spawning throws.
        boolean messagesWereSuppressed = fleetManager.isSuppressDeploymentMessages();
        ShipAPI releasedShip;
        fleetManager.setSuppressDeploymentMessages(true);
        try {
            releasedShip = fleetManager.spawnFleetMember(member, releaseLocation, releaseFacing, 0f);
        } finally {
            fleetManager.setSuppressDeploymentMessages(messagesWereSuppressed);
        }
        if (releasedShip == null) throw new IllegalStateException("No replacement entity");
        return releasedShip;
    }

    // Preserve ammunition, cooldown and aim; release restores weapon health.
    static void copyWeaponState(ShipAPI releasedShip, Map<String, WeaponAPI> attachedWeaponsBySlot) {
        for (WeaponAPI weapon : releasedShip.getAllWeapons()) {
            weapon.repair();
            weapon.setCurrHealth(weapon.getMaxHealth());
            if (weapon.getSlot() == null) continue;
            WeaponAPI attachedWeapon = attachedWeaponsBySlot.get(weapon.getSlot().getId());
            if (attachedWeapon == null || !attachedWeapon.getId().equals(weapon.getId())) continue;
            if (weapon.usesAmmo()) weapon.setAmmo(Math.min(weapon.getMaxAmmo(), attachedWeapon.getAmmo()));
            weapon.setRemainingCooldownTo(attachedWeapon.getCooldownRemaining());
            weapon.setCurrAngle(attachedWeapon.getCurrAngle());
        }
    }

    // Silently removes the old module: no wreck, explosion, sprite or collisions.
    private static void removeAttachedModule(CombatEngineAPI engine, ShipAPI attachedModule, ModuleState state) {
        state.threshold.spent = true;
        attachedModule.removeListener(state.threshold);
        setReleaseProtection(attachedModule, false);
        attachedModule.setHulkChanceOverride(0);
        attachedModule.setExplosionScale(0f);
        attachedModule.setDoNotRender(true);
        attachedModule.setCollisionClass(CollisionClass.NONE);
        attachedModule.setHoldFire(true);
        attachedModule.setHitpoints(0f);
        attachedModule.setHulk(true);
        engine.removeEntity(attachedModule);
    }
}
