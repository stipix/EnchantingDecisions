package stipix.enchanting_decisions.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import stipix.enchanting_decisions.CustomAnvilScreenHandler;

@Mixin(AnvilBlock.class)
public class AnvilBlockMixin {

    @Shadow
    @Final
    private static Component CONTAINER_TITLE = Component.translatable("container.repair");

    @Inject(method = "getMenuProvider", at = @At("HEAD"), cancellable = true)
    protected void getMenuProvider(BlockState state, Level world, BlockPos pos, CallbackInfoReturnable<MenuProvider> cir) {
        cir.setReturnValue(new SimpleMenuProvider(
                (syncId, inventory, player) -> new CustomAnvilScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)), CONTAINER_TITLE
        ));
        cir.cancel();
    }
}
