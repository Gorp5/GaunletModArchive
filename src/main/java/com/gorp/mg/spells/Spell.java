package com.gorp.mg.spells;

import com.gorp.mg.entity.projectiles.MagicProjectile;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Spell {

    public Stack<Action> actions = new Stack<>();
    public Stack<Payload> payload = new Stack<>();
    public Stack<Behavior> behavior = new Stack<>();
    private int color = 0;

    public void putInstructions(Stack<Action> spellActions, Stack<Payload> spellPayload, Stack<Behavior> spellBehavior) {
        actions = spellActions;
        payload = spellPayload;
        behavior = spellBehavior;
        color = ProjectileData.getColor(this.payload.get(0).toString());
    }

    public void cast(float power, World worldIn, PlayerEntity playerIn) {
        if(actions != null && payload != null && behavior != null) {
            Stack<Action> tempActions = new Stack<>();
            tempActions.addAll(actions);
            Stack<Payload> tempPayload = new Stack<>();
            tempPayload.addAll(payload);
            LinkedList<Behavior> tempBehavior = new LinkedList<>();
            tempBehavior.addAll(behavior);

            if (tempPayload != null && tempActions != null)
                for (Action action : tempActions) {
                    switch (action) {

                        // Spawning things
                        case INSTR_SPAWN_PROJECTILE:
                            spawnProjectile(tempPayload.pop(), tempBehavior, worldIn, playerIn, power);
                            break;
                        case INSTR_SPAWN_ENTITY:
                            break;

                        // Break Block
                        case INSTR_BREAK_BLOCK:
                            break;

                        // Place Block
                        case INSTR_PLACE_BLOCK:
                            break;

                        // Change Gauntlet Things
                        case INSTR_CHANGE_DAMAGE:
                            break;
                        case INSTR_CHANGE_GLOW:
                            break;
                        case INSTR_CHANGE_MODEL:
                            break;
                    }
                }
            else {
            }
        }
    }

    private void spawnProjectile(Payload payload, LinkedList<Behavior> behavior, World worldIn, PlayerEntity playerIn, float power) {
        if (!worldIn.isRemote()) {
            MagicProjectile proj = new MagicProjectile(worldIn, payload, behavior, power);
            proj.setPosition(playerIn.getPosX(), playerIn.getPosY(), playerIn.getPosZ());
            proj.shoot(playerIn, playerIn.rotationPitch, playerIn.rotationYaw, 0.0F, 1.5F, 2.5F);
            worldIn.addEntity(proj);
        }
    }
}

