package com.gorp.mg.client.model.magic;

import com.gorp.mg.entity.projectiles.MagicProjectile;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;

public class MagicModel<MagicProjectile> extends EntityModel {
    private final ModelRenderer InnerFire;
    private final ModelRenderer OuterFire;

    public MagicModel() {
        textureWidth = 20;
        textureHeight = 18;

        InnerFire = new ModelRenderer(this);
        InnerFire.setRotationPoint(-8.0F, 16.0F, 8.0F);
        InnerFire.setTextureOffset(0, 10).addBox(6.0F, -2.0F, -10.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);

        OuterFire = new ModelRenderer(this);
        OuterFire.setRotationPoint(-8.0F, 16.0F, 8.0F);
        OuterFire.setTextureOffset(0, 0).addBox(5.5F, -2.5F, -10.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);
    }
    

    @Override
    public void setRotationAngles(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch){
        //previously the render function, render code was moved to a method below
    }

    @Override
    public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha){
        InnerFire.render(matrixStack, buffer, packedLight, packedOverlay);
        OuterFire.render(matrixStack, buffer, packedLight, packedOverlay);
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}