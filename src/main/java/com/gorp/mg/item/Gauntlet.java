package com.gorp.mg.item;

import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.spells.ICastable;
import com.gorp.mg.util.KeyboardHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.AirItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.LinkedList;
import java.util.List;

public class Gauntlet extends Item {

    public static final String pKey = "PLATING";
    public static final String bKey = "BASE";
    public static final String gKey = "GEM";
    public static final String sKey = "SPELL";

    public float power;
    public float stability;

    public int spellNum = 0;
    public LinkedList<Pearl> spells = new LinkedList<>();

    //TODO: Write NBT to item when item is initialized so that multiple model isn't made every time when it needs to be rendered and slapped onto the base model

    public Gauntlet() {
        super(new Item.Properties().group(ModularGauntlets.GAUNTLETTAB));
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, PlayerEntity playerIn, Hand handIn) {
        if(!playerIn.isSneaking() && spells != null)
        {
            if(spells.size() > 0 && spells.get(spellNum) != null)
                spells.get(spellNum).cast(power, worldIn, playerIn);
        }
        else if(spells != null) {
            spellNum = spellNum > spells.size() ? 0 : spellNum++;
            Minecraft.getInstance().fontRenderer.drawStringWithShadow( "Spell"/*spells.get(spellNum).getName()*/,
                    176  / 2,  165 / 2 - 150, spells.get(spellNum).getColor());
        }

        return super.onItemRightClick(worldIn, playerIn, handIn);
    }



    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        if(KeyboardHelper.isHoldingShift())
        {
        }
        else {
            tooltip.add(new StringTextComponent("Hold Shift for Specs"));
        }
        super.addInformation(stack, worldIn, tooltip, flagIn);
    }

    @Override
    public boolean hasCustomProperties() {
        return true;
    }
}
