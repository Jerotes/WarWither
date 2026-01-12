package com.jerotes.warwither.mixin;

import com.jerotes.warwither.client.config.OtherMainConfig;
import com.jerotes.warwither.entity.WarWitherEntity;
import com.jerotes.warwither.init.WarWitherEntityType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

@Mixin(WitherSkullBlock.class)
public abstract class WitherSkullBlockMixin extends SkullBlock {
    @Shadow
    private static BlockPattern getOrCreateWitherFull() {
        return null;
    }

    public WitherSkullBlockMixin(BlockBehaviour.Properties properties) {
        super(Types.WITHER_SKELETON, properties);
    }

    @Inject(method = "checkSpawn", at = @At("HEAD"), cancellable = true)
    private static void checkSpawn(Level level, BlockPos blockPos, SkullBlockEntity skullBlockEntity, CallbackInfo ci) {
        if (OtherMainConfig.ReplaceWither) {
            if (!level.isClientSide) {
                BlockState $$3 = skullBlockEntity.getBlockState();
                boolean $$4 = $$3.is(Blocks.WITHER_SKELETON_SKULL) || $$3.is(Blocks.WITHER_SKELETON_WALL_SKULL);
                if ($$4 && blockPos.getY() >= level.getMinBuildHeight() && level.getDifficulty() != Difficulty.PEACEFUL) {
                    BlockPattern.BlockPatternMatch $$5 = getOrCreateWitherFull().find(level, blockPos);
                    if ($$5 != null) {
                        WarWitherEntity $$6 = (WarWitherEntity) WarWitherEntityType.WAR_WITHER.get().create(level);
                        if ($$6 != null) {
                            CarvedPumpkinBlock.clearPatternBlocks(level, $$5);
                            BlockPos $$7 = $$5.getBlock(1, 2, 0).getPos();
                            $$6.moveTo((double) $$7.getX() + 0.5, (double) $$7.getY() + 0.55, (double) $$7.getZ() + 0.5, $$5.getForwards().getAxis() == Direction.Axis.X ? 0.0F : 90.0F, 0.0F);
                            $$6.yBodyRot = $$5.getForwards().getAxis() == Direction.Axis.X ? 0.0F : 90.0F;
                            $$6.makeInvulnerable();
                            Iterator var8 = level.getEntitiesOfClass(ServerPlayer.class, $$6.getBoundingBox().inflate(50.0)).iterator();

                            while (var8.hasNext()) {
                                ServerPlayer $$8 = (ServerPlayer) var8.next();
                                CriteriaTriggers.SUMMONED_ENTITY.trigger($$8, $$6);
                            }

                            level.addFreshEntity($$6);
                            CarvedPumpkinBlock.updatePatternBlocks(level, $$5);
                        }

                    }
                }
            }
            ci.cancel();
        }
    }
}