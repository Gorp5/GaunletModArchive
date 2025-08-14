package com.gorp.mg.spells;

import com.gorp.mg.entity.projectiles.MagicProjectile;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

// Class to get things about each payload
public class ProjectileData {
    public static IParticleData[] getParticleData(Payload payload) {
        switch (payload) {
            case FIRE:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.FLAME};
            case ICE:
                return new IParticleData[] {ParticleTypes.ITEM_SNOWBALL, ParticleTypes.POOF, ParticleTypes.NAUTILUS};
            case WATER:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            case AIR:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            case EARTH:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            case LIGHTNING:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            case LIGHT:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            case DARK:
                return new IParticleData[] {ParticleTypes.FLAME, ParticleTypes.SMOKE, ParticleTypes.DRIPPING_LAVA};
            default:
                return new IParticleData[] {ParticleTypes.BARRIER, ParticleTypes.BARRIER, ParticleTypes.BARRIER};
        }
    }

    public interface PayloadHitBehavior {
        void behavior();
    }

    public static Payload getFromString(String key) {
        switch(key) {
            case "FIRE":        return Payload.FIRE;
            case "ICE":         return Payload.ICE;
            case "WATER":       return Payload.WATER;
            case "AIR":         return Payload.AIR;
            case "EARTH":       return Payload.EARTH;
            case "LIGHTNING":   return Payload.LIGHTNING;
            case "LIGHT":       return Payload.LIGHT;
            case "DARK":        return Payload.DARK;
            default:            return Payload.FIRE;
        }
    }

    public static Behavior getFromStringBehavior(String key) {
        switch(key) {
            case "FLOAT":           return Behavior.FLOAT;
            case "TARGET":          return Behavior.TARGET;
            case "MULTIPLY":        return Behavior.MULTIPLY;
            case "RAY_CAST":        return Behavior.RAY_CAST;
            case "IN_FLIGHT":       return Behavior.IN_FLIGHT;
            case "EXPLODE":         return Behavior.EXPLODE;
            case "TIMED":            return Behavior.TIMED;
            case "ROLLS":            return Behavior.ROLLS;
            default:                return Behavior.NONE;
        }
    }

    public static int getColor(String key) {
        switch(key) {
            case "FIRE":        return 0xF04F2D;
            case "ICE":         return 0xC7E9F1;
            case "WATER":       return 0x1C80D3;
            case "AIR":         return 0xE4EAB8;
            case "EARTH":       return 0x634711;
            case "LIGHTNING":   return 0xB2B210;
            case "LIGHT":       return 0xFFFFFF;
            case "DARK":        return 0x171715;
            default:            return 0xF04F2D;
        }
    }

    public static PayloadHitBehavior onHitBlock(MagicProjectile proj) {
        return () -> {
            switch(proj.payload) {
                case FIRE:
                    for(Behavior be : proj.behavior)
                        switch(be) {
                            case EXPLODE:
                                proj.world.createExplosion(proj, proj.getPosX(), proj.getPosY(), proj.getPosZ(), 1 * proj.powerMulti - 2, true, Explosion.Mode.BREAK);
                                break;
                            default:
                                proj.world.setBlockState(proj.getPosition(), Blocks.FIRE.getDefaultState());
                                break;
                        }
                    break;
                case ICE:
                    break;
                case WATER:
                    break;
                case AIR:
                    break;
                case EARTH:
                    break;
                case LIGHTNING:
                    break;
                case LIGHT:
                    break;
                case DARK:
                    break;
            }
        };
    }

    public static PayloadHitBehavior onHitEntity(MagicProjectile proj, LivingEntity entity) {
        return () -> {
            switch(proj.payload) {
                case FIRE:
                    for(Behavior be : proj.behavior)
                        switch(be) {
                            case EXPLODE:
                                proj.world.createExplosion(proj, proj.getPosX(), proj.getPosY(), proj.getPosZ(), 1 * proj.powerMulti - 2, false, Explosion.Mode.NONE);
                                break;
                            default:
                                entity.setFire(3 + (int)(proj.powerMulti * 3));
                                break;
                        }
                    break;
                case ICE:
                    break;
                case WATER:
                    break;
                case AIR:
                    break;
                case EARTH:
                    break;
                case LIGHTNING:
                    break;
                case LIGHT:
                    break;
                case DARK:
                    break;
            }
        };
    }


}
