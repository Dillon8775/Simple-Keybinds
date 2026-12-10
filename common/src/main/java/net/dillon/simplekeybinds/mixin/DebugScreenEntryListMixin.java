package net.dillon.simplekeybinds.mixin;

import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.executeIfClientPlayer;
import static net.dillon.simplekeybinds.option.OptionInstances.client;

@Mixin(DebugScreenEntryList.class)
public class DebugScreenEntryListMixin {
    @Shadow
    private boolean isOverlayVisible;

    /**
     * Warns the player that all debug text is hidden once toggled.
     */
    @Inject(method = "toggleDebugOverlay", at = @At("TAIL"))
    private void warnPlayerHidden(CallbackInfo ci) {
        if (!client().forceHideDebugText || !this.isOverlayVisible) {
            return;
        }

        executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(Component.translatable("simplekeybinds.debug_text_hidden")));
    }
}