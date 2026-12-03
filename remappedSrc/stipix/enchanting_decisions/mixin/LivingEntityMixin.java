package stipix.enchanting_decisions.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin { //"extends Entity"

    @Shadow @Nullable public abstract LivingEntity getLastAttacker();

    //public LivingEntityMixin(EntityType<?> type, World world) {
    //    super(type, world);
    //}

    @Shadow
    public abstract @Nullable LivingEntity asLivingEntity();

//    @Redirect(method = "doHurtEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;doHurtEquipment(Lnet/minecraft/world/damagesource/DamageSource;F[Lnet/minecraft/world/entity/EquipmentSlot;)V"))
//    protected void doHurtEquipment(DamageSource damageSource, float f, EquipmentSlot... equipmentSlots){
//        //ItemStack instance, int amount, LivingEntity entity, EquipmentSlot slot
//        int amount = (int)Math.max(1.0F, f / 4.0F);
//        for(EquipmentSlot slot :equipmentSlots ) {
//            ItemStack instance = this.asLivingEntity().getItemBySlot(slot);
//            if (slot.isArmor()) {
//                Level world = this.asLivingEntity().level();
//                if (EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.THORNS), instance) != 0) {
//                    instance.hurtAndBreak(50, this.asLivingEntity(), slot);
//                    return;
//                }
//                instance.hurtAndBreak(amount, this.asLivingEntity(), slot);
//                return;
//            }
//            instance.hurtAndBreak(amount, this.asLivingEntity(), slot);
//        }
//    }
//    //TODO - re-implment. new name "doHurtEquipment"?
//    @Redirect(method = "damageEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damage(ILnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/EquipmentSlot;)V"))
//    protected void reduceDurability(ItemStack instance, int amount, LivingEntity entity, EquipmentSlot slot){
//        if(slot.isArmor()) {
//                Level world = entity.level();
//                if(EnchantmentHelper.getItemEnchantmentLevel(world.registryAccess().getOrThrow(Enchantments.THORNS), instance)!=0){
//                    instance.hurtAndBreak(50, entity, slot);
//                    return;
//                }
//                instance.hurtAndBreak(amount, entity, slot);
//                return;
//        }
//        instance.hurtAndBreak(amount, entity, slot);
//    }

    //TODO - re-implement new function names "getDamageAfterMagicAbsorb" and "getDamageAfterArmorAbsorb"?
//    //modify standard armor scaling
//    @Redirect(method = "applyArmorToDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/DamageUtil;getDamageLeft(Lnet/minecraft/entity/LivingEntity;FLnet/minecraft/entity/damage/DamageSource;FF)F"))
//    protected float applyArmorToDamage(LivingEntity armorWearer, float damage, DamageSource damageSource, float armor, float armorToughness) {
//        if (!damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
//            damage = Math.round(damage*(1-(armor/(armor+4f+(damage/(1f+(float) Math.log(1f+armorToughness))))))*2)/2.0f;
//        }
//        //=ROUND($B$10/($B$10+(4+($A$10/(1+(log(1+$C$10)))))),3)
//        /*
//        float t1 = 1f+(float) Math.log(1f+armorToughness);
//        float t2 = (armor+4f+(damage/t1));
//        float t3 = (1-(armor/t2));
//        return Math.round(damage*t3*2)/2.0f;
//        */
//        return damage;
//    }
//
//    // Modify Protection armor enchantment
//    @Redirect(method = "modifyAppliedDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/DamageUtil;getInflictedDamage(FF)F"))
//    protected float applyEnchantmentsToDamage(float damage, float protection, DamageSource source) {
//        if (source.is(DamageTypeTags.BYPASSES_EFFECTS)) {
//            return damage;
//        }
//        float t1 = Math.min(damage/(damage+16),.50f);
//        return Math.round(damage*(1-t1));
//
//    }

    @Inject(method = "dropExperience", at = @At("HEAD"), cancellable = true)
    protected void dropExperience(ServerLevel world, Entity attacker, CallbackInfo ci){
        ci.cancel();
    }



/*
    @Inject(method = "damageArmor", at = @At("HEAD"), cancellable = true)
    private void hurtAndBreak(DamageSource source, float amount, CallbackInfo ci) {


        ci.cancel();
    }
*/


}


