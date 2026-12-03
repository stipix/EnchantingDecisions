package stipix.enchanting_decisions.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import stipix.enchanting_decisions.ModCriteria;

@Mixin(ChiseledBookShelfBlock.class)
public class ChiseledBookShelfBlockMixin {
    @Inject(method = "addBook", at = @At("HEAD"))
    private static void addBookMixin(Level level, BlockPos blockPos, Player player, ChiseledBookShelfBlockEntity chiseledBookShelfBlockEntity, ItemStack itemStack, int i, CallbackInfo ci){
        if(itemStack.is(Items.ENCHANTED_BOOK) && player instanceof ServerPlayer) {
            for (BlockPos searchpos : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                if (level.getBlockEntity(searchpos.offset(blockPos)) instanceof EnchantingTableBlockEntity) {
                    ModCriteria.POWER_UP_CRITERION.trigger((ServerPlayer) player);
                }
            }
        }
    }
}
