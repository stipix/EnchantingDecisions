package stipix.enchanting_decisions.mixin.client.hud;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Hud.class)
public abstract class InGameHudMixin
{




    @Shadow
    private Pair<Hud.ContextualInfo, ContextualBar> contextualInfoBar;

    @ModifyVariable(method = "extractPlayerHealth", at = @At("STORE"), name = "yLineBase")
    private int modify_y_level(int yLineBase){
        if (contextualInfoBar.getFirst() != Hud.ContextualInfo.EXPERIENCE &&
                contextualInfoBar.getFirst() != Hud.ContextualInfo.EMPTY){
            return yLineBase;//if there is a real bar there, dont change it
        }else {
            return yLineBase + 7;//move all the displays down by seve to account for the none bar
        }

    }

    @ModifyVariable(method = "extractVehicleHealth", at = @At("STORE"), name = "yLine1")
    private int modify_horse_y_level(int yLine1){
        if (contextualInfoBar.getFirst() != Hud.ContextualInfo.EXPERIENCE &&
                contextualInfoBar.getFirst() != Hud.ContextualInfo.EMPTY){
            return yLine1;//if there is a real bar there, dont change it
        }else {
            return yLine1 + 7;//move all the displays down by seve to account for the none bar
        }
    }

}