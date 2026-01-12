package com.jerotes.warwither.init;

import com.jerotes.warwither.WarWither;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WarWitherParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, WarWither.MODID);
	public static final RegistryObject<SimpleParticleType> WITHER_RUSH_DISPLAY = REGISTRY.register("wither_rush_display", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> WITHER_REPEATING_CROSSBOW_DISPLAY = REGISTRY.register("wither_repeating_crossbow_display", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> WITHER_WALTZ_DISPLAY = REGISTRY.register("wither_waltz_display", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> WITHER_DIVINE_ASSISTANCE_DISPLAY = REGISTRY.register("wither_divine_assistance_display", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> WITHER_DYNAMITE_DISPLAY = REGISTRY.register("wither_dynamite_display", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> WITHER_ILLUMINATION_DISPLAY = REGISTRY.register("wither_illumination_display", () -> new SimpleParticleType(true));
}
