package stipix.enchanting_decisions.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(method = "enchantItem(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private static void enchantItem(
            RandomSource random,
            ItemStack stack,
            int level,
            Stream<Holder<Enchantment>> possibleEnchantments,
            CallbackInfoReturnable<List<EnchantmentInstance>> cir)
    {
//        if(stack.is(Items.ENCHANTED_BOOK) || stack.is(Items.BOOK)) {
//            list.replaceAll(enchantmentLevelEntry -> new EnchantmentInstance(enchantmentLevelEntry.enchantment(), 1));
//        }
        List<Component> lines = new java.util.ArrayList<>(Objects.requireNonNull(stack.getComponents().get(DataComponents.LORE)).lines());
        lines.add(Component.translatable("enchanting-decisions.natural_enchantment1"));
        lines.add(Component.translatable("enchanting-decisions.natural_enchantment2"));
        ItemLore newLore = new ItemLore(lines);
        stack.set(DataComponents.LORE, newLore);

    }
}
