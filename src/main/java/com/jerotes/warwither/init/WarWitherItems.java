package com.jerotes.warwither.init;

import com.jerotes.warwither.WarWither;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WarWitherItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, WarWither.MODID);
	public static final RegistryObject<Item> WAR_WITHER_SPAWN_EGG = REGISTRY.register("war_wither_spawn_egg", () -> new ForgeSpawnEggItem(WarWitherEntityType.WAR_WITHER, 0xffffff, 0xffffff, new Item.Properties().rarity(Rarity.EPIC)));
	public static final RegistryObject<Item> MUSIC_DISC_WAR_WITHER = REGISTRY.register("music_disc_war_wither", () -> new RecordItem(1, WarWitherSounds.WAR_WITHER_MUSIC, new Item.Properties().fireResistant().stacksTo(1).rarity(Rarity.EPIC), 439));
}