package com.jerotes.warwither.mixin;

import com.jerotes.warwither.WarWither;
import com.jerotes.warwither.entity.WarWitherEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitherSkullRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.WitherSkull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WitherSkullRenderer.class)
public abstract class WitherSkullRendererMixin extends EntityRenderer<WitherSkull> {
    @Unique
    private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither_invulnerable.png");
    @Unique
    private static final ResourceLocation WITHER_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither.png");
    @Unique
    private static final ResourceLocation WITHER_LEGENDARY_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither_legendary.png");

    protected WitherSkullRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/projectile/WitherSkull;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void getTextureLocation(WitherSkull witherSkull, CallbackInfoReturnable<ResourceLocation> cir) {
        if (witherSkull.getOwner() instanceof WarWitherEntity warWitherEntity) {
            if (warWitherEntity.isLegendary()) {
                cir.setReturnValue(witherSkull.isDangerous() ? WITHER_INVULNERABLE_LOCATION : WITHER_LEGENDARY_LOCATION);
            }
            else {
                cir.setReturnValue(witherSkull.isDangerous() ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION);
            }
            cir.cancel();
        }
    }
}