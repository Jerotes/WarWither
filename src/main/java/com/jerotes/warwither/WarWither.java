package com.jerotes.warwither;

import com.jerotes.warwither.client.config.OtherMainConfig;
import com.jerotes.warwither.init.WarWitherEntityType;
import com.jerotes.warwither.init.WarWitherItems;
import com.jerotes.warwither.init.WarWitherParticleTypes;
import com.jerotes.warwither.init.WarWitherTabs;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(WarWither.MODID)
public class WarWither
{
    public static final String MODID = "warwither";
    private static final Logger LOGGER = LogUtils.getLogger();
    public WarWither() {
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        WarWitherItems.REGISTRY.register(modEventBus);
        if (!ModList.get().isLoaded("grannysfarewellgift")) {
            WarWitherTabs.REGISTRY.register(modEventBus);
        }
        WarWitherEntityType.REGISTRY.register(modEventBus);
        WarWitherParticleTypes.REGISTRY.register(modEventBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OtherMainConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, OtherMainConfig.CLIENT_SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }
}
