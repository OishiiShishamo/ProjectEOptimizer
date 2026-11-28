package com.shishamo.projecteoptimizer.mixin;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import com.shishamo.projecteoptimizer.InterfaceCache;
import com.shishamo.projecteoptimizer.PEVersion;
import com.shishamo.projecteoptimizer.TEOpt;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caches the knowledge snapshot, owner resolution and per-item EMC/stack data. */
@Mixin(targets = "cool.furry.mc.forge.projectexpansion.block.entity.BlockEntityTransmutationInterface", remap = false)
public abstract class MixinBlockEntityTransmutationInterface implements InterfaceCache {
    @Shadow private ItemInfo[] info;

    @Unique private long peOpt$gen = -1;
    @Unique private UUID peOpt$ownerId;
    @Unique private Set<ItemInfo> peOpt$lastSet;
    @Unique private IKnowledgeProvider peOpt$providerRef;
    @Unique private ServerPlayer peOpt$playerRef;
    @Unique private final Map<ItemInfo, Long> peOpt$emc = new HashMap<>();
    @Unique private final Map<ItemInfo, ItemStack> peOpt$prototypes = new HashMap<>();

    @Override public long peOpt$generation() { return peOpt$gen; }
    @Override public UUID peOpt$owner() { return peOpt$ownerId; }
    @Override public ItemInfo[] peOpt$info() { return info; }
    @Override public boolean peOpt$nbtFilter() { return TEOpt.invokeInheritedBoolean(this, "getFilterStatus"); }

    @Override
    public IKnowledgeProvider peOpt$provider() {
        if (peOpt$providerRef == null && peOpt$ownerId != null) {
            peOpt$providerRef = TEOpt.knowledgeProvider(peOpt$ownerId);
        }
        return peOpt$providerRef;
    }

    @Override
    public ServerPlayer peOpt$player() {
        if (peOpt$playerRef == null && peOpt$ownerId != null) {
            peOpt$playerRef = TEOpt.player(peOpt$ownerId);
        }
        return peOpt$playerRef;
    }

    @Override
    public long peOpt$itemEmc(ItemInfo item) {
        return peOpt$emc.computeIfAbsent(item, key -> IEMCProxy.INSTANCE.getValue(key));
    }

    @Override
    public ItemStack peOpt$stack(ItemInfo item) {
        return peOpt$prototypes.computeIfAbsent(item, ItemInfo::createStack).copy();
    }

    @Override
    public int peOpt$maxCount(int slot) {
        IKnowledgeProvider provider = peOpt$provider();
        if (provider == null || info == null || slot < 0 || slot >= info.length) return 0;
        BigInteger available = provider.getEmc();
        if (available.signum() <= 0) return 0;
        long itemEmc = peOpt$itemEmc(info[slot]);
        if (itemEmc <= 0) return 0;
        return available.divide(BigInteger.valueOf(itemEmc))
                .min(BigInteger.valueOf(Math.max(1, TEOpt.interfaceItemCount()))).intValue();
    }

    // Explicit descriptor: the class also has a static tickServer(..., BlockEntity) overload.
    @Inject(method = "tickServer(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lcool/furry/mc/forge/projectexpansion/block/entity/BlockEntityTransmutationInterface;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$tickServer(CallbackInfo ci) {
        UUID owner = (UUID) TEOpt.getInherited(this, "owner");
        long generation = PEVersion.get();
        if (!Objects.equals(owner, peOpt$ownerId)) {
            peOpt$ownerId = owner;
            peOpt$gen = generation;
            info = null;
            peOpt$lastSet = null;
            peOpt$providerRef = null;
            peOpt$playerRef = null;
            peOpt$emc.clear();
            peOpt$prototypes.clear();
        } else if (peOpt$gen != generation) {
            peOpt$gen = generation;
            peOpt$emc.clear();
            peOpt$prototypes.clear();
        }
        ci.cancel();
    }

    @Inject(method = "fetchKnowledge()[Lmoze_intel/projecte/api/ItemInfo;", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$fetchKnowledge(CallbackInfoReturnable<ItemInfo[]> cir) {
        IKnowledgeProvider provider = peOpt$provider();
        if (provider == null) {
            cir.setReturnValue(new ItemInfo[0]);
            return;
        }
        Set<ItemInfo> knowledge = provider.getKnowledge();
        if (info != null && knowledge == peOpt$lastSet) {
            cir.setReturnValue(info);
            return;
        }
        info = knowledge.toArray(new ItemInfo[0]);
        peOpt$lastSet = knowledge;
        cir.setReturnValue(info);
    }

    @Inject(method = "getMaxCount(I)I", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$getMaxCount(int slot, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(peOpt$maxCount(slot));
    }
}
