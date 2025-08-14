package com.gorp.mg.blocks.spellTable;

import com.gorp.mg.init.RegistryHandler;
import com.gorp.mg.item.Pearl;
import com.gorp.mg.spells.Action;
import com.gorp.mg.spells.Behavior;
import com.gorp.mg.spells.Payload;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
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
import java.util.LinkedList;
import java.util.Stack;

public class SpellTableTile extends LockableLootTileEntity implements ITickableTileEntity {

    public NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    private int numPlayersUsing;
    private IItemHandlerModifiable items = createHandler();
    private LazyOptional<IItemHandlerModifiable> itemhandler = LazyOptional.of(() -> items);

    public SpellTableTile(TileEntityType<?> typeIn) {
        super(typeIn);
    }

    public SpellTableTile() {
        this(RegistryHandler.SPELL_TABLE_TILE.get());
    }

    @Override
    public int getSizeInventory() {
        return 2;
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
        return new TranslationTextComponent("spell");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory player) {
        return new SpellTableContianer(id, player, this);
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
        if(block instanceof SpellTable) {
            this.world.addBlockEvent(this.pos, block, 1, this.numPlayersUsing);
            this.world.notifreflectioyNeighborsOfStateChange(this.pos, block);
        }
    }

    public static int getPlayersUsing(IBlockReader reader, BlockPos pos) {
        BlockState blockstate = reader.getBlockState(pos);
        if(blockstate.hasTileEntity()) {
            TileEntity tileEntity = reader.getTileEntity(pos);
            if(tileEntity instanceof SpellTableTile)
                return ((SpellTableTile) tileEntity).numPlayersUsing;
        }
        return 0;
    }

    public static void swapContents(SpellTableTile te, SpellTableTile otherTe) {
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
            @Override
            public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                return stack.getItem() instanceof Pearl;
            }
            //TODO: Make certain slots only able to hold certain types of modules
        };
    }

    @Override
    public void remove() {
        super.remove();
        if(itemhandler != null)
            itemhandler.invalidate();
    }

    // Crafting of spells
    //-----------------------------------------------------------------------
    Stack<Payload> payload = new Stack<>();
    Stack<Behavior> behavior = new Stack<>();
    Stack<Action> actions = new Stack<>();
    boolean crafted = false;

    public void addPayload(Payload pay) {
        if(payload.size() > 0) {
            payload.pop();
            payload.push(pay);
        }
        else
            payload.push(pay);
    }

    public void addAction(Action ac) {
        actions.push(ac);
    }

    public void addBehavior(Behavior be) {
        behavior.push(be);
    }

    public void clearSpell() {
        payload  = new Stack<>();
        behavior  = new Stack<>();
        actions  = new Stack<>();
    }

    @Override
    public void tick() {
        if(!(contents.get(0).getItem() instanceof AirItem) && payload.size() == behavior.size() && behavior.size() == actions.size() && payload.size() > 0)
            craft();
        if(crafted && (contents.get(1).getItem() instanceof AirItem)) {
            contents.clear();
            crafted = false;
        }
    }

    public void craft() {
        Pearl spell = (Pearl)Pearl.getPearlItem();
        spell.setSpell(payload, actions, behavior);
        contents.set(1, new ItemStack(spell));
        updateContainingBlockInfo();
        crafted = true;
    }
    //-----------------------------------------------------------------------

}