package com.gorp.mg.entity.render;

import com.gorp.mg.entity.projectiles.MagicProjectile;
import com.gorp.mg.init.ModularGauntlets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class MagicRenderer extends EntityRenderer<MagicProjectile> {

    protected static final ResourceLocation texture = new ResourceLocation(ModularGauntlets.MOD_ID, "textures/entity/magic/projectiles.png");

    public MagicRenderer(EntityRendererManager renderManager) {
        super(renderManager);
    }

    @Override
    public ResourceLocation getEntityTexture(MagicProjectile entity) {
        return texture;
    }
}
