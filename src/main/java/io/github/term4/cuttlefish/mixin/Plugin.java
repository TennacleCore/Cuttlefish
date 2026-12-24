package io.github.term4.cuttlefish.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Hooks into another mod apply only with that mod installed. */
public final class Plugin implements IMixinConfigPlugin {

    private static final Map<String, String> NEEDS = Map.of(
            "io.github.term4.cuttlefish.mixin.hud.VanillaHudBarsMixin", "vanillahud");

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        String mod = NEEDS.get(mixin);
        return mod == null || FabricLoader.getInstance().isModLoaded(mod);
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
