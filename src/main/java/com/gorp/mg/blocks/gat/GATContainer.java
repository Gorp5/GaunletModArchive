package com.gorp.mg.blocks.gat;

import com.gorp.mg.init.RegistryHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IWorldPosCallable;

import java.util.Objects;

public class GATContainer extends Container {

    public final GATTile tileEntity;
    private final IWorldPosCallable canInteractWithCallable;
    private final PlayerInventory inv;

    public GATContainer(final int windowId, final PlayerInventory playerInventory, final GATTile tileEntity) {
        super(RegistryHandler.GAT_BLOCK_CONTAINER.get(), windowId);
        inv = playerInventory;
        this.tileEntity = tileEntity;
        this.canInteractWithCallable = IWorldPosCallable.of(tileEntity.getWorld(), tileEntity.getPos());
        //TODO: Add in different tabs into the GATContainer in order to make gauntlets more modular

        // Main Inventory
        addSlot(new Slot(tileEntity, 0, 62 + 18 * 0 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 1, 62 + 18 * 1 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 2, 62 + 18 * 2 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 3, 132 + 1, 16 + 1));

        // Main Player Inventory
        int startX = 8 + 1;
        int slotSizePlus2 = 18;
        int startPlayerInvY = 51 + 1;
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

    public void changeToSpells() {
        GATScreen.changeToSpells();
        inventorySlots.clear();

        // Main Inventory
        addSlot(new Slot(tileEntity, 4, 62 + 18 * 0 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 5, 62 + 18 * 1 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 6, 62 + 18 * 2 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 7, 132 + 1, 16 + 1));

        // Main Player Inventory
        int startX = 8 + 1;
        int slotSizePlus2 = 18;
        int startPlayerInvY = 51 + 1;
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(new Slot(inv, 9 + (row * 9) + column, startX + (column * slotSizePlus2),
                        startPlayerInvY + (row * slotSizePlus2)));
            }
        }

        // Hotbar
        int hotbarY = startPlayerInvY + 18 * 3 + 4;
        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(inv, column, startX + (column * slotSizePlus2), hotbarY));
        }
    }

    public void changeToGauntlet() {
        GATScreen.changeToGauntlet();
        inventorySlots.clear();
        // Main Inventory
        addSlot(new Slot(tileEntity, 0, 62 + 18 * 0 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 1, 62 + 18 * 1 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 2, 62 + 18 * 2 + 1, 16 + 1));
        addSlot(new Slot(tileEntity, 3, 132 + 1, 16 + 1));

        // Main Player Inventory
        int startX = 8 + 1;
        int slotSizePlus2 = 18;
        int startPlayerInvY = 51 + 1;
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(new Slot(inv, 9 + (row * 9) + column, startX + (column * slotSizePlus2),
                        startPlayerInvY + (row * slotSizePlus2)));
            }
        }

        // Hotbar
        int hotbarY = startPlayerInvY + 18 * 3 + 4;
        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(inv, column, startX + (column * slotSizePlus2), hotbarY));
        }
    }

    private static GATTile getTileEntity(final PlayerInventory playerInventory, final PacketBuffer data) {
        Objects.requireNonNull(playerInventory, "Player inventory cannot be null");
        Objects.requireNonNull(data, "Data packetBuffer cannot be null");

        final TileEntity tileAtPos = (playerInventory.player.world.getTileEntity(data.readBlockPos()));
        if(tileAtPos instanceof GATTile) {
            return (GATTile) tileAtPos;
        }
        throw new IllegalStateException("Tile entity is not correct:" + tileAtPos);
    }

    public GATContainer(final int windowId, final PlayerInventory playerInventory, final PacketBuffer data) {
        this(windowId, playerInventory, getTileEntity(playerInventory, data));
    }

    @Override
    public boolean canInteractWith(PlayerEntity playerIn) {
        return isWithinUsableDistance(canInteractWithCallable, playerIn, RegistryHandler.GAT_BLOCK.get());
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
