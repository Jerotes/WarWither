package com.jerotes.warwither.client.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.jerotes.warwither.WarWither;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

@Mod.EventBusSubscriber(modid = WarWither.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class OtherMainConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ClientConfig CLIENT;

    public static boolean ReplaceWither;
    public static boolean GenerateOpeningAnimationAll;
    public static boolean ReplicateVanillaWitherBehaviorWithoutInheritance;

    //Boss
    public static boolean BossBaseAttributeCanUseConfig;
    public static boolean BossHasPercentageDamage;
    public static boolean BossHasDamageCap;
    public static boolean BossHasDamageCooldownTick;
    //战争凋灵
    public static int WarWitherBossBarColor;
    public static int WarWitherBossBarNameColor;
    public static double WarWitherMaxHealth;
    public static double WarWitherMeleeDamage;
    public static double WarWitherFlyingSpeed;
    public static double WarWitherArmor;
    public static double WarWitherMovementSpeed;
    public static double WarWitherAttackKnockback;
    public static double WarWitherKnockbackResistance;
    public static int WarWitherSpellNormalLevel;
    public static double WarWitherAttackPercentage;
    public static double WarWitherMagicAttackPercentage;
    public static double WarWitherDamageCap;
    public static double WarWitherDamageCooldownTick;

    static {
        final Pair<CommonConfig, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
        final Pair<ClientConfig, ForgeConfigSpec> pair1 = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT = pair1.getLeft();
        CLIENT_SPEC = pair1.getRight();
    }

    public static void loadConfig(ForgeConfigSpec config, String path) {
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path)).sync().autosave()
                .writingMode(WritingMode.REPLACE).build();
        file.load();
        config.setConfig(file);
    }

    public static void bakeCommonConfig() {
        ReplaceWither = COMMON.ReplaceWither.get();
        GenerateOpeningAnimationAll = COMMON.GenerateOpeningAnimationAll.get();
        ReplicateVanillaWitherBehaviorWithoutInheritance = COMMON.ReplicateVanillaWitherBehaviorWithoutInheritance.get();

        BossBaseAttributeCanUseConfig = COMMON.BossBaseAttributeCanUseConfig.get();
        BossHasPercentageDamage = COMMON.BossHasPercentageDamage.get();
        BossHasDamageCap = COMMON.BossHasDamageCap.get();
        BossHasDamageCooldownTick = COMMON.BossHasDamageCooldownTick.get();
        //战争凋灵
        WarWitherBossBarColor = COMMON.WarWitherBossBarColor.get();
        WarWitherBossBarNameColor = COMMON.WarWitherBossBarNameColor.get();
        WarWitherMaxHealth = COMMON.WarWitherMaxHealth.get();
        WarWitherMeleeDamage = COMMON.WarWitherMeleeDamage.get();
        WarWitherArmor = COMMON.WarWitherArmor.get();
        WarWitherMovementSpeed = COMMON.WarWitherMovementSpeed.get();
        WarWitherFlyingSpeed = COMMON.WarWitherFlyingSpeed.get();
        WarWitherAttackKnockback = COMMON.WarWitherAttackKnockback.get();
        WarWitherKnockbackResistance = COMMON.WarWitherKnockbackResistance.get();
        WarWitherSpellNormalLevel = COMMON.WarWitherSpellNormalLevel.get();
        WarWitherAttackPercentage = COMMON.WarWitherAttackPercentage.get();
        WarWitherMagicAttackPercentage = COMMON.WarWitherMagicAttackPercentage.get();
        WarWitherDamageCap = COMMON.WarWitherDamageCap.get();
        WarWitherDamageCooldownTick = COMMON.WarWitherDamageCooldownTick.get();
    }

    public static void bakeClientConfig() {
    }

    @SubscribeEvent
    public static void onModConfigEvent(final ModConfigEvent.Loading configEvent) {
        if (configEvent.getConfig().getSpec() == OtherMainConfig.COMMON_SPEC) {
            bakeCommonConfig();
        } else if (configEvent.getConfig().getSpec() == OtherMainConfig.CLIENT_SPEC) {
            bakeClientConfig();
        }
    }

    public static class CommonConfig {
        public final ForgeConfigSpec.BooleanValue ReplaceWither;
        public final ForgeConfigSpec.BooleanValue GenerateOpeningAnimationAll;
        public final ForgeConfigSpec.BooleanValue ReplicateVanillaWitherBehaviorWithoutInheritance;

        public final ForgeConfigSpec.BooleanValue BossBaseAttributeCanUseConfig;
        public final ForgeConfigSpec.BooleanValue BossHasPercentageDamage;
        public final ForgeConfigSpec.BooleanValue BossHasDamageCap;
        public final ForgeConfigSpec.BooleanValue BossHasDamageCooldownTick;
        //战争凋灵
        public final ForgeConfigSpec.IntValue WarWitherBossBarColor;
        public final ForgeConfigSpec.IntValue WarWitherBossBarNameColor;
        public final ForgeConfigSpec.DoubleValue WarWitherMaxHealth;
        public final ForgeConfigSpec.DoubleValue WarWitherMeleeDamage;
        public final ForgeConfigSpec.DoubleValue WarWitherArmor;
        public final ForgeConfigSpec.DoubleValue WarWitherMovementSpeed;
        public final ForgeConfigSpec.DoubleValue WarWitherFlyingSpeed;
        public final ForgeConfigSpec.DoubleValue WarWitherAttackKnockback;
        public final ForgeConfigSpec.DoubleValue WarWitherKnockbackResistance;
        public final ForgeConfigSpec.IntValue WarWitherSpellNormalLevel;
        public final ForgeConfigSpec.DoubleValue WarWitherAttackPercentage;
        public final ForgeConfigSpec.DoubleValue WarWitherMagicAttackPercentage;
        public final ForgeConfigSpec.DoubleValue WarWitherDamageCap;
        public final ForgeConfigSpec.DoubleValue WarWitherDamageCooldownTick;

        public CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push(" ");
            builder.pop();
            builder.push("Main");
            ReplaceWither = builder.comment("Replace Wither")
                    .define("替换凋灵", false);
            GenerateOpeningAnimationAll = builder.comment("Generate Opening Animation All")
                    .define("任意方式生成拥有开场动画", true);
            ReplicateVanillaWitherBehaviorWithoutInheritance = builder.comment("Replicate Vanilla Wither Behavior Without Inheritance")
                    .define("模仿原版凋灵行为但不直接继承原版凋灵行为", false);
            builder.pop();

            builder.push("Attributes");
            builder.push("Boss");

            BossBaseAttributeCanUseConfig = builder.comment("Boss Base Attribute Can Use Config")
                    .define("Boss基础属性可以被配置影响", true);
            BossHasPercentageDamage = builder.comment("Boss Has Percentage Damage")
                    .define("Boss拥有百分比伤害", false);
            BossHasDamageCap = builder.comment("Boss Has Damage Cap")
                    .define("Boss拥有限伤", false);
            BossHasDamageCooldownTick = builder.comment("Boss Has Damage Cooldown Tick")
                    .define("Boss拥有无敌帧", false);
            //战争凋灵
            builder.push("War Wither");
            WarWitherBossBarColor = builder.comment("War Wither Boss Bar Color")
                    .defineInRange("战争凋灵Boss血条颜色", 1, 0, 6);
            WarWitherBossBarNameColor = builder.comment("War Wither Boss Bar Name Color")
                    .defineInRange("战争凋灵Boss血条名字颜色", 0x343434, 0, Integer.MAX_VALUE);
            WarWitherMaxHealth = builder.comment("[Boss] Max Health : 600.0")
                    .defineInRange("War Wither Max Health", 600.0, 0.0, Double.MAX_VALUE);
            WarWitherMeleeDamage = builder.comment("[Boss] Melee Damage : 20.0")
                    .defineInRange("War Wither Melee Damage", 20.0, 0.0, Double.MAX_VALUE);
            WarWitherArmor = builder.comment("[Boss] Armor : 4.0")
                    .defineInRange("War Wither Armor", 4.0, 0.0, Double.MAX_VALUE);
            WarWitherMovementSpeed = builder.comment("[Boss] Movement Speed : 0.60")
                    .defineInRange("War Wither Movement Speed", 0.60, 0.0, Double.MAX_VALUE);
            WarWitherFlyingSpeed = builder.comment("[Boss] Flying Speed : 0.60")
                    .defineInRange("War Wither Flying Speed", 0.60, 0.0, Double.MAX_VALUE);
            WarWitherAttackKnockback = builder.comment("[Boss] Attack Knockback : 2.0")
                    .defineInRange("War Wither Attack Knockback", 2.0, 0.0, Double.MAX_VALUE);
            WarWitherKnockbackResistance = builder.comment("[Boss] Knockback Resistance : 1.0")
                    .defineInRange("War Wither Knockback Resistance", 1.0, 0.0, Double.MAX_VALUE);
            WarWitherSpellNormalLevel = builder.comment("[Boss] Spell Normal Level : 3")
                    .defineInRange("War Wither Spell Normal Level", 3, 0, Integer.MAX_VALUE);
            WarWitherAttackPercentage = builder.comment("[Boss] Attack Percentage : 5.0")
                    .defineInRange("War Wither Attack Percentage", 5.0, 0.0, Double.MAX_VALUE);
            WarWitherMagicAttackPercentage = builder.comment("[Boss] Magic Attack Percentage : 5.0")
                    .defineInRange("War Wither Magic Attack Percentage", 5.0, 0.0, Double.MAX_VALUE);
            WarWitherDamageCap = builder.comment("[Boss] Damage Cap : 28")
                    .defineInRange("War Wither Damage Cap", 28, 0.0, Double.MAX_VALUE);
            WarWitherDamageCooldownTick = builder.comment("[Boss] Damage Cooldown Tick : 20")
                    .defineInRange("War Wither Damage Cooldown Tick", 20, 0.0, Double.MAX_VALUE);
            builder.pop();

            builder.pop();
            builder.pop();
        }
    }

    public static class ClientConfig {
        public ClientConfig(ForgeConfigSpec.Builder builder) {
        }
    }
}