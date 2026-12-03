package stipix.enchanting_decisions.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class MiscToolRepairMixin {

    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract DataComponentMap getComponents();

    @Shadow
    public abstract Holder<Item> typeHolder();

    @Inject(method = "isValidRepairItem", at = @At("RETURN"), cancellable = true)
    public void isValidRepairItem(ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        //RepairableComponent repairableComponent = this.getComponents().get(DataComponentTypes.REPAIRABLE);
        if (
                (this.typeHolder().value() == (Items.BOW) && ingredient.is(Items.STRING)) ||
                (this.typeHolder().value() == (Items.CROSSBOW) && ingredient.is(Items.STRING)) ||
                (this.typeHolder().value() == (Items.SHEARS) && ingredient.is(Items.IRON_INGOT)) ||
                (this.typeHolder().value() == (Items.FLINT_AND_STEEL) && ingredient.is(Items.FLINT)) ||
                (this.typeHolder().value() == (Items.FISHING_ROD) && ingredient.is(Items.STRING)) ||
                (this.typeHolder().value() == (Items.SHIELD) && ingredient.is(Items.IRON_INGOT)) ||
                (this.typeHolder().value() == (Items.MACE) && ingredient.is(Items.IRON_BLOCK)) ||
                (this.typeHolder().value() == (Items.TRIDENT) && ingredient.is(Items.PRISMARINE_CRYSTALS))
        ){
            cir.setReturnValue(true);
            cir.cancel();
        }
        //cir.setReturnValue(repairableComponent != null && repairableComponent.matches(ingredient));
    }

}
