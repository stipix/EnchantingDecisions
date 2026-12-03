package stipix.enchanting_decisions.enchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import stipix.enchanting_decisions.EnchantingDecisions;


public class EnchantmentRegistry {
    public static final ResourceKey<Enchantment> CLOUD_HOPPER = of("enchantment.enchanting-decisions.cloud_hopper");
    //public static MapCodec<LightningEnchantmentEffect> LIGHTNING_EFFECT = register("lightning_effect", LightningEnchantmentEffect.CODEC);
    public static final ResourceKey<Enchantment> WRATH = of("wrath");


    private static ResourceKey<Enchantment> of(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(EnchantingDecisions.MOD_ID, path);
        return ResourceKey.create(Registries.ENCHANTMENT, id);
    }

    //private static <T extends EnchantmentEntityEffect> MapCodec<T> register(String id, MapCodec<T> codec) {
    //    return Registry.register(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, Identifier.of(ExampleMod.MOD_ID, id), codec);
    //}

    public static void registerModEnchantments() {
        EnchantingDecisions.LOGGER.info("Registering EnchantmentEffects for" + EnchantingDecisions.MOD_ID);
    }

}
