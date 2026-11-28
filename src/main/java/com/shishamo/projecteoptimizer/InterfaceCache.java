package com.shishamo.projecteoptimizer;

import java.util.UUID;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Shared caches exposed by the TransmutationInterface mixin to its inner ItemHandler mixin. */
public interface InterfaceCache {
    long peOpt$generation();
    UUID peOpt$owner();
    ItemInfo[] peOpt$info();
    IKnowledgeProvider peOpt$provider();
    ServerPlayer peOpt$player();
    long peOpt$itemEmc(ItemInfo info);
    ItemStack peOpt$stack(ItemInfo info);
    int peOpt$maxCount(int slot);
    boolean peOpt$nbtFilter();
}
