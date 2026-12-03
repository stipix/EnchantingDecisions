package stipix.enchanting_decisions.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbEntityMixin {

    @Inject(method = "award", at = @At("HEAD"),cancellable = true)
    private static void award(ServerLevel world, Vec3 pos, int amount, CallbackInfo ci){
        ci.cancel();
    }

    @Inject(method = "awardWithDirection", at = @At("HEAD"),cancellable = true)
    private static void awardWithDirection(ServerLevel world, Vec3 pos, Vec3 velocity, int amount, CallbackInfo ci){
        ci.cancel();
    }
}
