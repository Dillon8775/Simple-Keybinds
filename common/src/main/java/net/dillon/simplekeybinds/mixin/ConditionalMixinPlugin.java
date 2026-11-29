package net.dillon.simplekeybinds.mixin;

import net.dillon.dillonlib.mixinplugin.BasicConditionalMixinPlugin;
import net.dillon.simplekeybinds.util.SimpleKeybindsMixinPlugin;

public class ConditionalMixinPlugin extends BasicConditionalMixinPlugin {

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !(new SimpleKeybindsMixinPlugin().shouldNotApply(targetClassName, mixinClassName));
    }
}