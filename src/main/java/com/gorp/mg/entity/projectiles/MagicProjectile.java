package com.gorp.mg.entity.projectiles;

import com.gorp.mg.init.RegistryHandler;
import com.gorp.mg.spells.Behavior;
import com.gorp.mg.spells.DamageSourceSpell;
import com.gorp.mg.spells.Payload;
import com.gorp.mg.spells.ProjectileData;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.IPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SChangeGameStatePacket;
import net.minecraft.particles.IParticleData;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.*;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class MagicProjectile extends Entity implements IProjectile, IEntityAdditionalSpawnData {

    protected static final DataParameter<Optional<UUID>> field_212362_a = EntityDataManager.createKey(MagicProjectile.class, DataSerializers.OPTIONAL_UNIQUE_ID);

    // Fields
    //------------------------------------------------------------------------------------------------------------------
    @Nullable
    private boolean inGround;
    private boolean rolls;
    private boolean timed = false;
    private float airFriction = .98F;
    private int ticksInGround;
    private int ticksInAir;
    private int maxTime = 0;
    private double damage = 2.0D;
    public float powerMulti;


    private IParticleData[] particles;

    public Payload payload;
    public LinkedList<Behavior> behavior = new LinkedList<>();

    private int knockbackStrength = 1;

    private BlockState inBlockState;
    private UUID shootingEntity;

    private SoundEvent hitSound = this.getHitEntitySound();



    // Constructors
    //------------------------------------------------------------------------------------------------------------------
    public MagicProjectile(World worldIn, Payload payload, LinkedList<Behavior> behavior, float power) {
        this(RegistryHandler.MAGICPROJECTILE.get(), worldIn);
        this.payload = payload;
        powerMulti = power;
        for(Behavior be : behavior)
            this.behavior.add(be);
        for(Behavior be : this.behavior) {
            switch (be) {
                case TIMED: timed = true;
                    break;
                case ROLLS: rolls = true;
                    break;
            }
        }
    }

    public MagicProjectile(EntityType<? extends MagicProjectile> type, World worldIn) {
        super(type, worldIn);
    }



    // Set and get Methods
    //------------------------------------------------------------------------------------------------------------------
    protected float getEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 0.0F;
    }

    public boolean canBeAttackedWithItem() {
        return false;
    }

    private void setHitSound(SoundEvent soundIn) {
        this.hitSound = soundIn;
    }

    @OnlyIn(Dist.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
        this.setPosition(x, y, z);
        this.setRotation(yaw, pitch);
    }

    @OnlyIn(Dist.CLIENT)
    public void setVelocity(double x, double y, double z) {
        this.setMotion(x, y, z);
        if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
            float f = MathHelper.sqrt(x * x + z * z);
            this.rotationPitch = (float)(MathHelper.atan2(y, (double)f) * (double)(180F / (float)Math.PI));
            this.rotationYaw = (float)(MathHelper.atan2(x, z) * (double)(180F / (float)Math.PI));
            this.prevRotationPitch = this.rotationPitch;
            this.prevRotationYaw = this.rotationYaw;
            this.setLocationAndAngles(this.getPosX(), this.getPosY(), this.getPosZ(), this.rotationYaw, this.rotationPitch);
            this.ticksInGround = 0;
        }

    }

    private void setShooter(@Nullable Entity entityIn) {
        this.shootingEntity = entityIn == null ? null : entityIn.getUniqueID();
    }

    private void setDamage(double damage) {
        this.damage = damage;
    }

    private void setKnockbackStrength(int knockbackStrength) {
        this.knockbackStrength = knockbackStrength;
    }

    @Nullable
    private Entity getShooter() {
        return this.shootingEntity != null && this.world instanceof ServerWorld ? ((ServerWorld)this.world).getEntityByUuid(this.shootingEntity) : null;
    }

    private SoundEvent getHitEntitySound() {
        return SoundEvents.ENTITY_GENERIC_EXPLODE;
    }

    private SoundEvent getHitGroundSound() {
        return this.hitSound;
    }



    // Rendering Methods
    //------------------------------------------------------------------------------------------------------------------
    @OnlyIn(Dist.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        double d0 = this.getBoundingBox().getAverageEdgeLength() * 10.0D;
        if (Double.isNaN(d0)) {
            d0 = 1.0D;
        }

        d0 = d0 * 64.0D * getRenderDistanceWeight();
        return distance < d0 * d0;
    }



    // Shooting Methods
    //------------------------------------------------------------------------------------------------------------------
    public void shoot(Entity shooter, float pitch, float yaw, float p_184547_4_, float velocity, float inaccuracy) {
        float f = -MathHelper.sin(yaw * ((float)Math.PI / 180F)) * MathHelper.cos(pitch * ((float)Math.PI / 180F));
        float f1 = -MathHelper.sin(pitch * ((float)Math.PI / 180F));
        float f2 = MathHelper.cos(yaw * ((float)Math.PI / 180F)) * MathHelper.cos(pitch * ((float)Math.PI / 180F));
        this.shoot((double)f, (double)f1, (double)f2, velocity, inaccuracy);
        this.setMotion(this.getMotion().add(shooter.getMotion().x, shooter.onGround ? 0.0D : shooter.getMotion().y, shooter.getMotion().z));
    }

    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        Vec3d vec3d = (new Vec3d(x, y, z)).normalize().add(this.rand.nextGaussian() * (double)0.0075F * (double)inaccuracy, this.rand.nextGaussian() * (double)0.0075F * (double)inaccuracy, this.rand.nextGaussian() * (double)0.0075F * (double)inaccuracy).scale((double)velocity);
        this.setMotion(vec3d);
        float f = MathHelper.sqrt(horizontalMag(vec3d));
        this.rotationYaw = (float)(MathHelper.atan2(vec3d.x, vec3d.z) * (double)(180F / (float)Math.PI));
        this.rotationPitch = (float)(MathHelper.atan2(vec3d.y, (double)f) * (double)(180F / (float)Math.PI));
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        this.ticksInGround = 0;
    }



    // TICK METHOD!!
    //------------------------------------------------------------------------------------------------------------------
    public void tick() {
        super.tick();
        Vec3d vec3d = this.getMotion();
        if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
            float f = MathHelper.sqrt(horizontalMag(vec3d));
            this.rotationYaw = (float)(MathHelper.atan2(vec3d.x, vec3d.z) * (double)(180F / (float)Math.PI));
            this.rotationPitch = (float)(MathHelper.atan2(vec3d.y, (double)f) * (double)(180F / (float)Math.PI));
            this.prevRotationYaw = this.rotationYaw;
            this.prevRotationPitch = this.rotationPitch;
        }

        // Check if the projectile is in the ground
        BlockPos blockpos = new BlockPos(this);
        BlockState blockstate = this.world.getBlockState(blockpos);
        if (!blockstate.isAir(this.world, blockpos)) {
            VoxelShape voxelshape = blockstate.getCollisionShape(this.world, blockpos);
            if (!voxelshape.isEmpty()) {
                Vec3d vec3d1 = this.getPositionVec();

                for(AxisAlignedBB axisalignedbb : voxelshape.toBoundingBoxList()) {
                    if (axisalignedbb.offset(blockpos).contains(vec3d1)) {
                        this.inGround = true;
                        break;
                    }
                }
            }
        }

        // Ground bounding box stuff
        if (this.inGround) {
            if (this.inBlockState != blockstate && this.world.hasNoCollisions(this.getBoundingBox().grow(0.06D))) {
                this.inGround = false;
                this.setMotion(vec3d.mul((double)(this.rand.nextFloat() * 0.2F), (double)(this.rand.nextFloat() * 0.2F), (double)(this.rand.nextFloat() * 0.2F)));
                this.ticksInGround = 0;
                this.ticksInAir = 0;
            } else if (!this.world.isRemote) {
                this.func_225516_i_();
            }

        } else {
            ++this.ticksInAir;
            Vec3d vec3d2 = this.getPositionVec();
            Vec3d vec3d3 = vec3d2.add(vec3d);
            RayTraceResult raytraceresult = this.world.rayTraceBlocks(new RayTraceContext(vec3d2, vec3d3, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
            if (raytraceresult.getType() != RayTraceResult.Type.MISS) {
                vec3d3 = raytraceresult.getHitVec();
            }

            // Entity finding stuff
            while(!this.removed) {
                EntityRayTraceResult entityraytraceresult = this.rayTraceEntities(vec3d2, vec3d3);
                if (entityraytraceresult != null) {
                    raytraceresult = entityraytraceresult;
                }

                if (raytraceresult != null && raytraceresult.getType() == RayTraceResult.Type.ENTITY) {
                    Entity entity = ((EntityRayTraceResult)raytraceresult).getEntity();
                    Entity entity1 = this.getShooter();
                    if (entity instanceof PlayerEntity && entity1 instanceof PlayerEntity && !((PlayerEntity)entity1).canAttackPlayer((PlayerEntity)entity)) {
                        raytraceresult = null;
                        entityraytraceresult = null;
                    }
                }

                if (raytraceresult != null && raytraceresult.getType() != RayTraceResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, raytraceresult)) {
                    this.onHit(raytraceresult);
                    this.isAirBorne = true;
                }

                if (entityraytraceresult == null) {
                    break;
                }

                raytraceresult = null;
            }

            // Vector math stuff to move the projectile
            vec3d = this.getMotion();
            double d3 = vec3d.x;
            double d4 = vec3d.y;
            double d0 = vec3d.z;

            double d5 = this.getPosX() + d3;
            double d1 = this.getPosY() + d4;
            double d2 = this.getPosZ() + d0;
            float f1 = MathHelper.sqrt(horizontalMag(vec3d));

            while(this.rotationPitch - this.prevRotationPitch >= 180.0F) {
                this.prevRotationPitch += 360.0F;
            }

            while(this.rotationYaw - this.prevRotationYaw < -180.0F) {
                this.prevRotationYaw -= 360.0F;
            }

            while(this.rotationYaw - this.prevRotationYaw >= 180.0F) {
                this.prevRotationYaw += 360.0F;
            }

            this.rotationPitch = MathHelper.lerp(0.2F, this.prevRotationPitch, this.rotationPitch);
            this.rotationYaw = MathHelper.lerp(0.2F, this.prevRotationYaw, this.rotationYaw);
            float f2 = airFriction;
            float f3 = 0.05F;

            this.setMotion(vec3d.scale((double)f2));
            if (!this.hasNoGravity()) {
                Vec3d vec3d4 = this.getMotion();
                this.setMotion(vec3d4.x, vec3d4.y - (double)0.05F, vec3d4.z);
            }

            this.setPosition(d5, d1, d2);
            this.doBlockCollisions();
        }

        if(timed && ticksExisted >= maxTime)
            deliverPayloadBlock();

        if (world.isRemote)
            spawnParticles();

        if(ticksExisted > 180)
            this.remove();
    }

    private void func_225516_i_() {
        ++this.ticksInGround;
        if (this.ticksInGround >= 1200) {
            this.remove();
        }
    }



    // Methods that have to do with the payload
    //------------------------------------------------------------------------------------------------------------------
    private void spawnParticles() {
        if(particles == null)
            particles = ProjectileData.getParticleData(payload);
        for(int x = 0; x < 3; x++) {
            int index = world.rand.nextInt(particles.length);
            int i = x==0 ? 3 : 1;
                for(int y = 0; y < i; y++) {
                    world.addParticle(particles[index], this.getPosX() + world.rand.nextDouble() * 2 - 1, this.getPosY() + world.rand.nextDouble() * 2 - 1, this.getPosZ(), 0, 0, 0);
                }
            world.addParticle(particles[index], this.getPosX() + world.rand.nextDouble() * 2 - 1, this.getPosY() + world.rand.nextDouble() * 2 - 1, this.getPosZ(), 0, 0, 0);

        }
    }

    private void deliverPayloadBlock() {
        ProjectileData.PayloadHitBehavior payBehave;
        payBehave = ProjectileData.onHitBlock(this);
        payBehave.behavior();
        this.remove();
    }

    private void deliverPayloadEntity(LivingEntity entity) {
        ProjectileData.PayloadHitBehavior payBehave;
        payBehave = ProjectileData.onHitEntity(this, entity);
        payBehave.behavior();
        this.remove();
    }



    // Hitting stuff
    //------------------------------------------------------------------------------------------------------------------

    protected void onHit(RayTraceResult raytraceResultIn) {
        RayTraceResult.Type raytraceresult$type = raytraceResultIn.getType();
        if (raytraceresult$type == RayTraceResult.Type.ENTITY) {
            this.onEntityHit((EntityRayTraceResult)raytraceResultIn);
        } else if (raytraceresult$type == RayTraceResult.Type.BLOCK) {
            BlockRayTraceResult blockraytraceresult = (BlockRayTraceResult)raytraceResultIn;
            BlockState blockstate = this.world.getBlockState(blockraytraceresult.getPos());
            this.inBlockState = blockstate;
            Vec3d vec3d = blockraytraceresult.getHitVec().subtract(this.getPosX(), this.getPosY(), this.getPosZ());
            this.setMotion(vec3d);
            Vec3d vec3d1 = vec3d.normalize().scale((double)0.05F);
            this.setRawPosition(this.getPosX() - vec3d1.x, this.getPosY() - vec3d1.y, this.getPosZ() - vec3d1.z);
            this.playSound(this.getHitGroundSound(), 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
            this.inGround = true;
            this.setHitSound(SoundEvents.ENTITY_GENERIC_EXPLODE);
            blockstate.onProjectileCollision(this.world, blockstate, blockraytraceresult, this);
            if(timed && ticksExisted > maxTime);
            if(!timed)
                deliverPayloadBlock();
        }

    }

    private void projectileHit(LivingEntity living) {
        if(!timed)
            deliverPayloadEntity(living);
    }



    // Entity Stuff
    //------------------------------------------------------------------------------------------------------------------
    @Nullable
    private EntityRayTraceResult rayTraceEntities(Vec3d startVec, Vec3d endVec) {
        return ProjectileHelper.rayTraceEntities(this.world, this, startVec, endVec, this.getBoundingBox().expand(this.getMotion()).grow(1.0D), (p_213871_1_) -> {
            return !p_213871_1_.isSpectator() && p_213871_1_.isAlive() && p_213871_1_.canBeCollidedWith() && (p_213871_1_ != this.getShooter() || this.ticksInAir >= 5);
        });
    }

    private void onEntityHit(EntityRayTraceResult p_213868_1_) {
        Entity entity = p_213868_1_.getEntity();

        Entity entity1 = this.getShooter();
        DamageSource damagesource = new DamageSourceSpell("spell", this, entity1);
        if (entity1 != null) {
            ((LivingEntity)entity1).attackEntityFrom(damagesource, (float)damage);
        }

        if (entity.attackEntityFrom(damagesource, (float)damage)) {

            if (entity instanceof LivingEntity) {
                LivingEntity livingentity = (LivingEntity)entity;

                if (this.knockbackStrength > 0) {
                    Vec3d vec3d = this.getMotion().mul(1.0D, 0.0D, 1.0D).normalize().scale((double)this.knockbackStrength * 0.6D);
                    if (vec3d.lengthSquared() > 0.0D) {
                        livingentity.addVelocity(vec3d.x, 0.1D, vec3d.z);
                    }
                }

                if (!this.world.isRemote && entity1 instanceof LivingEntity) {
                    EnchantmentHelper.applyThornEnchantments(livingentity, entity1);
                    EnchantmentHelper.applyArthropodEnchantments((LivingEntity)entity1, livingentity);
                }

                this.projectileHit(livingentity);
                if (entity1 != null && livingentity != entity1 && livingentity instanceof PlayerEntity && entity1 instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)entity1).connection.sendPacket(new SChangeGameStatePacket(6, 0.0F));
                }
            }

            this.playSound(this.hitSound, 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
        } else {
            this.setMotion(this.getMotion().scale(-0.1D));
            this.rotationYaw += 180.0F;
            this.prevRotationYaw += 180.0F;
            this.ticksInAir = 0;
            if(!timed)
                this.remove();
        }
    }



    // NBT data stuff
    //------------------------------------------------------------------------------------------------------------------
    public void writeAdditional(CompoundNBT compound) {
        compound.putShort("life", (short)this.ticksInGround);
        if (this.inBlockState != null) {
            compound.put("inBlockState", NBTUtil.writeBlockState(this.inBlockState));
        }

        compound.putString("payload", payload.toString());
        for(int x = 0; x < behavior.size(); x++)
            compound.putString("behavior" + x, behavior.get(x).toString());

        compound.putBoolean("inGround", this.inGround);
        compound.putDouble("damage", this.damage);
        if (this.shootingEntity != null) {
            compound.putUniqueId("OwnerUUID", this.shootingEntity);
        }

        compound.putString("SoundEvent", Registry.SOUND_EVENT.getKey(this.hitSound).toString());
    }

    public void readAdditional(CompoundNBT compound) {
        this.ticksInGround = compound.getShort("life");
        if (compound.contains("inBlockState", 10)) {
            this.inBlockState = NBTUtil.readBlockState(compound.getCompound("inBlockState"));
        }

        this.payload = ProjectileData.getFromString(compound.getString("payload"));

        this.behavior = new LinkedList<>();
        int x = 0;
        boolean flag = true;
        while(compound.contains("behavior" + x)) {
            x++;
            this.behavior.push(ProjectileData.getFromStringBehavior((compound.getString("behavior" + x))));
        }

        this.inGround = compound.getBoolean("inGround");
        if (compound.contains("damage", 99)) {
            this.damage = compound.getDouble("damage");
        }

        if (compound.contains("SoundEvent", 8)) {
            this.hitSound = Registry.SOUND_EVENT.getValue(new ResourceLocation(compound.getString("SoundEvent"))).orElse(this.getHitEntitySound());
        }
    }
    @Override
    public void writeSpawnData(PacketBuffer buffer) {
        CompoundNBT tag = new CompoundNBT();
        tag.putString("payload", payload.toString());
        for(int x = 0; x < behavior.size(); x++)
            tag.putString("behavior" + x, behavior.get(x).toString());
        tag.putBoolean("rolls", rolls);
        tag.putBoolean("timed", timed);
        tag.putInt("maxTime", maxTime);
        buffer.writeCompoundTag(tag);
    }

    @Override
    public void readSpawnData(PacketBuffer additionalData) {
        CompoundNBT tag = additionalData.readCompoundTag();
        this.payload = ProjectileData.getFromString(tag.getString("payload"));
        LinkedList<Behavior> temp = new LinkedList<>();
        int x = 0;
        boolean flag = true;
        while(tag.contains("behavior" + x)) {
            x++;
            temp.add(ProjectileData.getFromStringBehavior(tag.getString("behavior" + x)));
        }

        rolls = tag.getBoolean("rolls");
        timed = tag.getBoolean("timed");
        maxTime = tag.getInt("maxTime");

        this.behavior = temp;
    }



    protected void registerData() {
        this.dataManager.register(field_212362_a, Optional.empty());
    }

    public void setEnchantmentEffectsFromEntity(LivingEntity p_190547_1_, float p_190547_2_) {
        int i = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.POWER, p_190547_1_);
        int j = EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.PUNCH, p_190547_1_);
        this.setDamage((double)(p_190547_2_ * 2.0F) + this.rand.nextGaussian() * 0.25D + (double)((float)this.world.getDifficulty().getId() * 0.11F));
        if (i > 0) {
            this.setDamage(this.damage + (double)i * 0.5D + 0.5D);
        }

        if (j > 0) {
            this.setKnockbackStrength(j);
        }

        if (EnchantmentHelper.getMaxEnchantmentLevel(Enchantments.FLAME, p_190547_1_) > 0) {
            this.setFire(100);
        }

    }

    @Nonnull
    @Override
    public IPacket<?> createSpawnPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

