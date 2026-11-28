package com.shishamo.projecteoptimizer.mixin;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.shishamo.projecteoptimizer.PEVersion;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.emc.EMCMappingHandler;
import moze_intel.projecte.impl.capability.KnowledgeImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * getKnowledge() rebuilt a 100k+ HashSet on every call from the EMC mapping table.
 * Cache the immutable union per provider until a knowledge/EMC mutation bumps the generation.
 */
@Mixin(value = KnowledgeImpl.DefaultImpl.class, remap = false)
public abstract class MixinKnowledgeImpl {

    @Shadow private boolean fullKnowledge;
    @Shadow private Set<ItemInfo> knowledge;

    @Unique private long peOpt$gen = -1;
    @Unique private Set<ItemInfo> peOpt$cached;

    @Inject(method = {"clearKnowledge", "setFullKnowledge", "deserializeNBT"}, at = @At("TAIL"))
    private void peOpt$bumpVoid(CallbackInfo ci) {
        PEVersion.bump();
    }

    @Inject(method = {"addKnowledge", "removeKnowledge", "pruneStaleKnowledge"}, at = @At("TAIL"))
    private void peOpt$bumpBool(CallbackInfoReturnable<Boolean> ci) {
        PEVersion.bump();
    }

    @Inject(method = "getKnowledge", at = @At("HEAD"), cancellable = true)
    private void peOpt$getKnowledge(CallbackInfoReturnable<Set<ItemInfo>> cir) {
        if (!fullKnowledge) {
            return;
        }
        long gen = PEVersion.get();
        if (peOpt$cached != null && peOpt$gen == gen) {
            cir.setReturnValue(peOpt$cached);
            return;
        }
        Set<ItemInfo> all = new HashSet<>(EMCMappingHandler.getMappedItems());
        all.addAll(knowledge);
        peOpt$cached = Collections.unmodifiableSet(all);
        peOpt$gen = gen;
        cir.setReturnValue(peOpt$cached);
    }
}
