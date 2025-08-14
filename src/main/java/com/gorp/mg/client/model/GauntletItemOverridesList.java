package com.gorp.mg.client.model;

import com.gorp.mg.item.Gauntlet;
import com.gorp.mg.item.modules.ModuleBase;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemOverrideList;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;

public class GauntletItemOverridesList extends ItemOverrideList {
    public GauntletItemOverridesList()
    {
        super();
    }

    @Override
    public IBakedModel getModelWithOverrides(IBakedModel originalModel, ItemStack stack, World world, LivingEntity entity)
    {
        if(stack.getItem() instanceof Gauntlet) {
            LinkedList<ModelResourceLocation> modelLoc = new LinkedList<>();
            if(stack.hasTag()) {
                CompoundNBT nbt = stack.getTag();
                modelLoc.add(new ModelResourceLocation(new ResourceLocation(nbt.getString(Gauntlet.pKey)), "inventory"));
                modelLoc.add(new ModelResourceLocation(new ResourceLocation(nbt.getString(Gauntlet.bKey)), "inventory"));
            }
            return new GauntletFinalizedModel(originalModel, modelLoc);
        }
        return originalModel;
    }
}