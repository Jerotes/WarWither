package com.jerotes.warwither.client.renderer;

import com.jerotes.warwither.WarWither;
import com.jerotes.warwither.client.layer.GlowOtherBodyLayer;
import com.jerotes.warwither.client.layer.WarWitherArmorLayer;
import com.jerotes.warwither.client.model.Modelwar_wither;
import com.jerotes.warwither.entity.WarWitherEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class WarWitherRenderer extends MobRenderer<WitherBoss, Modelwar_wither<WitherBoss>> {
	private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither_invulnerable.png");
	private static final ResourceLocation WITHER_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither.png");
	private static final ResourceLocation WITHER_LEGENDARY_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither_legendary.png");

	public WarWitherRenderer(EntityRendererProvider.Context context) {
		super(context, new Modelwar_wither<>(context.bakeLayer(Modelwar_wither.LAYER_LOCATION)), 1.0F);
		this.addLayer(new GlowOtherBodyLayer<>(this, new Modelwar_wither(context.bakeLayer(Modelwar_wither.LAYER_LOCATION))));
		this.addLayer(new WarWitherArmorLayer(this, context.getModelSet()));
	}

	protected int getBlockLightLevel(WitherBoss witherBoss, BlockPos blockPos) {
		return 15;
	}

	@Override
	public void render(WitherBoss entity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
		if (entity instanceof WarWitherEntity warWitherEntity) {
			//锁定渲染
			if (warWitherEntity.getLightUseTick() > 0) {
				poseStack.pushPose();
				float f7 = warWitherEntity.getLightLockX() + 0.5f;
				float f8 = warWitherEntity.getLightLockY() - 1.0f;
				float f9 = warWitherEntity.getLightLockZ() + 0.5f;
				float f10 = (float)(f7 - Mth.lerp((double)f2, warWitherEntity.xo, warWitherEntity.getX()));
				float f11 = (float)(f8 - Mth.lerp((double)f2, warWitherEntity.yo, warWitherEntity.getY()));
				float f12 = (float)(f9 - Mth.lerp((double)f2, warWitherEntity.zo, warWitherEntity.getZ()));
				renderWitherLightLock(f10, f11, f12, f2, warWitherEntity.tickCount, poseStack, multiBufferSource, n);
				poseStack.popPose();
			}
			if (warWitherEntity.getInvulnerableTicks() > 0 && warWitherEntity.getInvulnerableTicks() <= 110) {
				int spellLevel = warWitherEntity.spellLevel;
				for (int i = 0; i < spellLevel; ++i) {
					poseStack.pushPose();
					poseStack.translate(
							spellLevel * 0.5f * ((110 - warWitherEntity.getInvulnerableTicks()) / 110f) * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * ((110 - warWitherEntity.getInvulnerableTicks()) / 110f) * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * ((110 - warWitherEntity.getInvulnerableTicks()) / 110f) * (entity.getRandom().nextFloat() - 0.5f)
					);
					super.render(entity, f, f2, poseStack, multiBufferSource, n);
					poseStack.popPose();
				}
				super.render(entity, f, f2, poseStack, multiBufferSource, n);
			}
			else if (warWitherEntity.deathTime > 0) {
				int spellLevel = warWitherEntity.deathTime / 10;
				for (int i = 0; i < spellLevel; ++i) {
					poseStack.pushPose();
					poseStack.translate(
							spellLevel * 0.5f * (warWitherEntity.deathTime / 40f) * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * (warWitherEntity.deathTime / 40f) * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * (warWitherEntity.deathTime / 40f) * (entity.getRandom().nextFloat() - 0.5f)
					);
					super.render(entity, f, f2, poseStack, multiBufferSource, n);
					poseStack.popPose();
				}
				super.render(entity, f, f2, poseStack, multiBufferSource, n);
			}
			else if (warWitherEntity.getRushUseTick() <= 20 && warWitherEntity.getRushUseTick() > 0) {
				int spellLevel = 2;
				for (int i = 0; i < spellLevel; ++i) {
					poseStack.pushPose();
					poseStack.translate(
							spellLevel * 0.5f * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * (entity.getRandom().nextFloat() - 0.5f),
							spellLevel * 0.5f * (entity.getRandom().nextFloat() - 0.5f)
					);
					super.render(entity, f, f2, poseStack, multiBufferSource, n);
					poseStack.popPose();
				}
				super.render(entity, f, f2, poseStack, multiBufferSource, n);
			}
			else {
				super.render(entity, f, f2, poseStack, multiBufferSource, n);
			}

		}
		else {
			super.render(entity, f, f2, poseStack, multiBufferSource, n);
		}
	}

	private static final RenderType BEAM = RenderType.lightning();
	public static void renderWitherLightLock(float f, float f2, float f3, float f4, int n, PoseStack poseStack, MultiBufferSource multiBufferSource, int n2) {
		float f5 = Mth.sqrt(f * f + f3 * f3);
		float f6 = Mth.sqrt(f * f + f2 * f2 + f3 * f3);
		poseStack.pushPose();
		poseStack.translate(0.0f, 2.0f, 0.0f);
		poseStack.mulPose(Axis.YP.rotation((float)(-Math.atan2(f3, f)) - 1.5707964f));
		poseStack.mulPose(Axis.XP.rotation((float)(-Math.atan2(f5, f2)) - 1.5707964f));
		VertexConsumer vertexConsumer = multiBufferSource.getBuffer(BEAM);
		float f7 = 0.0f - ((float)n + f4) * 0.01f;
		float f8 = Mth.sqrt(f * f + f2 * f2 + f3 * f3) / 32.0f - ((float)n + f4) * 0.01f;
		int n3 = 8;
		float f9 = 0.0f;
		float f10 = 0.75f;
		float f11 = 0.0f;
		PoseStack.Pose pose = poseStack.last();
		Matrix4f matrix4f = pose.pose();
		Matrix3f matrix3f = pose.normal();
		for (int i = 1; i <= 8; ++i) {
			float f12 = Mth.sin((float)i * 6.2831855f / 8.0f) * 0.75f;
			float f13 = Mth.cos((float)i * 6.2831855f / 8.0f) * 0.75f;
			float f14 = (float)i / 8.0f;
			vertexConsumer.vertex(matrix4f, f9 * 0.2f, f10 * 0.2f, 0.0f).color(0, 0, 0, 255).uv(f11, f7).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n2).normal(matrix3f, 0.0f, -1.0f, 0.0f).endVertex();
			vertexConsumer.vertex(matrix4f, f9, f10, f6).color(255, 255, 255, 255).uv(f11, f8).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n2).normal(matrix3f, 0.0f, -1.0f, 0.0f).endVertex();
			vertexConsumer.vertex(matrix4f, f12, f13, f6).color(255, 255, 255, 255).uv(f14, f8).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n2).normal(matrix3f, 0.0f, -1.0f, 0.0f).endVertex();
			vertexConsumer.vertex(matrix4f, f12 * 0.2f, f13 * 0.2f, 0.0f).color(0, 0, 0, 255).uv(f14, f7).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(n2).normal(matrix3f, 0.0f, -1.0f, 0.0f).endVertex();
			f9 = f12;
			f10 = f13;
			f11 = f14;
		}
		poseStack.popPose();
	}

	@Override
	protected float getFlipDegrees(WitherBoss witherBoss) {
		return 0.0f;
	}
	@Override
	protected void setupRotations(WitherBoss witherBoss, PoseStack poseStack, float f, float f2, float f3) {
		if (witherBoss.getInvulnerableTicks() > 0) {
			float speed = (witherBoss.getInvulnerableTicks() / 220f) * 360f;
			float trueUse = speed * ((220f - witherBoss.getInvulnerableTicks()) / 10f);
			if (witherBoss.getInvulnerableTicks() <= 20) {
				float use = trueUse % 360;
				trueUse -= use * (20f / witherBoss.getInvulnerableTicks());
			}
			super.setupRotations(witherBoss, poseStack, f, f2 + trueUse, f3);
		}
		else {
			float trueUse = 0;
			if (witherBoss instanceof WarWitherEntity warWitherEntity) {
				if (warWitherEntity.getWaltzUseTick() > 0) {
					trueUse = warWitherEntity.getWaltzUseTick() * 360f / 80f * 5;
				}
			}
			super.setupRotations(witherBoss, poseStack, f, f2 + trueUse, f3);
			if (witherBoss instanceof WarWitherEntity warWitherEntity) {
				if (warWitherEntity.getRushUseTick() <= 20 && warWitherEntity.getRushUseTick() > 0) {
					float f4 = -45;
					if (warWitherEntity.getRushUseTick() > 15) {
						f4 = (warWitherEntity.getRushUseTick() - 15) * 9 - 45;
					}
					if (warWitherEntity.getRushUseTick() <= 5) {
						f4 = -warWitherEntity.getRushUseTick() * 9;
					}
					poseStack.mulPose(Axis.XP.rotationDegrees(f4));
				}
			}
		}
	}

	public ResourceLocation getTextureLocation(WitherBoss witherBoss) {
		ResourceLocation resourceLocation = WITHER_LOCATION;
		if (witherBoss instanceof WarWitherEntity warWitherEntity && warWitherEntity.isLegendary()) {
			resourceLocation = WITHER_LEGENDARY_LOCATION;
		}
		int n = witherBoss.getInvulnerableTicks();
		if (n > 0) {
			return (n > 80 || n / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : resourceLocation;
		}
		if (witherBoss instanceof WarWitherEntity warWitherEntity) {
			int n2 = 80 - warWitherEntity.getBombUseTick();
			return warWitherEntity.getBombUseTick() != 0 && (n2 / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : resourceLocation;
		}
		return resourceLocation;
	}

	protected void scale(WitherBoss witherBoss, PoseStack poseStack, float f) {
		float f2 = 2.0F;
		int f3 = witherBoss.getInvulnerableTicks();
		if (f3 > 0) {
			int f4 = witherBoss.getInvulnerableTicks() - 20;
			f2 -= ((float)f4 - f) / 220.0F * 0.5F;
		}

		poseStack.scale(f2, f2, f2);
	}
}
