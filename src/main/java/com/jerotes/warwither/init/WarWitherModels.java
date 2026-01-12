package com.jerotes.warwither.init;

import com.jerotes.warwither.client.model.Modelwar_wither;
import com.jerotes.warwither.client.model.Modelwar_wither_armor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class WarWitherModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(Modelwar_wither.LAYER_LOCATION, Modelwar_wither::createBodyLayer);
		event.registerLayerDefinition(Modelwar_wither_armor.LAYER_LOCATION, Modelwar_wither_armor::createBodyLayer);
	}
}
