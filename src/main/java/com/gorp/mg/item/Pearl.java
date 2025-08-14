package com.gorp.mg.item;

import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.init.RegistryHandler;
import com.gorp.mg.spells.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Pearl extends Item implements ICastable {

    Spell spell = new Spell();
    Stack<Payload> payload = new Stack<>();
    Stack<Action> actions = new Stack<>();
    Stack<Behavior> behaviors = new Stack<>();


    public Pearl() {
        super(new Item.Properties().group(ModularGauntlets.GAUNTLETTAB)
                .maxStackSize(1)
        );
    }
    
    public static Item getPearlItem() {
        return RegistryHandler.SPELLPEARL.get();
    }

    public void setSpell(Stack<Payload> spellPayload, Stack<Action> spellActions, Stack<Behavior> spellBehaviors) {
        payload = new Stack<>();
        actions = new Stack<>();
        behaviors = new Stack<>();
        for(Action ac : spellActions)
            actions.push(ac);
        for(Payload ac : spellPayload)
            payload.push(ac);
        for(Behavior be : spellBehaviors)
            behaviors.push(be);
        spell.putInstructions(actions, payload, behaviors);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, PlayerEntity playerIn, Hand handIn) {
        cast(1, worldIn, playerIn);
        return super.onItemRightClick(worldIn, playerIn, handIn);
    }

    @Override
    public int getColor() {
        return 0;
    }

    @Override
    public void cast(float power, World worldIn, PlayerEntity playerIn) {
        if(spell == null) {
            return;
        }
        spell.cast(power, worldIn, playerIn);
    }

    @Override
    public boolean hasCustomProperties() {
        return true;
    }
}
