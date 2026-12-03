package stipix.enchanting_decisions;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class ModDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(EnchantingAdvancementProvider::new);

    }
    public static class EnchantingAdvancementProvider extends FabricAdvancementProvider {
        protected EnchantingAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
            super(output, registryLookup);
        }

        @Override
        public void generateAdvancement(HolderLookup.Provider wrapperLookup, Consumer<AdvancementHolder> consumer) {
            AdvancementHolder rootAdvancement = Advancement.Builder.advancement()
                    .display(
                            Items.ENCHANTED_BOOK,
                            Component.literal("Enchanting Desicions"),
                            Component.literal("Advancements for Enchanting Decisions"),
                            AdvancementType.TASK,
                            false,
                            false,
                            false
                    ).addCriterion("enchanting_root", PlayerTrigger.TriggerInstance.tick())
                    .save(consumer,  Identifier.parse( EnchantingDecisions.MOD_ID +"/root"));
            AdvancementHolder grindDown = Advancement.Builder.advancement()
                    .display(
                            Items.GRINDSTONE, // The display icon
                            Component.literal("This is Mine Now"), // The title
                            Component.literal("Use a grindstone to harvest a natural enchantment"), // The description
                            AdvancementType.TASK,// TASK, CHALLENGE, or GOAL
                            true, // Show the toast when completing it
                            true, // Announce it to chat
                            false // Hide it in the advancement tab until it's achieved
                    )
                    .parent(rootAdvancement)
                    .addCriterion("grind_down", ModCriteria.GRIND_DOWN_CRITERION.createCriterion(new GrindDownCriterion.Conditions(Optional.empty())))
                    // Give the advancement an id
                    .save(consumer, Identifier.parse( EnchantingDecisions.MOD_ID + ":grind_down"));
            AdvancementHolder bookUp = Advancement.Builder.advancement()
                    .display(
                            Items.CHISELED_BOOKSHELF, // The display icon
                            Component.literal("Powered Up"), // The title
                            Component.literal("Add a new enchanted book to an enchantment table's library"), // The description
                            AdvancementType.TASK, // TASK, CHALLENGE, or GOAL
                            true, // Show the toast when completing it
                            true, // Announce it to chat
                            false // Hide it in the advancement tab until it's achieved
                    )
                    .parent(rootAdvancement)
                    .addCriterion("power_up", ModCriteria.POWER_UP_CRITERION.createCriterion(new PowerUpCriterion.Conditions(Optional.empty())))
                    // Give the advancement an id
                    .save(consumer, Identifier.parse( EnchantingDecisions.MOD_ID + ":power_up"));
        }
    }


}
