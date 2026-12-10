package net.dillon.simplekeybinds.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.simplekeybinds.option.OptionInstances.client;

@Mixin(Hud.class)
public class HudMixin {

    /**
     * Hides all debug text if the user wants.
     */
    @Inject(method = "extractDebugOverlay", at = @At("HEAD"), cancellable = true)
    private void hideDebugOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (client().forceHideDebugText) {
            ci.cancel();
        }
    }
}