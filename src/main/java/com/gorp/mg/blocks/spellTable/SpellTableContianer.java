package com.gorp.mg.blocks.spellTable;

import com.gorp.mg.init.ModularGauntlets;
import com.gorp.mg.init.RegistryHandler;
import com.gorp.mg.spells.Action;
import com.gorp.mg.spells.Behavior;
import com.gorp.mg.spells.Payload;
import net.minecraft.client.gui.widget.ToggleWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.ImageButton;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.gui.widget.ExtendedButton;

import java.util.Objects;
import java.util.Stack;

public class SpellTableContianer extends Container {

    public final SpellTableTile tileEntity;
    private final IWorldPosCallable canInteractWithCallable;

    public SpellTableContianer(final int windowId, final PlayerInventory playerInventory, final SpellTableTile tileEntity) {
        super(RegistryHandler.SPELL_TABLE_CONTAINER.get(), windowId);

        this.tileEntity = tileEntity;
        this.canInteractWithCallable = IWorldPosCallable.of(tileEntity.getWorld(), tileEntity.getPos());

        // Main Inventory
        addSlot(new Slot(tileEntity, 0, 80, 48));
        addSlot(new Slot(tileEntity, 1, 80, 81));

        // Main Player Inventory
        int startX = 8;
        int slotSizePlus2 = 18;
        int startPlayerInvY = 118;
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(new Slot(playerInventory, 9 + (row * 9) + column, startX + (column * slotSizePlus2),
                        startPlayerInvY + (row * slotSizePlus2)));
            }
        }

        // Hotbar
        int hotbarY = startPlayerInvY + 18 * 3 + 4;
        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(playerInventory, column, startX + (column * slotSizePlus2), hotbarY));
        }
    }

    private static SpellTableTile getTileEntity(final PlayerInventory playerInventory, final PacketBuffer data) {
        Objects.requireNonNull(playerInventory, "Player inventory cannot be null");
        Objects.requireNonNull(data, "Data packetBuffer cannot be null");

        final TileEntity tileAtPos = (playerInventory.player.world.getTileEntity(data.readBlockPos()));
        if(tileAtPos instanceof SpellTableTile) {
            return (SpellTableTile) tileAtPos;
        }
        throw new IllegalStateException("Tile entity is not correct:" + tileAtPos);
    }

    public SpellTableContianer(final int windowId, final PlayerInventory playerInventory, final PacketBuffer data) {
        this(windowId, playerInventory, getTileEntity(playerInventory, data));
    }

    @Override
    public boolean canInteractWith(PlayerEntity playerIn) {
        return isWithinUsableDistance(canInteractWithCallable, playerIn, RegistryHandler.SPELL_TABLE.get());
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            if (index < 36) {
                if (!this.mergeItemStack(itemstack1, 36, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(itemstack1, 0, 36, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return itemstack;
    }
}
