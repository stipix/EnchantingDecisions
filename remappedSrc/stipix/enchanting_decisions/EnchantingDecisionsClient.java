package stipix.enchanting_decisions;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class EnchantingDecisionsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
        HandledScreens.register(ModScreenHandlers.CUSTOM_ENCHANTMENT_SCREEN_HANDLER, CustomEnchantmentScreen::new);
        HandledScreens.register(ModScreenHandlers.CUSTOM_ANVIL_SCREEN_HANDLER, CustomAnvilScreen::new);

    }
}