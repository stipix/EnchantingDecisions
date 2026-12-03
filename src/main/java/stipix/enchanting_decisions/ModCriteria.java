package stipix.enchanting_decisions;


import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModCriteria {
    //public static final GrindDownCriterion GRIND_DOWN_CRITERION = CriteriaTriggers.register(EnchantingDecisions.MOD_ID + ":grind_down", new GrindDownCriterion());
    //public static final PowerUpCriterion POWER_UP_CRITERION = CriteriaTriggers.register(EnchantingDecisions.MOD_ID + ":power_up", new PowerUpCriterion());

    public static final PowerUpCriterion POWER_UP_CRITERION = Registry.register(BuiltInRegistries.TRIGGER_TYPES, EnchantingDecisions.MOD_ID+":power_up", new PowerUpCriterion());
    public static final GrindDownCriterion GRIND_DOWN_CRITERION = Registry.register(BuiltInRegistries.TRIGGER_TYPES, EnchantingDecisions.MOD_ID+":grind_down", new GrindDownCriterion());
    public static void init(){}
}