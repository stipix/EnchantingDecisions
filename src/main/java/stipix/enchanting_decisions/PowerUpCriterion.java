package stipix.enchanting_decisions;

import com.mojang.serialization.Codec;
import java.util.Optional;

import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class PowerUpCriterion extends SimpleCriterionTrigger<PowerUpCriterion.Conditions> {
    @Override
    public Codec<PowerUpCriterion.Conditions> codec() {
        return PowerUpCriterion.Conditions.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, PowerUpCriterion.Conditions::requirementsMet);
    }

    public record Conditions(Optional<Holder<LootItemCondition>> playerPredicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static Codec<PowerUpCriterion.Conditions> CODEC = LootItemCondition.CODEC.optionalFieldOf("player")
                .xmap(PowerUpCriterion.Conditions::new, PowerUpCriterion.Conditions::player).codec();

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return playerPredicate;
        }
        public boolean requirementsMet() {
            return true; // AbstractCriterion#trigger helpfully checks the playerPredicate for us.
        }

    }
}
