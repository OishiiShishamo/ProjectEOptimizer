package com.shishamo.projecteoptimizer.mixin;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import moze_intel.projecte.api.ItemInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = { "cn.leomc.teamprojecte.KnowledgeData$Sharing", "cn.leomc.teamprojecte.KnowledgeData$NotSharing" }, remap = false)
public abstract class MixinKnowledgeData {
    /** Set.copyOf() copied every element on each read; an unmodifiable view is enough. */
    @Inject(method = "getKnowledge", at = @At("TAIL"), cancellable = true, remap = false)
    private void peOpt$getKnowledge(UUID player, CallbackInfoReturnable<Set<ItemInfo>> cir) {
        if (cir.getReturnValue() != null) {
            cir.setReturnValue(Collections.unmodifiableSet(cir.getReturnValue()));
        }
    }
}
