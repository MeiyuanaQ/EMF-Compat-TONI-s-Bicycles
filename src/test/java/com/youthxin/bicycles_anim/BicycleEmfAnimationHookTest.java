package com.youthxin.bicycles_anim;

import net.minecraft.SharedConstants;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.loading.LoadingModList;
import net.tonicarter.bicycles.entity.BicycleEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import strm.emfcompat.core.PoseManager;
import strm.emfcompat.core.PoseSnapshot;
import strm.emfcompat.core.SavedPoses;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.EMFModel_ID;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;
import traben.entity_model_features.utils.EMFEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class BicycleEmfAnimationHookTest {
    private static final UUID PLAYER_ID = UUID.fromString("b44f6f55-039b-4a3b-a102-e5562f844f94");
    private static final Set<String> PART_NAMES = Set.of(
            "head", "body", "left_arm", "right_arm", "left_leg", "right_leg");

    @BeforeAll
    static void bootstrapRegistries() {
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void clearPoseState() {
        PoseManager.entitySavedPoses.clear();
        PoseManager.entitySavedPosesBySource.clear();
        PoseManager.currentFrame = 0;
        EMFState.isLayerPhase = false;
    }

    @Test
    void capturesCompleteSixPartPoseWithoutAdvancingFrame() {
        Logger logger = mock(Logger.class);
        BicycleEmfAnimationHook hook = hook(logger);
        AbstractClientPlayer player = ridingPlayer();
        Map<String, EMFModelPartVanilla> parts = transformedParts();
        PoseManager.currentFrame = 41;

        assertTrue(hook.onAnimationStart(context(state(player), root("player", parts)), true));

        SavedPoses saved = savedPoses();
        assertNotNull(saved);
        assertNull(saved.leftArm());
        assertNull(saved.rightArm());
        assertNull(saved.bodyBase());
        assertEquals(PART_NAMES, saved.parts().keySet());
        for (String name : PART_NAMES) {
            assertSnapshot(parts.get(name), saved.parts().get(name));
        }
        assertEquals(41, PoseManager.currentFrame);
        verifyNoInteractions(logger);
    }

    @Test
    void acceptsSlimPlayerRoot() {
        BicycleEmfAnimationHook hook = hook(mock(Logger.class));
        AbstractClientPlayer player = ridingPlayer();

        assertTrue(hook.onAnimationStart(context(state(player), root("player_slim", transformedParts())), false));
        assertNotNull(savedPoses());
    }

    @Test
    void rejectsOtherModelsHandsLayersAndLocalFirstPerson() {
        BicycleEmfAnimationHook hook = hook(mock(Logger.class));
        AbstractClientPlayer player = ridingPlayer();
        EMFEntityRenderState state = state(player);

        for (String modelName : List.of("player_arms", "creeper")) {
            assertTrue(hook.onAnimationStart(context(state, root(modelName, transformedParts())), false));
            assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
        }

        EMFState.isLayerPhase = true;
        assertTrue(hook.onAnimationStart(context(state, root("player", transformedParts())), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
        EMFState.isLayerPhase = false;

        when(state.isFirstPersonHand()).thenReturn(true);
        assertTrue(hook.onAnimationStart(context(state, root("player", transformedParts())), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
        when(state.isFirstPersonHand()).thenReturn(false);

        BicycleEmfAnimationHook firstPersonHook = new BicycleEmfAnimationHook(
                () -> true, uuid -> true, mock(Logger.class));
        assertTrue(firstPersonHook.onAnimationStart(context(state, root("player", transformedParts())), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
        assertTrue(hook.onAnimationStart(context(null, root("player", transformedParts())), false));
    }

    @Test
    void ignoresNonPlayerEntities() {
        BicycleEmfAnimationHook hook = hook(mock(Logger.class));
        Entity entity = mock(Entity.class, withSettings().extraInterfaces(EMFEntity.class));

        assertTrue(hook.onAnimationStart(context(state(entity), root("player", transformedParts())), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
    }

    @Test
    void clearsStalePoseOnDismountAndWhenDisabled() {
        Logger logger = mock(Logger.class);
        BicycleEmfAnimationHook hook = hook(logger);
        AbstractClientPlayer player = ridingPlayer();
        EMFEntityRenderState state = state(player);
        Map<String, EMFModelPartVanilla> parts = transformedParts();
        hook.onAnimationStart(context(state, root("player", parts)), false);
        assertNotNull(savedPoses());

        when(player.getVehicle()).thenReturn(null);
        assertTrue(hook.onAnimationStart(context(state, root("player", parts)), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));

        when(player.getVehicle()).thenReturn(mock(BicycleEntity.class));
        BicycleEmfAnimationHook disabled = new BicycleEmfAnimationHook(() -> false, uuid -> false, logger);
        PoseManager.savePoses(PLAYER_ID, BicycleEmfAnimationHook.SOURCE,
                new SavedPoses(null, null, Map.of()), false);
        assertTrue(disabled.onAnimationStart(context(state, root("player", parts)), false));
        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
    }

    @Test
    void catchesFailuresAndLogsOnlyOnce() {
        Logger logger = mock(Logger.class);
        BicycleEmfAnimationHook hook = hook(logger);
        AbstractClientPlayer player = ridingPlayer();
        EMFModelPartRoot incompleteRoot = root("player", Map.of());

        assertTrue(hook.onAnimationStart(context(state(player), incompleteRoot), false));
        assertTrue(hook.onAnimationStart(context(state(player), incompleteRoot), false));

        assertNull(PoseManager.entitySavedPosesBySource.get(PLAYER_ID));
        verify(logger, times(1)).warn(anyString(), any(Throwable.class));
    }

    private static BicycleEmfAnimationHook hook(Logger logger) {
        return new BicycleEmfAnimationHook(() -> true, uuid -> false, logger);
    }

    private static AbstractClientPlayer ridingPlayer() {
        AbstractClientPlayer player = mock(AbstractClientPlayer.class,
                withSettings().extraInterfaces(EMFEntity.class));
        when(player.getUUID()).thenReturn(PLAYER_ID);
        when(player.getVehicle()).thenReturn(mock(BicycleEntity.class));
        return player;
    }

    private static EMFEntityRenderState state(Entity entity) {
        EMFEntityRenderState state = mock(EMFEntityRenderState.class);
        when(state.emfEntity()).thenReturn((EMFEntity) entity);
        return state;
    }

    private static EMFAnimationApi.EMFAnimationHook.AnimationContext context(
            EMFEntityRenderState state, EMFModelPartRoot root) {
        return new EMFAnimationApi.EMFAnimationHook.AnimationContext(state, root, null, null, null);
    }

    private static EMFModelPartRoot root(String modelName, Map<String, EMFModelPartVanilla> parts) {
        return new EMFModelPartRoot(
                new EMFModel_ID(modelName),
                null,
                new ModelPart(List.of(), Map.of()),
                Set.of(),
                new LinkedHashMap<>(parts));
    }

    private static Map<String, EMFModelPartVanilla> transformedParts() {
        Map<String, EMFModelPartVanilla> parts = new LinkedHashMap<>();
        int index = 0;
        for (String name : PART_NAMES) {
            EMFModelPartVanilla part = mock(EMFModelPartVanilla.class);
            float base = ++index * 10.0F;
            part.x = base + 1.0F;
            part.y = base + 2.0F;
            part.z = base + 3.0F;
            part.xRot = base + 4.0F;
            part.yRot = base + 5.0F;
            part.zRot = base + 6.0F;
            part.xScale = base + 7.0F;
            part.yScale = base + 8.0F;
            part.zScale = base + 9.0F;
            part.visible = index % 2 == 0;
            part.skipDraw = index % 3 == 0;
            parts.put(name, part);
        }
        return parts;
    }

    private static SavedPoses savedPoses() {
        Map<String, SavedPoses> sources = PoseManager.entitySavedPosesBySource.get(PLAYER_ID);
        return sources == null ? null : sources.get(BicycleEmfAnimationHook.SOURCE);
    }

    private static void assertSnapshot(EMFModelPartVanilla part, PoseSnapshot snapshot) {
        assertNotNull(snapshot);
        assertAll(
                () -> assertEquals(part.x, snapshot.x),
                () -> assertEquals(part.y, snapshot.y),
                () -> assertEquals(part.z, snapshot.z),
                () -> assertEquals(part.xRot, snapshot.xRot),
                () -> assertEquals(part.yRot, snapshot.yRot),
                () -> assertEquals(part.zRot, snapshot.zRot),
                () -> assertEquals(part.xScale, snapshot.xScale),
                () -> assertEquals(part.yScale, snapshot.yScale),
                () -> assertEquals(part.zScale, snapshot.zScale),
                () -> assertEquals(part.visible, snapshot.visible),
                () -> assertEquals(part.skipDraw, snapshot.skipDraw),
                () -> assertFalse(snapshot.rotationOnly));
    }
}
