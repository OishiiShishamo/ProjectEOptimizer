package com.shishamo.projecteoptimizer.mixin;

import java.math.BigInteger;

import com.shishamo.projecteoptimizer.PEVersion;
import com.shishamo.projecteoptimizer.TransmutationCache;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.emc.FuelMapper;
import moze_intel.projecte.emc.nbt.NBTManager;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Full replacement of the client target rebuild. The original created a stack + hover name for
 * every known item on every keystroke; here names are computed lazily and cached, sorting is
 * cached by knowledge/EMC generation, and only the visible slots create stacks.
 */
@Mixin(value = TransmutationInventory.class, remap = false)
public abstract class MixinTransmutationInventory {
    private static final int LOCK_INDEX = 8;
    private static final int FUEL_START = 12;
    private static final int PAGE_SIZE = 12;
    @Shadow private IItemHandlerModifiable inputLocks;
    @Shadow public IItemHandlerModifiable outputs;
    @Shadow public IKnowledgeProvider provider;
    @Shadow public String filter;
    @Shadow public int searchpage;

    @Shadow public abstract boolean isServer();
    @Shadow public abstract BigInteger getAvailableEmc();

    @Unique private int peOpt$eligibleCount;

    @Inject(method = "updateClientTargets", at = @At("HEAD"), cancellable = true)
    private void peOpt$updateClientTargets(CallbackInfo ci) {
        ci.cancel();
        if (isServer()) {
            return;
        }
        for (int i = 0; i < outputs.getSlots(); i++) {
            outputs.setStackInSlot(i, ItemStack.EMPTY);
        }
        peOpt$eligibleCount = 0;

        TransmutationCache.CachedList list = TransmutationCache.get(PEVersion.get(), provider);

        ItemInfo lockInfo = null;
        long cap;
        BigInteger available = getAvailableEmc();
        if (!inputLocks.getStackInSlot(LOCK_INDEX).isEmpty()) {
            lockInfo = NBTManager.getPersistentInfo(ItemInfo.fromStack(inputLocks.getStackInSlot(LOCK_INDEX)));
            long reqEmc = EMCHelper.getEmcValue(lockInfo);
            if (available.compareTo(BigInteger.valueOf(reqEmc)) < 0) {
                return;
            }
            cap = reqEmc;
        } else {
            cap = available.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) >= 0 ? Long.MAX_VALUE : available.longValue();
        }

        int desiredPage = searchpage * PAGE_SIZE;
        int skipped = 0;
        int matter = 0;
        int fuel = 0;
        int eligible = 0;

        if (lockInfo != null && provider.hasKnowledge(lockInfo)) {
            ItemStack lockStack = lockInfo.createStack();
            if (FuelMapper.isStackFuel(lockStack)) {
                outputs.setStackInSlot(FUEL_START, lockStack);
                fuel = 1;
            } else {
                outputs.setStackInSlot(0, lockStack);
                matter = 1;
            }
        }

        String needle = filter;
        boolean emptyFilter = needle.isEmpty();
        for (TransmutationCache.CachedEntry entry : list.entries) {
            if (entry.emc > cap || entry.info.equals(lockInfo)) {
                continue;
            }
            if (!emptyFilter && !peOpt$matches(entry, needle)) {
                continue;
            }
            if (skipped < desiredPage) {
                skipped++;
                continue;
            }
            eligible++;
            if (matter >= 12 && fuel >= 4) {
                continue;
            }
            ItemStack stack = entry.info.createStack();
            if (FuelMapper.isStackFuel(stack)) {
                if (fuel < 4) {
                    outputs.setStackInSlot(FUEL_START + fuel++, stack);
                }
            } else if (matter < 12) {
                outputs.setStackInSlot(matter++, stack);
            }
        }
        peOpt$eligibleCount = eligible;
    }

    @Inject(method = "getKnowledgeSize", at = @At("HEAD"), cancellable = true)
    private void peOpt$getKnowledgeSize(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(peOpt$eligibleCount);
    }

    private static boolean peOpt$matches(TransmutationCache.CachedEntry entry, String needle) {
        return TransmutationCache.matches(entry, needle);
    }
}
