package stipix.enchanting_decisions.mixin;

import stipix.enchanting_decisions.CustomGrindstoneScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneBlock.class)
public class GrindstoneBlockMixin {

    @Shadow
    @Final
    private static final Component CONTAINER_TITLE = Component.translatable("enchanting-decisions.grindstone_title");

    @Inject(method = "getMenuProvider", at = @At("HEAD"), cancellable = true)
    protected void getMenuProvider(BlockState state, Level world, BlockPos pos, CallbackInfoReturnable<MenuProvider> cir) {
        cir.setReturnValue(new SimpleMenuProvider(
                (syncId, inventory, player) -> new CustomGrindstoneScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)), CONTAINER_TITLE
        ));
    }

}
