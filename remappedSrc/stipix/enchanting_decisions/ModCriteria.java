package stipix.enchanting_decisions;

import net.minecraft.advancements.CriteriaTriggers;

public class ModCriteria {
    public static final GrindDownCriterion GRIND_DOWN_CRITERION = CriteriaTriggers.register(EnchantingDecisions.MOD_ID + ":grind_down", new GrindDownCriterion());
    public static final PowerUpCriterion POWER_UP_CRITERION = CriteriaTriggers.register(EnchantingDecisions.MOD_ID + ":power_up", new PowerUpCriterion());
    public static void init(){}
}