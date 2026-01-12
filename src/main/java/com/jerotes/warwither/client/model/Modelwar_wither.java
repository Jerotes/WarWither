package com.jerotes.warwither.client.model;

import com.jerotes.warwither.WarWither;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public class Modelwar_wither<T extends WitherBoss> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(WarWither.MODID, "war_wither"), "main");
	private static final String RIBCAGE = "ribcage";
	private static final String CENTER_HEAD = "center_head";
	private static final String RIGHT_HEAD = "right_head";
	private static final String LEFT_HEAD = "left_head";
	private static final float RIBCAGE_X_ROT_OFFSET = 0.065f;
	private static final float TAIL_X_ROT_OFFSET = 0.265f;
	private final ModelPart root;
	private final ModelPart centerHead;
	private final ModelPart rightHead;
	private final ModelPart leftHead;
	private final ModelPart ribcage;
	private final ModelPart tail;

	public Modelwar_wither(ModelPart modelPart) {
		this.root = modelPart;
		this.ribcage = modelPart.getChild(RIBCAGE);
		this.tail = modelPart.getChild("tail");
		this.centerHead = modelPart.getChild(CENTER_HEAD);
		this.rightHead = modelPart.getChild(RIGHT_HEAD);
		this.leftHead = modelPart.getChild(LEFT_HEAD);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition center_head = partdefinition.addOrReplaceChild("center_head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_head = partdefinition.addOrReplaceChild("right_head", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-9.0F, 4.0F, 0.0F));

		PartDefinition right_head_r1 = right_head.addOrReplaceChild("right_head_r1", CubeListBuilder.create().texOffs(57, 0).addBox(-1.0F, 0.0F, 0.0F, 3.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.3927F, 0.0F, 0.0F));

		PartDefinition left_head = partdefinition.addOrReplaceChild("left_head", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(9.0F, 4.0F, 0.0F));

		PartDefinition left_head_r1 = left_head.addOrReplaceChild("left_head_r1", CubeListBuilder.create().texOffs(57, 0).addBox(-2.0F, 0.0F, 0.0F, 3.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.3927F, 0.0F, 0.0F));

		PartDefinition shoulders = partdefinition.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(0, 16).addBox(-10.0F, 3.9F, -0.5F, 20.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition ribcage = partdefinition.addOrReplaceChild("ribcage", CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(46, 26).addBox(-4.5F, 0.0F, 1.5F, 9.0F, 13.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(24, 22).addBox(-5.5F, 1.5F, 0.5F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(24, 22).addBox(-5.5F, 4.0F, 0.5F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(24, 22).addBox(-5.5F, 6.5F, 0.5F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.9F, -0.5F));

		PartDefinition tail = partdefinition.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 22).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.9F, -0.5F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T t, float f, float f2, float f3, float f4, float f5) {
		float f6 = Mth.cos(f3 * 0.1f);
		this.ribcage.xRot = (0.065f + 0.05f * f6) * 3.1415927f;
		this.tail.setPos(0.0f, 6.9f + Mth.cos(this.ribcage.xRot) * 10.0f, -0.5f + Mth.sin(this.ribcage.xRot) * 10.0f);
		this.tail.xRot = (0.265f + 0.1f * f6) * 3.1415927f;
		this.centerHead.yRot = f4 * 0.017453292f;
		this.centerHead.xRot = f5 * 0.017453292f;
	}

	@Override
	public void prepareMobModel(T t, float f, float f2, float f3) {
		Modelwar_wither.setupHeadRotation(t, this.rightHead, 0);
		Modelwar_wither.setupHeadRotation(t, this.leftHead, 1);
	}

	private static <T extends WitherBoss> void setupHeadRotation(T t, ModelPart modelPart, int n) {
		modelPart.yRot = (((WitherBoss)t).getHeadYRot(n) - ((WitherBoss)t).yBodyRot) * 0.017453292f;
		modelPart.xRot = ((WitherBoss)t).getHeadXRot(n) * 0.017453292f;
	}
}

