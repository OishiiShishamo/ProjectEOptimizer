package cn.leomc.teamprojecte;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider.TargetUpdateType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

public abstract class TeamKnowledgeProvider implements IKnowledgeProvider {
    private final Supplier<UUID> playerUUID = () -> UUID.randomUUID();

    @Override
    public Set<ItemInfo> getKnowledge() { return Set.of(); }

    @Override
    public IItemHandlerModifiable getInputAndLocks() { return null; }

    private void fireChangedEvent() {}

    @Override
    public void sync(ServerPlayer player) {}

    @Override
    public void syncInputAndLocks(ServerPlayer player, List<Integer> slotsChanged, TargetUpdateType updateTargets) {}

    @Override
    public void receiveInputsAndLocks(Map<Integer, ItemStack> changes) {}

    @Override
    public CompoundTag serializeNBT() { return new CompoundTag(); }

    @Override
    public void deserializeNBT(CompoundTag properties) {}
}
