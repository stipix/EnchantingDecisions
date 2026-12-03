package stipix.enchanting_decisions.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import stipix.enchanting_decisions.EtableFuelLevelInterface;

@Mixin(EnchantingTableBlockEntity.class)
public abstract class EnchantingTableBlockEntityMixin extends BlockEntity implements EtableFuelLevelInterface {
    @Unique
    private int fuelLevel;

    public EnchantingTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void saveAdditional(ValueOutput view, CallbackInfo ci) {
        view.putInt("fuelLevel", fuelLevel);
    }

    @Inject(method = "loadAdditional", at= @At("TAIL"))
    private void loadAdditional(ValueInput view, CallbackInfo ci) {
        fuelLevel = view.getIntOr("fuelLevel", 0);
    }

    public int enchantingDecisions$getFuelLevel(){
        return fuelLevel;
    }
    public void enchantingDecisions$setFuelLevel(int fuelLevel){
        if(fuelLevel < 64 && fuelLevel > 0){
            this.fuelLevel = fuelLevel;
            setChanged();
        } else if(fuelLevel <= 0){
            this.fuelLevel = 0;
        }else {
            this.fuelLevel = 64;
        }
    }

}
