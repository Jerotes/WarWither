package com.jerotes.warwither.event;

import com.jerotes.jerotes.config.MainConfig;
import com.jerotes.jerotes.forge.JerotesAvoidDamageEvent;
import com.jerotes.warwither.WarWither;
import com.jerotes.warwither.entity.WarWitherEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WarWither.MODID)
public class EntityAboutEvent {
	//阵营免伤
	@SubscribeEvent
	public static void AvoidHurt(JerotesAvoidDamageEvent event) {
		LivingEntity hurt = event.getHurt();
		Entity attacker = event.getAttacker();
		if (!MainConfig.SameFactionAvoidDamage)
			return;
		if (hurt.getMobType() == MobType.UNDEAD) {
			if (attacker instanceof WarWitherEntity)
				event.setCanceled(true);
		}
	}

}