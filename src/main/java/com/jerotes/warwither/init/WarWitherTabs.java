package com.jerotes.warwither.init;

import com.jerotes.warwither.WarWither;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class WarWitherTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WarWither.MODID);
	//方块-物品-工具-盔甲-刷怪蛋
	public static final RegistryObject<CreativeModeTab> WARWITHER_TAB = REGISTRY.register("warwither_tab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.warwither.warwither_tab")).icon(() -> new ItemStack(WarWitherItems.WAR_WITHER_SPAWN_EGG.get())).displayItems((parameters, tabData) -> {
				tabData.accept(WarWitherItems.WAR_WITHER_SPAWN_EGG.get());
				tabData.accept(Items.WITHER_SPAWN_EGG);
				tabData.accept(WarWitherItems.MUSIC_DISC_WAR_WITHER.get());

			}).withSearchBar().build());

}
