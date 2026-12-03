package stipix.enchanting_decisions;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;


public class ModComponents {
    public static final DataComponentType<Boolean> PLAYER_ENCHANTED = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(EnchantingDecisions.MOD_ID, "player_enchanted"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).build()
    );

    protected static void onInitialize(){
        EnchantingDecisions.LOGGER.info("Registering {} Components", EnchantingDecisions.MOD_ID);
    }
}
