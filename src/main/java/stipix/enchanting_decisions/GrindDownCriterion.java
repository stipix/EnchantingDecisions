package stipix.enchanting_decisions;

import com.mojang.serialization.Codec;
import java.util.Optional;

import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class GrindDownCriterion extends SimpleCriterionTrigger<GrindDownCriterion.Conditions> {

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, Conditions::requirementsMet);
    }

    public record Conditions(Optional<Holder<LootItemCondition>> playerPredicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static Codec<GrindDownCriterion.Conditions> CODEC = LootItemCondition.CODEC.optionalFieldOf("player")
                .xmap(Conditions::new, Conditions::player).codec();

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return playerPredicate;
        }
        public boolean requirementsMet() {
            return true; // AbstractCriterion#trigger helpfully checks the playerPredicate for us.
        }

    }
}
