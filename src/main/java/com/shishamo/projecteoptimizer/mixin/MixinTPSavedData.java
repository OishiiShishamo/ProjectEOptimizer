package com.shishamo.projecteoptimizer.mixin;

import java.util.Map;
import java.util.UUID;
import com.shishamo.projecteoptimizer.TEOpt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cn.leomc.teamprojecte.TPSavedData", remap = false)
public abstract class MixinTPSavedData {
    /** Teams shared before this mod used NotSharing; convert them once into team-wide data. */
    @Inject(method = "<init>(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), remap = false)
    private void peOpt$migrate(CompoundTag tag, CallbackInfo ci) {
        Map<UUID, Object> teams = (Map<UUID, Object>) TEOpt.get(this, "teams");
        for (Object team : teams.values()) {
            Object knowledge = TEOpt.get(team, "knowledge");
            if (TEOpt.isNotSharing(knowledge)) {
                TEOpt.set(team, "knowledge", TEOpt.convert(knowledge));
            }
            Object emc = TEOpt.get(team, "emc");
            if (TEOpt.isNotSharing(emc)) {
                TEOpt.set(team, "emc", TEOpt.convert(emc));
            }
        }
        ((SavedData) (Object) this).setDirty();
    }
}
