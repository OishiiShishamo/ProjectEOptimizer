package com.shishamo.projecteoptimizer;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import moze_intel.projecte.api.ItemInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.items.ItemStackHandler;

/** One shared EMC/Knowledge view per team, keyed by team UUID. */
public final class TeamVirtualState {
    private static final Map<UUID, TeamVirtualState> STATES = new ConcurrentHashMap<>();

    public final ItemStackHandler inputLocks = new ItemStackHandler(9);
    private CompoundTag cachedTag;
    private long tagGeneration = -1;
    private int tagLockHash = -1;
    private Set<ItemInfo> cachedKnowledge;
    private long knowledgeGeneration = -1;

    private TeamVirtualState() {}

    public static TeamVirtualState get(UUID teamId) {
        return STATES.computeIfAbsent(teamId, id -> new TeamVirtualState());
    }

    public CompoundTag clientTag(long generation) {
        int hash = inputLocks.serializeNBT().hashCode();
        if (cachedTag != null && tagGeneration == generation && tagLockHash == hash) {
            return cachedTag.copy();
        }
        return null;
    }

    public void cacheTag(CompoundTag tag, long generation) {
        cachedTag = tag.copy();
        tagGeneration = generation;
        tagLockHash = inputLocks.serializeNBT().hashCode();
    }

    public Set<ItemInfo> knowledge(long generation) {
        return knowledgeGeneration == generation ? cachedKnowledge : null;
    }

    public void cacheKnowledge(Set<ItemInfo> knowledge, long generation) {
        cachedKnowledge = knowledge;
        knowledgeGeneration = generation;
    }

    public void invalidateTag() {
        cachedTag = null;
        tagGeneration = -1;
        tagLockHash = -1;
    }
}
