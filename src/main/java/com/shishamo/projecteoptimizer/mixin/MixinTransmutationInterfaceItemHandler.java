package com.shishamo.projecteoptimizer.mixin;

import java.math.BigInteger;
import com.shishamo.projecteoptimizer.InterfaceCache;
import com.shishamo.projecteoptimizer.TEOpt;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.proxy.IEMCProxy;
import moze_intel.projecte.emc.nbt.NBTManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Uses the outer block entity's cached player/provider/EMC data instead of re-resolving per slot. */
@Mixin(targets = "cool.furry.mc.forge.projectexpansion.block.entity.BlockEntityTransmutationInterface$ItemHandler", remap = false)
public abstract class MixinTransmutationInterfaceItemHandler {
    @Shadow public abstract boolean isItemValid(int slot, ItemStack stack);

    private InterfaceCache peOpt$cache() {
        return (InterfaceCache) TEOpt.getInherited(this, "this$0");
    }

    @Inject(method = "getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$getStackInSlot(int slot, CallbackInfoReturnable<ItemStack> cir) {
        InterfaceCache cache = peOpt$cache();
        if (cache.peOpt$player() == null || cache.peOpt$provider() == null) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemInfo[] info = cache.peOpt$info();
        if (slot <= 0 || info == null || info.length < slot) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        int maxCount = cache.peOpt$maxCount(slot - 1);
        if (maxCount <= 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack item = cache.peOpt$stack(info[slot - 1]);
        item.setCount(maxCount);
        cir.setReturnValue(item);
    }

    @Inject(method = "insertItem(ILnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$insertItem(int slot, ItemStack stack, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (slot != 0 || !isItemValid(slot, stack) || stack.isEmpty() || peOpt$cache().peOpt$player() == null) {
            cir.setReturnValue(stack);
            return;
        }
        InterfaceCache cache = peOpt$cache();
        ItemInfo info = ItemInfo.fromStack(stack);
        int count = stack.getCount();
        if (count <= 0) {
            cir.setReturnValue(stack);
            return;
        }
        ItemStack single = ItemHandlerHelper.copyStackWithSize(stack, 1);
        if (cache.peOpt$nbtFilter() && !NBTManager.getPersistentInfo(info).equals(info)) {
            cir.setReturnValue(stack);
            return;
        }
        if (simulate) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        IKnowledgeProvider provider = cache.peOpt$provider();
        if (provider == null) {
            cir.setReturnValue(stack);
            return;
        }
        BigInteger total = BigInteger.valueOf(IEMCProxy.INSTANCE.getSellValue(single)).multiply(BigInteger.valueOf(count));
        provider.setEmc(provider.getEmc().add(total));
        if (provider.addKnowledge(single)) {
            provider.syncKnowledgeChange(cache.peOpt$player(), NBTManager.getPersistentInfo(info), true);
        }
        provider.syncEmc(cache.peOpt$player());
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(method = "extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$extractItem(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        InterfaceCache cache = peOpt$cache();
        ItemInfo[] info = cache.peOpt$info();
        if (slot <= 0 || info == null || info.length < slot || cache.peOpt$player() == null) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        int maxCount = cache.peOpt$maxCount(slot - 1);
        amount = Math.min(amount, maxCount);
        if (amount <= 0) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack item = cache.peOpt$stack(info[slot - 1]);
        item.setCount(amount);
        if (simulate) {
            cir.setReturnValue(item);
            return;
        }
        IKnowledgeProvider provider = cache.peOpt$provider();
        if (provider == null) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        BigInteger cost = BigInteger.valueOf(cache.peOpt$itemEmc(info[slot - 1])).multiply(BigInteger.valueOf(amount));
        provider.setEmc(provider.getEmc().subtract(cost));
        provider.syncEmc(cache.peOpt$player());
        cir.setReturnValue(item);
    }
}
