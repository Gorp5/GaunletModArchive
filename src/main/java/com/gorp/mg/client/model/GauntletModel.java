package com.gorp.mg.client.model;

import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class GauntletModel implements IBakedModel {

    private IBakedModel baseGauntletModel;
    private GauntletItemOverridesList gauntletItemOverridesList;

    private static final Logger LOGGER = LogManager.getLogger();
    private static boolean loggedError = false; // prevent spamming console

    public static final ModelResourceLocation modelResourceLocation
            = new ModelResourceLocation(new ResourceLocation("mg:gauntlet"), "inventory");

    public GauntletModel(IBakedModel gauntletmodel) {
        baseGauntletModel = gauntletmodel;
        gauntletItemOverridesList = new GauntletItemOverridesList();
    }

    // called for item rendering
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, Random rand) {
        return baseGauntletModel.getQuads(state, side, rand);
    }

    @Override
    public ItemOverrideList getOverrides() {
        return gauntletItemOverridesList;
    }

    // not needed for item, but hey
    @Override
    public boolean isAmbientOcclusion() {
        return baseGauntletModel.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return baseGauntletModel.isGui3d();
    }

    @Override
    public boolean func_230044_c_() {
        return baseGauntletModel.func_230044_c_();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return baseGauntletModel.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return baseGauntletModel.getParticleTexture();
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return baseGauntletModel.getItemCameraTransforms();
    }

}