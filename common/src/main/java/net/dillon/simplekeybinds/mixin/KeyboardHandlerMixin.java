package net.dillon.simplekeybinds.mixin;

import net.dillon.simplekeybinds.keybind.ModKeyMappings;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.dillon.dillonlib.task.ClientTasks.executeIfClientPlayer;
import static net.dillon.simplekeybinds.option.OptionInstances.client;
import static net.dillon.simplekeybinds.option.OptionInstances.updateClient;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    /**
     * Force-hides all debug text on the screen.
     */
    @Inject(method = "handleDebugKeys", at = @At("TAIL"), cancellable = true)
    private void forceHideDebugText(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModKeyMappings.FORCE_HIDE_DEBUG_TEXT.isActiveAndMatchesKey(event)) {
            updateClient(client -> client.forceHideDebugText = !client.forceHideDebugText);
            executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(
                    client().forceHideDebugText
                            ? Component.translatable("simplekeybinds.hid_debug_text")
                            : Component.translatable("simplekeybinds.show_debug_text")
            ));
            cir.setReturnValue(true);
        }
    }
}