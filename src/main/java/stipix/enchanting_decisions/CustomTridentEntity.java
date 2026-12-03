package stipix.enchanting_decisions;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import stipix.enchanting_decisions.enchantments.EnchantmentRegistry;

public class CustomTridentEntity extends AbstractArrow {
    private static final EntityDataAccessor<Byte> LOYALTY = SynchedEntityData.defineId(CustomTridentEntity.class, EntityDataSerializers.BYTE);
    private int IMPALING=0;
    private int WRATH=0;
    private boolean INFINITY=false;
    private int KNOCKBACK=0;

    private static final EntityDataAccessor<Boolean> ENCHANTED = SynchedEntityData.defineId(CustomTridentEntity.class, EntityDataSerializers.BOOLEAN);
    private static final float DRAG_IN_WATER = 0.99F;
    private static final boolean DEFAULT_DEALT_DAMAGE = false;
    private boolean dealtDamage = false;
    public int returnTimer;

    public CustomTridentEntity(EntityType<? extends net.minecraft.world.entity.projectile.arrow.ThrownTrident> entityType, Level world) {
        super(entityType, world);
    }

    public CustomTridentEntity(Level world, LivingEntity owner, ItemStack stack) {
        super(EntityTypes.TRIDENT, owner, world, stack, null);
        this.entityData.set(LOYALTY, this.getLoyalty(stack));
        this.entityData.set(ENCHANTED, stack.hasFoil());
        if(EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.IMPALING), stack)!=0){ // DECLARES/INITIALIZES IMPALING LEVEL
            IMPALING=EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.IMPALING), stack);
        }
        if(EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(EnchantmentRegistry.WRATH), stack)!=0){ // DECLARES/INITIALIZES WRATH LEVEL
            WRATH=EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(EnchantmentRegistry.WRATH), stack);
        }
        if(EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.INFINITY), stack)!=0){ // DECLARES/INITIALIZES INFINITY LEVEL
            INFINITY=true;
        }
        if(EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.KNOCKBACK), stack)!=0){ // DECLARES/INITIALIZES INFINITY LEVEL
            KNOCKBACK=EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.KNOCKBACK), stack);
        }
    }

    public CustomTridentEntity(Level world, double x, double y, double z, ItemStack stack) {
        super(EntityTypes.TRIDENT, x, y, z, world, stack, stack);
        this.entityData.set(LOYALTY, this.getLoyalty(stack));
        this.entityData.set(ENCHANTED, stack.hasFoil());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOYALTY, (byte)0);
        builder.define(ENCHANTED, false);
    }

    @Override
    public void tick() {
        if(this.inGroundTime > 0 && INFINITY) {
                this.discard();
        }

        if (this.inGroundTime > 4) {
            if (WRATH == 0) {
                this.dealtDamage = true;
            }
        }



        //TODO - Get WRATH to work
        try{
            this.level().broadcastDamageEvent(this.findHitEntity(this.position(),this.position()).getEntity(), new DamageSource(null));


        }catch (NullPointerException nullPointerException){
            //oops
        }

        Entity entity = this.getOwner();
        int loyaltyLevel = this.entityData.get(LOYALTY);
        if (loyaltyLevel > 0 && (this.dealtDamage || this.isNoPhysics()) && entity != null) {
            if (!this.isOwnerAlive()) {
                if (this.level() instanceof ServerLevel serverWorld && this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    this.spawnAtLocation(serverWorld, this.getPickupItem(), 0.1F);
                }

                this.discard();
            } else {
                if (!(entity instanceof Player) && this.position().distanceTo(entity.getEyePosition()) < entity.getBbWidth() + 1.0) {
                    this.discard();
                    return;
                }

                this.setNoPhysics(true);
                this.setGlowingTag(true);
                Vec3 vec3d = entity.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + vec3d.y * 0.015 * loyaltyLevel, this.getZ());
                double d = 0.05 * loyaltyLevel;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3d.normalize().scale(d)));
                if (this.returnTimer == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }

                this.returnTimer++;
            }
        }

        super.tick();
    }

    private boolean isOwnerAlive() {
        Entity entity = this.getOwner();
        return entity == null || !entity.isAlive() ? false : !(entity instanceof ServerPlayer) || !entity.isSpectator();
    }

    public boolean isEnchanted() {
        return this.entityData.get(ENCHANTED);
    }

    @Nullable
    @Override
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        return WRATH == 0 && this.dealtDamage ? null : super.findHitEntity(currentPosition, nextPosition);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        //this.getEntityWorld().spawnEntity(CustomTridentEntity)


        Entity entity = entityHitResult.getEntity();

        float attackDamage;
        if(entity.isInWaterOrRain() && IMPALING>0){ //+ Impaling effect
            attackDamage = 8.0F+(IMPALING*2);
            ((ServerLevel)level()).sendParticles(ParticleTypes.CRIT,
                    entity.getX(), entity.getY(), entity.getZ(), 2*(int)attackDamage, 0, 1, 0, 0.4f);
            level().playSound(this, entity.blockPosition(),SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.MASTER);
        }else{
            attackDamage = 8.0F; // no Impaling
        }

        Entity entity2 = this.getOwner();
        DamageSource damageSource = this.damageSources().trident(this, (Entity)(entity2 == null ? this : entity2));
        if (this.level() instanceof ServerLevel serverWorld) {
            attackDamage = EnchantmentHelper.modifyDamage(serverWorld, this.getWeaponItem(), entity, damageSource, attackDamage);
        }

        if (entity.hurtOrSimulate(damageSource, attackDamage)) {
            if (entity.getType() == EntityTypes.ENDERMAN) {
                return;
            }

            if (this.level() instanceof ServerLevel serverWorld) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(serverWorld, entity, damageSource, this.getWeaponItem(), item -> this.kill(serverWorld));
            }

            if (entity instanceof LivingEntity livingEntity) {
                doKnockback(livingEntity, damageSource);
                this.doPostHurtEffects(livingEntity);
            }
        }

        this.deflect(ProjectileDeflection.REVERSE, entity, this.owner, false, 1.0f);//TODO is 1.0 power reasonable???
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.02, 0.2, 0.02));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);

        if(WRATH>0) {//TODO - rapid fire/recursion
            if (this.level() instanceof ServerLevel serverWorld) {
                if (this.getOwner() instanceof LivingEntity livingOwner) {
                    CustomTridentEntity tridentEntity;
                    tridentEntity = Projectile.spawnProjectileFromRotation(CustomTridentEntity::new, serverWorld, this.getWeaponItem(), livingOwner, 0.0F, 2.5F, 0.0F);
                    tridentEntity.setRot(this.getYRot(), this.getXRot());
                    tridentEntity.setGlowingTag(true);
                    tridentEntity.setPos(entityHitResult.getEntity().getX(), entityHitResult.getEntity().getY() + 2, entityHitResult.getEntity().getZ());
                    if (livingOwner instanceof Player playerEntity) {
                        //tridentEntity.changeLookDirection(playerEntity.getHeadYaw(), playerEntity.getPitch());
                    }
                }
            }
        }

        if(INFINITY){
            this.discard();
        }

    }

    @Override   //Somehow necessary in order for it to apply the knockback to the projectile based off Knockback level
    protected void doKnockback(LivingEntity target, DamageSource source) {
        double d = this.getPickupItemStackOrigin() != null && this.level() instanceof ServerLevel serverWorld
                ? EnchantmentHelper.modifyKnockback(serverWorld, this.getPickupItemStackOrigin(), target, source, 0.0F)
                : 0.0F;
        if (d > 0.0) {
            double e = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 vec3d = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(d * 0.6 * e);
            if (vec3d.lengthSqr() > 0.0) {
                target.push(vec3d.x, 0.1, vec3d.z);
            }
        }
    }



    @Override
    protected void hitBlockEnchantmentEffects(ServerLevel world, BlockHitResult blockHitResult, ItemStack weaponStack) {
        Vec3 vec3d = blockHitResult.getBlockPos().clampLocationWithin(blockHitResult.getLocation());
        EnchantmentHelper.onHitBlock(
                world,
                weaponStack,
                this.getOwner() instanceof LivingEntity livingEntity ? livingEntity : null,
                this,
                null,
                vec3d,
                world.getBlockState(blockHitResult.getBlockPos()),
                item -> this.kill(world)
        );
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.getPickupItemStackOrigin();
    }

    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player) || this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.TRIDENT);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.dealtDamage = view.getBooleanOr("DealtDamage", false);
        this.entityData.set(LOYALTY, this.getLoyalty(this.getPickupItemStackOrigin()));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putBoolean("DealtDamage", this.dealtDamage);
    }

    private byte getLoyalty(ItemStack stack) {
        return this.level() instanceof ServerLevel serverWorld
                ? (byte)Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverWorld, stack, this), 0, 127)
                : 0;
    }

    @Override
    public void tickDespawn() {
        int i = this.entityData.get(LOYALTY);
        if (this.pickup != AbstractArrow.Pickup.ALLOWED || i <= 0) {
            super.tickDespawn();
        }
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
        return true;
    }
}

