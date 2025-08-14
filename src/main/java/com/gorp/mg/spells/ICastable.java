package com.gorp.mg.spells;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public interface ICastable {
    public int getColor();
    public void cast(float power, World worldIn, PlayerEntity playerIn);
}
