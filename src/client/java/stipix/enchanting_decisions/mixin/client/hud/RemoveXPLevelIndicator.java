package stipix.enchanting_decisions.mixin.client.hud;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContextualBar.class)
public interface RemoveXPLevelIndicator {

        //removes the XP level HUD indicator
        @Inject(method = "extractExperienceLevel", at = @At("HEAD"),cancellable = true)
        private static void drawExperienceLevel(GuiGraphicsExtractor guiGraphics, Font font, int i, CallbackInfo ci){
            ci.cancel();
        }
}
