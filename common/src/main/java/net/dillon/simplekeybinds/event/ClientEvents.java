package net.dillon.simplekeybinds.event;

import net.dillon.dillonlib.task.CommonTasks;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.task.CommonTasks.sendSystemMessage;
import static net.dillon.simplekeybinds.helper.ModConstants.MOD_INFO;
import static net.dillon.simplekeybinds.option.OptionInstances.client;

/**
 * Client events for Simple Keybinds.
 */
public class ClientEvents {

    public static void onPlayerJoin(Connection connection, LocalPlayer player) {
        if (client().forceHideDebugText) {
            sendSystemMessage(player, Component.translatable("simplekeybinds.debug_text_hidden"));
        }

        CommonTasks.sendUpdateMessage(MOD_INFO, player);
    }
}