package com.jerotes.warwither.init;

import com.jerotes.warwither.WarWither;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.NewRegistryEvent;

import java.lang.reflect.Field;

@SuppressWarnings("WeakerAccess")
@Mod.EventBusSubscriber(modid = WarWither.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class WarWitherSoundEvents {
    public static final SoundEvent WAR_WITHER_RUSH = createSoundEvent("war_wither_rush");
    public static final SoundEvent WAR_WITHER_REPEATING = createSoundEvent("war_wither_repeating");
    public static final SoundEvent WAR_WITHER_WALTZ = createSoundEvent("war_wither_waltz");
    public static final SoundEvent WAR_WITHER_METEOR = createSoundEvent("war_wither_meteor");
    public static final SoundEvent WAR_WITHER_BOMB = createSoundEvent("war_wither_bomb");
    public static final SoundEvent WAR_WITHER_LIGHT = createSoundEvent("war_wither_light");

    public static final SoundEvent WAR_WITHER_MUSIC = createSoundEvent("war_wither_music");

    private static SoundEvent createSoundEvent(final String soundName) {
        final ResourceLocation soundID = new ResourceLocation(WarWither.MODID, soundName);
        return SoundEvent.createVariableRangeEvent(soundID);
    }

    @SubscribeEvent
    public static void registerSoundEvents(final NewRegistryEvent event) {
        try {
            for (Field f : WarWitherSoundEvents.class.getFields()) {
                Object obj = f.get(null);
                if (obj instanceof SoundEvent) {
                    ForgeRegistries.SOUND_EVENTS.register(((SoundEvent) obj).getLocation(), (SoundEvent) obj);
                } else if (obj instanceof SoundEvent[]) {
                    for (SoundEvent soundEvent : (SoundEvent[]) obj) {
                        ForgeRegistries.SOUND_EVENTS.register(soundEvent.getLocation(), soundEvent);
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}

