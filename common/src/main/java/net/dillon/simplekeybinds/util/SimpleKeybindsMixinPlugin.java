package net.dillon.simplekeybinds.util;

import net.dillon.dillonlib.core.DillonLibModReferences;
import net.dillon.dillonlib.mixinplugin.MixinPluginUtil;
import net.dillon.dillonlib.mixinplugin.PredicateEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SimpleKeybindsMixinPlugin extends MixinPluginUtil {

    @Override
    public Logger logger() {
        return LoggerFactory.getLogger("SimpleKeybinds/Mixin");
    }

    @Override
    public String mixinDirectory() {
        return "net.dillon.simplekeybinds.mixin.";
    }

    @Override
    public List<PredicateEntry> entries() {
        return List.of(
                PredicateEntry.ofInfo(
                        PredicateEntry.fabricAndNeoForge("%sFogRendererMixin"),
                        DillonLibModReferences.isModLoaded(DillonLibModReferences.QUALITY_OF_QUESO),
                        "Quality of Queso is loaded, which adds versatile fog support"
                )
        );
    }
}