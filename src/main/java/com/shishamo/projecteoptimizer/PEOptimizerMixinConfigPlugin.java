package com.shishamo.projecteoptimizer;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class PEOptimizerMixinConfigPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // Mixin config plugins run before ModList.get() is safe; use the loading mod list instead.
        if (mixinClassName.endsWith("MixinBlockEntityTransmutationInterface")) {
            return FMLLoader.getLoadingModList().getModFileById("projectexpansion") != null;
        }
        if (mixinClassName.endsWith("MixinTeamKnowledgeProvider")
                || mixinClassName.endsWith("MixinTPTeam")
                || mixinClassName.endsWith("MixinTPSavedData")
                || mixinClassName.endsWith("MixinKnowledgeData")) {
            return FMLLoader.getLoadingModList().getModFileById("teamprojecte") != null;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
