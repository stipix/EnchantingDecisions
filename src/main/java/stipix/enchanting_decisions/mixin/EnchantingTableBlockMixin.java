
package stipix.enchanting_decisions.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import stipix.enchanting_decisions.CustomEnchantmentScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantingTableBlock.class)
public abstract class EnchantingTableBlockMixin {

    @Inject(method = "getMenuProvider",
            at = @At(value = "RETURN", ordinal = 0),
            cancellable = true
    )
    public void getMenuProvider(BlockState state, Level world, BlockPos pos, CallbackInfoReturnable<MenuProvider> cir, @Local Component text){

        //Return custom factory
        MenuProvider retrunFactory = null;
        retrunFactory = new SimpleMenuProvider((syncId, inventory, player) -> {
            return new CustomEnchantmentScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos));
        }, text);

        cir.setReturnValue(retrunFactory);
    }

    @Inject(method = "isValidBookShelf",
            at = @At(value = "RETURN", target = "Lnet/minecraft/world/level/block/EnchantingTableBlock;isValidBookShelf(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Z"),
            cancellable = true)
    private static void isValidBookShelf(Level world, BlockPos tablePos, BlockPos providerOffset, CallbackInfoReturnable<Boolean> cir){
        if(world.getBlockState(tablePos.offset(providerOffset)).is(Blocks.CHISELED_BOOKSHELF)
                && world.getBlockState(tablePos.offset(providerOffset.getX() / 2, providerOffset.getY(), providerOffset.getZ() / 2))
                .is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER)){
            //get the bookshelf inventory
            BlockEntity inventory = world.getBlockEntity(tablePos.offset(providerOffset));
            if(inventory instanceof ChiseledBookShelfBlockEntity) {
                NonNullList<ItemStack> books = ((ChiseledBookShelfBlockEntity) inventory).getItems();
                for(ItemStack book : books){
                    if(book.getItem() == Items.BOOK || book.getItem() == Items.ENCHANTED_BOOK){
                        cir.setReturnValue(true);
                    }
                }
                cir.setReturnValue(false);
            }
        }
        cir.setReturnValue(false);
    }
}
