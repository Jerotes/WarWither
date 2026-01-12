package com.jerotes.warwither.client.layer;

import com.jerotes.warwither.WarWither;
import com.jerotes.warwither.client.model.Modelwar_wither;
import com.jerotes.warwither.client.model.Modelwar_wither_armor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public class WarWitherArmorLayer extends EnergySwirlLayer<WitherBoss, Modelwar_wither<WitherBoss>> {
    private static final ResourceLocation WITHER_ARMOR_LOCATION = new ResourceLocation(WarWither.MODID, "textures/entity/wither/wither_armor.png");
    private final Modelwar_wither<WitherBoss> model;

    public WarWitherArmorLayer(RenderLayerParent<WitherBoss, Modelwar_wither<WitherBoss>> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
        this.model = new Modelwar_wither_armor<>(entityModelSet.bakeLayer(Modelwar_wither_armor.LAYER_LOCATION));
    }

    @Override
    protected float xOffset(float f) {
        return Mth.cos(f * 0.02f) * 3.0f;
    }

    @Override
    protected ResourceLocation getTextureLocation() {
        return WITHER_ARMOR_LOCATION;
    }

    @Override
    protected EntityModel<WitherBoss> model() {
        return this.model;
    }
}

