package stipix.enchanting_decisions;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantabilityCost(ResourceKey<Enchantment> enchantment, int[] levelValues) {

}
