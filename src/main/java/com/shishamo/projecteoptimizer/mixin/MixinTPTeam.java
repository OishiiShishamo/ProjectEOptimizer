package com.shishamo.projecteoptimizer.mixin;

import com.shishamo.projecteoptimizer.PEVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cn.leomc.teamprojecte.TPTeam", remap = false)
public abstract class MixinTPTeam {
    @Inject(method = "markDirty", at = @At("HEAD"), remap = false)
    private void peOpt$markDirty(CallbackInfo ci) {
        PEVersion.bump();
    }
}
