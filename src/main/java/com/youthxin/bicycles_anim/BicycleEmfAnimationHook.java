package com.youthxin.bicycles_anim;

import net.minecraft.client.player.AbstractClientPlayer;
import net.tonicarter.bicycles.entity.BicycleEntity;
import org.slf4j.Logger;
import strm.emfcompat.core.EMFCompatCore;
import strm.emfcompat.core.PoseManager;
import strm.emfcompat.core.PoseSnapshot;
import strm.emfcompat.core.SavedPoses;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/** Publishes Bicycle's already-computed riding pose for Core to merge after EMF animation. */
public final class BicycleEmfAnimationHook extends EMFAnimationApi.EMFAnimationHook {
    static final String SOURCE = "bicyclesanim:ride";
    static final int SOURCE_PRIORITY = -5;
    private static final Logger LOGGER = Bicyclesanim.LOGGER;
    private static final String[] PART_NAMES = {
            "head", "body", "left_arm", "right_arm", "left_leg", "right_leg"
    };

    private final BooleanSupplier enabled;
    private final Predicate<UUID> localPlayerInFirstPerson;
    private final Logger logger;
    private boolean failureLogged;

    private BicycleEmfAnimationHook() {
        this(Bicyclesanim::isEnabled, EMFCompatCore::isLocalPlayerInFirstPerson, LOGGER);
    }

    BicycleEmfAnimationHook(BooleanSupplier enabled, Predicate<UUID> localPlayerInFirstPerson, Logger logger) {
        this.enabled = enabled;
        this.localPlayerInFirstPerson = localPlayerInFirstPerson;
        this.logger = logger;
    }

    public static void register() {
        try {
            EMFAnimationApi.registerAnimationHook(new BicycleEmfAnimationHook());
        } catch (Throwable t) {
            LOGGER.warn("[Bicycles_anim] Could not register the EMF animation hook", t);
        }
    }

    @Override
    public boolean onAnimationStart(AnimationContext context, boolean isCancelledByHook) {
        try {
            EMFEntityRenderState state = context.activeState();
            if (state == null || state.isFirstPersonHand() || EMFState.isLayerPhase) return true;
            if (!(state.emfEntity() instanceof AbstractClientPlayer player)) return true;

            UUID uuid = player.getUUID();
            if (!enabled.getAsBoolean() || !(player.getVehicle() instanceof BicycleEntity)) {
                PoseManager.clearPoses(uuid, SOURCE);
                return true;
            }

            EMFModelPartRoot root = context.animatingModelRoot();
            if (!isPlayerRoot(root) || localPlayerInFirstPerson.test(uuid)) return true;

            Map<String, EMFModelPartVanilla> modelParts = root.getAllVanillaPartsByNameEMF();
            Map<String, PoseSnapshot> savedParts = new HashMap<>();
            for (String name : PART_NAMES) {
                savedParts.put(name, new PoseSnapshot(modelParts.get(name)));
            }
            PoseManager.savePoses(uuid, SOURCE, new SavedPoses(null, null, savedParts), false);
        } catch (Throwable t) {
            logFirstFailure(t);
        }
        // Never cancel EMF: Core merges this source after the resource-pack animation has run.
        return true;
    }

    private static boolean isPlayerRoot(EMFModelPartRoot root) {
        String name = root.modelName.getfileName();
        return "player".equals(name) || "player_slim".equals(name);
    }

    private void logFirstFailure(Throwable t) {
        if (failureLogged) return;
        failureLogged = true;
        logger.warn("[Bicycles_anim] Bicycle pose capture failed; skipped so EMF keeps animating", t);
    }
}
