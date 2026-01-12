package com.jerotes.warwither.event;

import com.jerotes.warwither.WarWither;
import com.jerotes.warwither.entity.WarWitherEntity;
import com.jerotes.warwither.init.WarWitherEntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WarWither.MODID)
public class ItemEvent {

	@SubscribeEvent
	public static void UseItemTo(PlayerInteractEvent.EntityInteract event) {
		Player player = event.getEntity();
		Entity entity = event.getTarget();
		ItemStack itemStack = event.getItemStack();
		if (!(entity instanceof LivingEntity livingEntity && player != null))
			return;
		if(ModList.get().isLoaded("grannysfarewellgift")) {
			if (itemStack.is(TagKey.create(Registries.ITEM, new ResourceLocation("grannysfarewellgift:purple_sand_potion"))))
				return;
		}
		if (itemStack.is(TagKey.create(Registries.ITEM, new ResourceLocation(WarWither.MODID, "change_wither_to_war_wither")))) {
			if (livingEntity.getType() == EntityType.WITHER) {
				player.swing(InteractionHand.MAIN_HAND);
				if (livingEntity instanceof WitherBoss witherBoss) {
					WarWitherEntity warWither = witherBoss.convertTo(WarWitherEntityType.WAR_WITHER.get(), true);
					if (warWither != null) {
						warWither.makeInvulnerable();
					}
				}
			}
		}
	}
}