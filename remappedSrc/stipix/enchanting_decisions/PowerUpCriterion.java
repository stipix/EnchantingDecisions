package stipix.enchanting_decisions;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

public class PowerUpCriterion extends SimpleCriterionTrigger<PowerUpCriterion.Conditions> {
    @Override
    public Codec<PowerUpCriterion.Conditions> codec() {
        return PowerUpCriterion.Conditions.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, PowerUpCriterion.Conditions::requirementsMet);
    }

    public record Conditions(Optional<ContextAwarePredicate> playerPredicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static Codec<PowerUpCriterion.Conditions> CODEC = ContextAwarePredicate.CODEC.optionalFieldOf("player")
                .xmap(PowerUpCriterion.Conditions::new, PowerUpCriterion.Conditions::player).codec();

        @Override
        public Optional<ContextAwarePredicate> player() {
            return playerPredicate;
        }
        public boolean requirementsMet() {
            return true; // AbstractCriterion#trigger helpfully checks the playerPredicate for us.
        }

    }
}
