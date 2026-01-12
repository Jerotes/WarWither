package com.jerotes.warwither.init;

import com.jerotes.jerotes.client.particle.DisplayParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class WarWitherParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_RUSH_DISPLAY.get(), DisplayParticle::provider);
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_REPEATING_CROSSBOW_DISPLAY.get(), DisplayParticle::provider);
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_WALTZ_DISPLAY.get(), DisplayParticle::provider);
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_DIVINE_ASSISTANCE_DISPLAY.get(), DisplayParticle::provider);
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_DYNAMITE_DISPLAY.get(), DisplayParticle::provider);
		event.registerSpriteSet(WarWitherParticleTypes.WITHER_ILLUMINATION_DISPLAY.get(), DisplayParticle::provider);
	}
}