package stipix.enchanting_decisions.mixin;

import net.minecraft.core.Holder;
//import net.minecraft.item.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import stipix.enchanting_decisions.CustomTridentEntity;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin extends Item implements ProjectileItem {

    @Unique
    int IMPALING_LEVEL=0;

    public TridentItemMixin(Item.Properties settings) {
        super(settings);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    public void use(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack itemStack = user.getItemInHand(hand);
        if (itemStack.nextDamageWillBreak()) {
            cir.setReturnValue(InteractionResult.FAIL);
        } else {
            user.startUsingItem(hand);
            cir.setReturnValue(InteractionResult.CONSUME);
        }
        cir.cancel();
    }

    @Shadow
    public abstract int getUseDuration(ItemStack stack, LivingEntity user);

//    @Shadow
//    @Final
//    public static float ATTACK_DAMAGE;


    @Inject(method = "releaseUsing", at = @At("HEAD"),cancellable = true)
    public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks, CallbackInfoReturnable<Boolean> cir) {
        if (user instanceof Player playerEntity) {
            int i = this.getUseDuration(stack, user) - remainingUseTicks;
            if (i < 10) {
                cir.setReturnValue(false);
                cir.cancel();
            } else {
                float f = EnchantmentHelper.getTridentSpinAttackStrength(stack, playerEntity);
                if (stack.nextDamageWillBreak()) {
                    cir.setReturnValue(false);
                    cir.cancel();
                } else {
                    Holder<SoundEvent> registryEntry = (Holder<SoundEvent>)EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.TRIDENT_SOUND)
                            .orElse(SoundEvents.TRIDENT_THROW);
                    playerEntity.awardStat(Stats.ITEM_USED.get(this));

                    //RIPTIDE

                    if (f > 0.0F && playerEntity.isInWaterOrRain()) {
                        float g = playerEntity.getYRot();
                        float h = playerEntity.getXRot();
                        float j = -Mth.sin(g * (float) (Math.PI / 180.0)) * Mth.cos(h * (float) (Math.PI / 180.0));
                        float k = -Mth.sin(h * (float) (Math.PI / 180.0));
                        float l = Mth.cos(g * (float) (Math.PI / 180.0)) * Mth.cos(h * (float) (Math.PI / 180.0));
                        float m = Mth.sqrt(j * j + k * k + l * l);
                        j *= f / m;
                        k *= f / m;
                        l *= f / m;
                        playerEntity.push(j, k, l);
                        playerEntity.startAutoSpinAttack(20, 8.0F, stack);
                        if (playerEntity.onGround()) {
                            float n = 1.1999999F;
                            playerEntity.move(MoverType.SELF, new Vec3(0.0, n, 0.0));
                        }

                        world.playSound(null, playerEntity, registryEntry.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                        playerEntity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,60,0));
                        cir.setReturnValue(true);
                        cir.cancel();
                    }
                    else    //REGULAR TRIDENT THROW
                    {
                        if (world instanceof ServerLevel serverWorld) {

                            boolean hasInfinity = EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.INFINITY), stack)>0;
                            CustomTridentEntity tridentEntity;

                            if(!hasInfinity){
                                stack.hurtWithoutBreaking(1, playerEntity);
                                ItemStack itemStack = stack.consumeAndReturn(1, playerEntity);
                                tridentEntity = Projectile.spawnProjectileFromRotation(CustomTridentEntity::new, serverWorld, itemStack, playerEntity, 0.0F, 2.5F, 1.0F);
                                if (playerEntity.hasInfiniteMaterials()) {
                                    tridentEntity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                                }
                            }else{
                                            stack.hurtWithoutBreaking(2, playerEntity);
                                        tridentEntity = Projectile.spawnProjectileFromRotation(CustomTridentEntity::new, serverWorld, stack, playerEntity, 0.0F, 2.5F, 0.0F);
                                tridentEntity.pickup = AbstractArrow.Pickup.DISALLOWED;
                            }
                                world.playSound(null, tridentEntity, registryEntry.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                cir.setReturnValue(true);
                                cir.cancel();
                        }
                    }

                }
            }
        } else {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    @Override
    @Nullable
    public DamageSource getItemDamageSource(LivingEntity user) {
        if(user.getMainHandItem().getItem()==Items.TRIDENT){
            IMPALING_LEVEL=EnchantmentHelper.getItemEnchantmentLevel(user.registryAccess().getOrThrow(Enchantments.IMPALING),user.getMainHandItem());
        }
    return null;
    }


    @Override
    public float getAttackDamageBonus(Entity target, float baseAttackDamage, DamageSource damageSource) {
        //for(RegistryEntry<Enchantment> enchantment : itemStack.getEnchantments().getEnchantments()){
        //    int level = itemStack.getEnchantments().getLevel(enchantment);

        if(target.isInWaterOrRain()){
            return IMPALING_LEVEL*1.5F;

        }else{
            return 0.0F;
        }


    }



}
