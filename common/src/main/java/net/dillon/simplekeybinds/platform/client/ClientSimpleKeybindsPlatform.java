package net.dillon.simplekeybinds.platform.client;

import net.dillon.dillonlib.client.component.button.PlatformMenuButton;
import net.dillon.dillonlib.platform.client.ClientModPlatform;
import net.dillon.simplekeybinds.callback.MuteCallback;
import net.dillon.simplekeybinds.debug.BrightnessDebugEntry;
import net.dillon.simplekeybinds.debug.ModDebugScreenEntries;
import net.dillon.simplekeybinds.helper.ModConstants;
import net.dillon.simplekeybinds.helper.ModHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.entity.Entity;

import java.util.List;

import static net.dillon.simplekeybinds.option.OptionInstances.client;

public class ClientSimpleKeybindsPlatform extends ClientModPlatform {

    @Override
    public String modId() {
        return ModConstants.MOD_ID;
    }

    @Override
    public void registerDebugEntries(WritableRegistry<DebugScreenEntry> registry) {
        Registry.register(registry, ModDebugScreenEntries.BRIGHTNESS, new BrightnessDebugEntry());
    }

    @Override
    public List<PlatformMenuButton> menuButtons() {
        return List.of(
                PlatformMenuButton.builder(ModHelper.createMenuButton())
                        .build()
        );
    }

    @Override
    public void clientRuntimeTick(Minecraft minecraft, LocalPlayer localPlayer) {
        MuteCallback.unscroll();
        MuteCallback.allowMuting();

        if (!client().autoBrightness || Minecraft.getInstance().level == null) {
            return;
        }

        Entity entity = minecraft.getCameraEntity();
        if (entity == null) {
            return;
        }

        BlockPos feetPos = entity.blockPosition();
        int rawBrightness = minecraft.level.getChunkSource().getLightEngine().getRawBrightness(feetPos, 0);
        Minecraft.getInstance().options.gamma().set(5.0 - (rawBrightness / 15.0D) * 4.0D);
        Minecraft.getInstance().options.save();
    }
}