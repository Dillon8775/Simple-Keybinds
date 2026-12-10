package net.dillon.simplekeybinds.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.kuma.api.*;
import net.dillon.dillonlib.core.DillonLibModReferences;
import net.dillon.simplekeybinds.callback.MuteCallback;
import net.dillon.simplekeybinds.helper.ModHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Unique;

import static net.dillon.simplekeybinds.helper.ModHelper.*;
import static net.dillon.simplekeybinds.option.OptionInstances.client;
import static net.dillon.simplekeybinds.option.OptionInstances.updateClient;

/**
 * All Simple Keybinds.
 */
public class ModKeyMappings {
    public static final KeyMapping.Category DEFAULT_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("simplekeybinds", "simplekeybinds"));
    private static final KeyMapping.Category SCROLLING_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("simplekeybinds", "simplekeybinds.scroll"));

    private static final ManagedKeyMapping MUTE_GAME = Kuma.createKeyMapping(simpleKeybindsIdentifier("mute"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_M, KeyModifiers.of(KeyModifier.ALT)))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                MuteCallback.resetMuteCooldown();
                Options options = Minecraft.getInstance().options;

                if (!muted) {
                    mute(options);
                } else {
                    unmute(options);
                }

                LocalPlayer player = Minecraft.getInstance().player;
                if (!scrolling && player != null) {
                    sendClientMessage(player, muted
                            ? Component.translatable("simplekeybinds.muted").withStyle(ChatFormatting.RED)
                            : Component.translatable("simplekeybinds.unmuted").withStyle(ChatFormatting.GREEN));
                }

                Minecraft.getInstance().options.save();
                return true;
            })
            .build();

    private static final ManagedKeyMapping CLEAR_CHAT = Kuma.createKeyMapping(simpleKeybindsIdentifier("clear_chat"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                getChatHud().clearMessages(false);
                return true;
            })
            .build();

    private static final ManagedKeyMapping PAUSE_WITHOUT_MENU = Kuma.createKeyMapping(simpleKeybindsIdentifier("pause_without_menu"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                Minecraft.getInstance().gui.setScreen(new PauseScreen(false));
                return true;
            })
            .build();

    private static final ManagedKeyMapping RELOAD_CHUNKS = Kuma.createKeyMapping(simpleKeybindsIdentifier("reload_chunks"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                Minecraft.getInstance().levelExtractor.allChanged();
                getChatHud().addClientSystemMessage(message("debug.reload_chunks.message"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping RESET_BRIGHTNESS = Kuma.createKeyMapping(simpleKeybindsIdentifier("reset_brightness"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_V, KeyModifiers.of(KeyModifier.ALT)))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                if (autoBrightness()) {
                    return false;
                }
                Minecraft.getInstance().options.gamma().set(1.0D);
                getChatHud().addClientSystemMessage(message("simplekeybinds.reset_brightness"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping SHOW_ADVANCED_TOOLTIPS = Kuma.createKeyMapping(simpleKeybindsIdentifier("show_advanced_tooltips"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                Minecraft.getInstance().options.advancedItemTooltips = !Minecraft.getInstance().options.advancedItemTooltips;
                getChatHud().addClientSystemMessage(message(Minecraft.getInstance().options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping TOGGLE_CHUNK_BOUNDARIES = Kuma.createKeyMapping(simpleKeybindsIdentifier("toggle_chunk_boundaries"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_B, KeyModifiers.of(KeyModifier.ALT)))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                boolean bl = Minecraft.getInstance().debugEntries.toggleStatus(DebugScreenEntries.CHUNK_BORDERS);
                getChatHud().addClientSystemMessage(message(bl ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping TOGGLE_FOG = Kuma.createKeyMapping(simpleKeybindsIdentifier("toggle_fog"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_F, KeyModifiers.of(KeyModifier.ALT)))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                if (DillonLibModReferences.isModLoaded(DillonLibModReferences.QUALITY_OF_QUESO)) {
                    getChatHud().addClientSystemMessage(message("simplekeybinds.fog.disabled"));
                    return false;
                }
                updateClient(client -> client.fog = !client.fog);
                Minecraft.getInstance().levelExtractor.allChanged();
                getChatHud().addClientSystemMessage(message(client().fog ? "simplekeybinds.fog.on" : "simplekeybinds.fog.off"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping TOGGLE_FULLBRIGHT = Kuma.createKeyMapping(simpleKeybindsIdentifier("toggle_fullbright"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_V))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                if (autoBrightness() || RESET_BRIGHTNESS.areModifiersActive()) {
                    return false;
                }
                double currentBrightness = Minecraft.getInstance().options.gamma().get();
                if (!ModHelper.fullBright) {
                    ModHelper.previousBrightness = currentBrightness;
                    if (currentBrightness >= 8.0D) {
                        ModHelper.previousBrightness = 1.0D;
                    }
                }
                ModHelper.fullBright = !ModHelper.fullBright;
                Minecraft.getInstance().options.gamma().set(ModHelper.fullBright ? ModHelper.maxBrightness : ModHelper.previousBrightness);
                getChatHud().addClientSystemMessage(message(ModHelper.fullBright ? "simplekeybinds.fullbright.on" : "simplekeybinds.fullbright.off"));
                return true;
            })
            .build();

    private static final ManagedKeyMapping TOGGLE_HITBOXES = Kuma.createKeyMapping(simpleKeybindsIdentifier("toggle_hitboxes"))
            .overrideCategory(DEFAULT_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_X))
            .withContext(KeyConflictContext.WORLD)
            .handleWorldInput(handler -> {
                boolean bl = Minecraft.getInstance().debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
                getChatHud().addClientSystemMessage(message(bl ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off"));
                return true;
            })
            .build();

    public static final ManagedKeyMapping MASTER_VOLUME = Kuma.createKeyMapping(simpleKeybindsIdentifier("master_volume"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_M))
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping RENDER_DISTANCE = Kuma.createKeyMapping(simpleKeybindsIdentifier("render_distance"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_R))
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping ENTITY_DISTANCE = Kuma.createKeyMapping(simpleKeybindsIdentifier("entity_distance"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping BRIGHTNESS = Kuma.createKeyMapping(simpleKeybindsIdentifier("brightness"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_B))
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping FOV = Kuma.createKeyMapping(simpleKeybindsIdentifier("fov"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping DEBUG_GUI_SCALE = Kuma.createKeyMapping(simpleKeybindsIdentifier("debug_gui_scale"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping GUI_SCALE = Kuma.createKeyMapping(simpleKeybindsIdentifier("gui_scale"))
            .overrideCategory(SCROLLING_CATEGORY)
            .withDefault(InputBinding.key(InputConstants.KEY_G))
            .withContext(KeyConflictContext.WORLD)
            .build();

    public static final ManagedKeyMapping FORCE_HIDE_DEBUG_TEXT = Kuma.createKeyMapping(simpleKeybindsIdentifier("force_hide_debug_text"))
            .overrideCategory(KeyMapping.Category.DEBUG)
            .withDefault(InputBinding.key(InputConstants.KEY_GRAVE))
            .withContext(KeyConflictContext.UNIVERSAL)
            .build();

    /**
     * @return if auto brightness is enabled, and sends a message to the player.
     */
    public static boolean autoBrightness() {
        if (client().autoBrightness) {
            getChatHud().addClientSystemMessage(Component.translatable("simplekeybinds.cannot_change_brightness").withStyle(ChatFormatting.RED));
            return true;
        }
        return false;
    }

    /**
     * Sends a message to the player and saves the Minecraft options.
     */
    private static Component message(String key, Object... args) {
        Minecraft.getInstance().options.save();
        return Component.translatable(key, args);
    }

    /**
     * @return the current chat.
     */
    @Unique
    private static ChatComponent getChatHud() {
        return Minecraft.getInstance().gui.hud.getChat();
    }

    /**
     * Initializes all Simple Keybinds.
     */
    public static void initKeybinds() {
    }
}