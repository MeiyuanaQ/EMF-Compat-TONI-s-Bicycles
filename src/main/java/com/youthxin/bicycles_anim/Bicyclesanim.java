package com.youthxin.bicycles_anim;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import strm.emfcompat.core.ConfigRegistry;
import strm.emfcompat.core.EMFCompatConfig;
import strm.emfcompat.core.PoseManager;

@Mod(value = Bicyclesanim.MODID, dist = Dist.CLIENT)
public class Bicyclesanim {
    public static final String MODID = "bicyclesanim";
    public static final String KEY_ENABLED = "bicyclesanim.enabled";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Bicyclesanim(IEventBus modEventBus, ModContainer modContainer) {
        ConfigRegistry.section(MODID, "Bicycles_anim")
                .master(KEY_ENABLED, "EMF compatibility", true,
                        "On", "Keep Bicycle riding poses over EMF player animations.",
                        "Off", "Let EMF player animations replace Bicycle riding poses.");
        modEventBus.addListener(this::clientSetup);
    }

    public static boolean isEnabled() {
        return EMFCompatConfig.getBoolean(KEY_ENABLED, true);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        PoseManager.setSourcePriority(BicycleEmfAnimationHook.SOURCE, BicycleEmfAnimationHook.SOURCE_PRIORITY);
        BicycleEmfAnimationHook.register();
    }
}
