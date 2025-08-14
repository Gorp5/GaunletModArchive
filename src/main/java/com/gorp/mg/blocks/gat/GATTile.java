package com.gorp.mg.blocks.gat;

import com.gorp.mg.init.RegistryHandler;
import com.gorp.mg.item.Gauntlet;
import com.gorp.mg.item.Pearl;
import com.gorp.mg.item.modules.ModuleBase;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.AirItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class GATTile extends LockableLootTileEntity implements ITickableTileEntity {

    public NonNullList<ItemStack> contents = NonNullList.withSize(8, ItemStack.EMPTY);


    private int numPlayersUsing;
    private IItemHandlerModifiable items = createHandler();

    private LazyOptional<IItemHandlerModifiable> itemhandler = LazyOptional.of(() -> items);


    public GATTile(TileEntityType<?> typeIn) {
        super(typeIn);
    }

    public GATTile() {
        this(RegistryHandler.GAT_TILE.get());
    }

    @Override
    public int getSizeInventory() {
        return 8;
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.contents;
    }

    @Override
    public void setItems(NonNullList<ItemStack> itemsIn) {
        this.contents = itemsIn;
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("gat");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory player) {
        return new GATContainer(id, player, this);
    }

    @Override
    public CompoundNBT write(CompoundNBT compound) {
        super.write(compound);
        if (!this.checkLootAndWrite(compound)) {
            ItemStackHelper.saveAllItems(compound, this.contents);
        }
        return compound;
    }

    @Override
    public void read(CompoundNBT compound) {
        super.read(compound);
        this.contents = NonNullList.withSize(this.getSizeInventory(), ItemStack.EMPTY);
        if (!this.checkLootAndRead(compound)) {
            ItemStackHelper.loadAllItems(compound, this.contents);
        }
    }

    private void playSound(SoundEvent sound) {
        double dx = (double) this.pos.getX() + 0.5d;
        double dy = (double) this.pos.getY() + 0.5d;
        double dz = (double) this.pos.getZ() + 0.5d;

        this.world.playSound((PlayerEntity) null, dx, dy, dz, sound, SoundCategory.BLOCKS, 0.5f, this.world.rand.nextFloat() * 0.1f + 0.9f);
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if(id == 1) {
            this.numPlayersUsing = type;
            return true;
        }
            return super.receiveClientEvent(id, type);
    }

    @Override
    public void openInventory(PlayerEntity player) {
        if(!player.isSpectator()) {
            if(numPlayersUsing < 0)
                numPlayersUsing = 0;
            else
                this.numPlayersUsing++;
            this.onOpenOrClose();
        }
    }

    @Override
    public void closeInventory(PlayerEntity player) {
        if(!player.isSpectator()) {
            this.numPlayersUsing--;
            this.onOpenOrClose();
        }
    }

    protected void onOpenOrClose() {
        Block block = this.getBlockState().getBlock();
        if(block instanceof GAT) {
            this.world.addBlockEvent(this.pos, block, 1, this.numPlayersUsing);
            this.world.notifyNeighborsOfStateChange(this.pos, block);
        }
    }

    public static int getPlayersUsing(IBlockReader reader, BlockPos pos) {
        BlockState blockstate = reader.getBlockState(pos);
        if(blockstate.hasTileEntity()) {
            TileEntity tileEntity = reader.getTileEntity(pos);
            if(tileEntity instanceof GATTile)
                return ((GATTile) tileEntity).numPlayersUsing;
        }
        return 0;
    }

    public static void swapContents(GATTile te, GATTile otherTe) {
        NonNullList<ItemStack> list = te.getItems();
        te.setItems(otherTe.getItems());
        otherTe.setItems(list);
    }

    @Override
    public void updateContainingBlockInfo() {
        super.updateContainingBlockInfo();
        if(this.itemhandler != null) {
            this.itemhandler.invalidate();
            this.itemhandler = null;
        }
    }

    @Nullable
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap,  @Nonnull Direction side) {
        if(cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return itemhandler.cast();
        }
        return super.getCapability(cap, side);
    }

    private IItemHandlerModifiable createHandler() {
        return new InvWrapper(this) {
            //TODO: Make certain slots only able to hold certain types of modules
        };
    }

    @Override
    public void remove() {
        super.remove();
        if(itemhandler != null)
            itemhandler.invalidate();
    }

    // Tick Method for handling crafting,
    //-----------------------------------------------------------------------
    private boolean isCrafted;

    @Override
    public void tick() {
        // Check if a gauntlet needs to be put into the output slot
        if(checkInputSlotsForModules()) {
            if(contents.get(3).getItem() instanceof AirItem) {
                if(isCrafted) {
                    contents.clear();
                    isCrafted = false;
                }
                else {
                    contents.set(3, getGauntlet());
                    isCrafted = true;
                }
            }
        }
        if(contents.get(7).getItem() instanceof Gauntlet) {
            if((contents.get(6).getItem() instanceof AirItem) && (contents.get(5).getItem() instanceof AirItem) && (contents.get(4).getItem() instanceof AirItem)) {
                Gauntlet gaunt = (Gauntlet) contents.get(7).getItem();
                for (int x = 0; x < gaunt.spells.size(); x++)
                    contents.set(x + 4, new ItemStack(gaunt.spells.get(0)));
            } else {
                Gauntlet gaunt = (Gauntlet) contents.get(7).getItem();
                gaunt.spells.clear();
                for(int x = 4; x < 8; x++)
                    if(contents.get(x).getItem() instanceof Pearl)
                        gaunt.spells.add((Pearl)contents.get(x).getItem());
            }
        }

    }

    private ItemStack getGauntlet() {
        ModuleBase base = (ModuleBase) contents.get(0).getItem();
        ModuleBase plating = (ModuleBase) contents.get(1).getItem();
        //ModuleBase brace = (ModuleBase) contents.get(2).getItem();
        Gauntlet gauntlet = (Gauntlet) RegistryHandler.GAUNTLET.get();

        ItemStack item = new ItemStack(gauntlet);
        CompoundNBT nbt = item.getTag();
        if(nbt == null)
            nbt = new CompoundNBT();

        nbt.putString(Gauntlet.pKey, plating.modelLoc);
        nbt.putString(Gauntlet.bKey, base.modelLoc);
        //nbt.putString(Gauntlet.pKey, plating.modelLoc);

        item.setTag(nbt);
        return item;
    }

    private boolean checkInputSlotsForModules() {
        for(int x = 0; x < 3; x++)
            if(!(contents.get(x).getItem() instanceof ModuleBase))
                return false;
        return true;
    }
    //-----------------------------------------------------------------------

}