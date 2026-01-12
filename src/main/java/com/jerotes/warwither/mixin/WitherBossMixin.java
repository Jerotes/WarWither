package com.jerotes.warwither.mixin;

import com.jerotes.warwither.client.config.OtherMainConfig;
import com.jerotes.warwither.entity.GetWitherEntity;
import com.jerotes.warwither.entity.WarWitherAboutEntity;
import com.jerotes.warwither.init.WarWitherEntityType;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherBoss.class)
public abstract class WitherBossMixin extends Monster implements PowerableMob, RangedAttackMob, GetWitherEntity {
    @Shadow @Final private ServerBossEvent bossEvent;

    @Override
    public double getHeadXWarWither(int n) {
        return this.getHeadX(n);
    }
    @Override
    public double getHeadYWarWither(int n) {
        return this.getHeadY(n);
    }
    @Override
    public double getHeadZWarWither(int n) {
        return this.getHeadZ(n);
    }
    @Override
    public float[] getXRotHeadsWarWither() {
        return this.xRotHeads;
    }
    @Override
    public float[] getYRotHeadsWarWither() {
        return this.yRotHeads;
    }
    @Override
    public float[] getXRotOHeadsWarWither() {
        return this.xRotOHeads;
    }
    @Override
    public float[] getYRotOHeadsWarWither() {
        return this.yRotHeads;
    }

    @Shadow public abstract int getInvulnerableTicks();

    @Shadow protected abstract double getHeadX(int p_31515_);

    @Shadow protected abstract double getHeadY(int p_31517_);

    @Shadow protected abstract double getHeadZ(int p_31519_);

    @Shadow @Final private float[] xRotHeads;

    @Shadow @Final private float[] yRotOHeads;

    @Shadow @Final private float[] yRotHeads;

    @Shadow @Final private float[] xRotOHeads;

    protected WitherBossMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void aiStep(CallbackInfo ci) {
        if (this.getType() == WarWitherEntityType.WAR_WITHER.get()) {
            if (bossEvent.isVisible()) {
                bossEvent.setVisible(false);
            }
            if (this instanceof WarWitherAboutEntity warWitherAboutEntity && warWitherAboutEntity.specialAction() && this.getInvulnerableTicks() <= 0 || OtherMainConfig.ReplicateVanillaWitherBehaviorWithoutInheritance) {
                super.aiStep();
                ci.cancel();
            }
        }
    }
}