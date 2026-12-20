package top.morenrx.limbuscombat.mixin;

import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class LCMixinPlugin implements IMixinConfigPlugin {
    private static boolean isModPresent(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".jade.")) {
            return isModPresent("jade");
        }
        if (mixinClassName.contains(".neat.")) {
            return isModPresent("neat");
        }
        if (mixinClassName.contains(".fieldguide.")) {
            return isModPresent("fieldguide");
        }
        if (mixinClassName.contains(".enhancedbossbars.")) {
            return isModPresent("enhanced_boss_bars");
        }
        if (mixinClassName.contains(".lyra.")) {
            return isModPresent("lyra");
        }
        if (mixinClassName.contains(".damageinfo.")) {
            return isModPresent("damage_info");
        }
        if (mixinClassName.contains(".emi.")) {
            return isModPresent("emi");
        }
        if (mixinClassName.contains(".catalyst.")) {
            return isModPresent("catalyst");
        }
        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
