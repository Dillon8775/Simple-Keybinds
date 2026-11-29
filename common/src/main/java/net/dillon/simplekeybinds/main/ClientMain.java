package net.dillon.simplekeybinds.main;

import net.blay09.mods.balm.core.BalmRegistrars;
import net.dillon.dillonlib.client.command.ReloadConfigCommand;
import net.dillon.dillonlib.core.DillonLibModConfigLibs;
import net.dillon.dillonlib.util.YaclOneConfigBridge;
import net.dillon.simplekeybinds.config.ConfigurationScreen;
import net.dillon.simplekeybinds.helper.ModConstants;
import net.dillon.simplekeybinds.option.ModClientOptions;

import static net.dillon.simplekeybinds.helper.ModHelper.initializeSuccess;

/**
 * The client entrypoint for Simple Keybinds.
 */
public class ClientMain {

    public static void cInitialize(BalmRegistrars registrars) {
        ModClientOptions.INSTANCE.load();

        ReloadConfigCommand.createReloadable(
                ModConstants.MOD_ID,
                ModClientOptions.INSTANCE
        );

        if (DillonLibModConfigLibs.isYaclLoaded()) {
            YaclOneConfigBridge.createInitialParseBridge(ModConstants.MOD_ID, ConfigurationScreen::configScreen);
        }

        initializeSuccess();
    }
}