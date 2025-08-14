package com.gorp.mg.client.model;

import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Direction;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class GauntletFinalizedModel implements IBakedModel {

    private LinkedList<ModelResourceLocation> modules;
    private IBakedModel parentModel;

    public GauntletFinalizedModel(IBakedModel parentModel, LinkedList<ModelResourceLocation> modules)
    {
        this.parentModel = parentModel;
        this.modules = modules;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, Random rand) {
        if(side == null) {
            List<BakedQuad> combinedQuadsList = new ArrayList();
            if(modules.size() > 0)
                combinedQuadsList.addAll(getGauntletQuads(modules, state, side, rand));
            combinedQuadsList.addAll(parentModel.getQuads(state, side, rand));
            return combinedQuadsList;
        }
        return parentModel.getQuads(state, side, rand);
    }

    // return a list of BakedQuads
    private List<BakedQuad> getGauntletQuads(LinkedList<ModelResourceLocation> pieces, @Nullable BlockState state, @Nullable Direction side, Random rand)
    {
        List<BakedQuad> quads = new LinkedList<>();

        for(ModelResourceLocation piece : pieces) {
            quads.addAll(Minecraft.getInstance().getItemRenderer().getItemModelMesher().getModelManager().getModel(piece).getQuads(state, side, rand));
        }

        return quads;
    }

    @Override
    public boolean isAmbientOcclusion() {
        return parentModel.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return parentModel.isGui3d();
    }

    @Override
    public boolean func_230044_c_() {
        return false;
    }

    @Override
    public boolean isBuiltInRenderer() {
        return parentModel.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return parentModel.getParticleTexture();
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return parentModel.getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        throw new UnsupportedOperationException("The finalised model does not have an override list.");
    }
}
