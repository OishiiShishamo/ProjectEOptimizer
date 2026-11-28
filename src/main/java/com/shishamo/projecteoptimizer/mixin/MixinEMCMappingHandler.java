package com.shishamo.projecteoptimizer.mixin;

import com.shishamo.projecteoptimizer.PEVersion;
import moze_intel.projecte.emc.EMCMappingHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EMC values changing invalidates every sorted/filtered knowledge cache. */
@Mixin(value = EMCMappingHandler.class, remap = false)
public abstract class MixinEMCMappingHandler {
    @Inject(method = {"map", "fromPacket", "clearEmcMap"}, at = @At("TAIL"))
    private static void peOpt$onEmcChanged(CallbackInfo ci) {
        PEVersion.bump();
    }
}
