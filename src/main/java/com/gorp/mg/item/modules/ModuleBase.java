package com.gorp.mg.item.modules;

import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.util.KeyboardHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ModuleBase extends Item {
    // The stability multiplier of the module. Affects the cooldown in between pearl casts
    public float stabilityX = 0;

    // The power multiplier of the module. Affects the power of pearls casts
    public float powerX = 0;

    // The complexity multiplier of the module Affects the max complexity of casted pearls
    public float complexityX = 0;

    public String modelLoc;

    public ModuleBase(String resourceName) {
        super(new Item.Properties().group(ModularGauntlets.GAUNTLETTAB)
                .maxStackSize(1)
        );

        modelLoc = resourceName;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        if(KeyboardHelper.isHoldingShift())
        {
            if(stabilityX != 0)
                tooltip.add(new StringTextComponent("Stability: " + stabilityX));
            if(powerX != 0)
                tooltip.add(new StringTextComponent("powerX: " + powerX));
            if(complexityX != 0)
                tooltip.add(new StringTextComponent("Complexity: " + complexityX));
        }
        else {
            tooltip.add(new StringTextComponent("Hold Shift for Specs"));
        }
        super.addInformation(stack, worldIn, tooltip, flagIn);
    }
}
