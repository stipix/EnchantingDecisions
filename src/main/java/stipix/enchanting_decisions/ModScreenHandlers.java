package stipix.enchanting_decisions;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public class ModScreenHandlers {
    public static final MenuType<CustomEnchantmentScreenHandler> CUSTOM_ENCHANTMENT_SCREEN_HANDLER =
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(EnchantingDecisions.MOD_ID, "custom_enchanting_table_block"), new MenuType<>(CustomEnchantmentScreenHandler::new, FeatureFlagSet.of()));

    public static final MenuType<CustomAnvilScreenHandler> CUSTOM_ANVIL_SCREEN_HANDLER =
            Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(EnchantingDecisions.MOD_ID, "custom_anvil_block"), new MenuType<>(CustomAnvilScreenHandler::new, FeatureFlagSet.of()));


    public static void registerScreenHandlers() {
        EnchantingDecisions.LOGGER.info("Registering Screen Handlers for " + EnchantingDecisions.MOD_ID);
    }
}
