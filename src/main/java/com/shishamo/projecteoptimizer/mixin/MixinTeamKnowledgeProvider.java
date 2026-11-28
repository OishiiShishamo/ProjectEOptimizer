package com.shishamo.projecteoptimizer.mixin;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import com.shishamo.projecteoptimizer.PEVersion;
import com.shishamo.projecteoptimizer.TEOpt;
import com.shishamo.projecteoptimizer.TeamVirtualState;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider.TargetUpdateType;
import moze_intel.projecte.api.event.PlayerKnowledgeChangeEvent;
import moze_intel.projecte.emc.EMCMappingHandler;
import moze_intel.projecte.network.PacketHandler;
import moze_intel.projecte.network.packets.to_client.knowledge.KnowledgeSyncInputsAndLocksPKT;
import moze_intel.projecte.network.packets.to_client.knowledge.KnowledgeSyncPKT;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the team the single EMC/Knowledge holder; members only proxied through it. */
@Mixin(targets = "cn.leomc.teamprojecte.TeamKnowledgeProvider", remap = false)
public abstract class MixinTeamKnowledgeProvider {
    @Shadow private Supplier<UUID> playerUUID;

    private UUID peOpt$teamId() {
        return TEOpt.teamId(TEOpt.team(playerUUID.get()));
    }

    private boolean peOpt$shared(Object team) {
        return TEOpt.sharing(team, "isSharingEMC") || TEOpt.sharing(team, "isSharingKnowledge");
    }

    private void peOpt$sendTag(ServerPlayer target, Object team, UUID player, TeamVirtualState state, long generation) {
        CompoundTag tag = state.clientTag(generation);
        if (tag == null) {
            tag = TEOpt.serializeForClient(team, player, state.inputLocks);
            state.cacheTag(tag, generation);
            tag = tag.copy();
        }
        PacketHandler.sendTo(new KnowledgeSyncPKT(tag), target);
    }

    @Inject(method = "getKnowledge", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$getKnowledge(CallbackInfoReturnable<Set<ItemInfo>> cir) {
        UUID player = playerUUID.get();
        Object team = TEOpt.team(player);
        TeamVirtualState state = TeamVirtualState.get(TEOpt.teamId(team));
        long generation = PEVersion.get();
        Set<ItemInfo> cached = state.knowledge(generation);
        if (cached != null) {
            cir.setReturnValue(cached);
            return;
        }
        if (!TEOpt.hasFullKnowledge(team, player)) {
            return;
        }
        Set<ItemInfo> all = EMCMappingHandler.getMappedItems();
        all.addAll(TEOpt.knowledge(team, player));
        cached = Collections.unmodifiableSet(all);
        state.cacheKnowledge(cached, generation);
        cir.setReturnValue(cached);
    }

    @Inject(method = "getInputAndLocks", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$getInputAndLocks(CallbackInfoReturnable<IItemHandlerModifiable> cir) {
        cir.setReturnValue(TeamVirtualState.get(peOpt$teamId()).inputLocks);
    }

    @Inject(method = "fireChangedEvent", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$fireChangedEvent(CallbackInfo ci) {
        Object team = TEOpt.team(playerUUID.get());
        MinecraftForge.EVENT_BUS.post(new PlayerKnowledgeChangeEvent(TEOpt.owner(team)));
        ci.cancel();
    }

    @Inject(method = "sync", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$sync(ServerPlayer player, CallbackInfo ci) {
        UUID id = playerUUID.get();
        Object team = TEOpt.team(id);
        TeamVirtualState state = TeamVirtualState.get(TEOpt.teamId(team));
        long generation = PEVersion.get();
        if (peOpt$shared(team)) {
            for (ServerPlayer member : TEOpt.onlineMembers(id)) {
                peOpt$sendTag(member, team, id, state, generation);
            }
        } else {
            peOpt$sendTag(player, team, id, state, generation);
        }
        ci.cancel();
    }

    @Inject(method = "syncInputAndLocks", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$syncInputAndLocks(ServerPlayer player, List<Integer> slotsChanged, TargetUpdateType updateTargets, CallbackInfo ci) {
        ci.cancel();
        if (slotsChanged.isEmpty()) {
            return;
        }
        UUID id = playerUUID.get();
        Object team = TEOpt.team(id);
        TeamVirtualState state = TeamVirtualState.get(TEOpt.teamId(team));
        Map<Integer, ItemStack> changes = new HashMap<>();
        int slots = state.inputLocks.getSlots();
        for (int slot : slotsChanged) {
            if (slot >= 0 && slot < slots) {
                changes.put(slot, state.inputLocks.getStackInSlot(slot));
            }
        }
        if (changes.isEmpty()) {
            return;
        }
        KnowledgeSyncInputsAndLocksPKT packet = new KnowledgeSyncInputsAndLocksPKT(changes, updateTargets);
        if (peOpt$shared(team)) {
            for (ServerPlayer member : TEOpt.onlineMembers(id)) {
                PacketHandler.sendTo(packet, member);
            }
        } else {
            PacketHandler.sendTo(packet, player);
        }
    }

    @Inject(method = "receiveInputsAndLocks", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$receiveInputsAndLocks(Map<Integer, ItemStack> changes, CallbackInfo ci) {
        ci.cancel();
        TeamVirtualState state = TeamVirtualState.get(peOpt$teamId());
        int slots = state.inputLocks.getSlots();
        for (Map.Entry<Integer, ItemStack> entry : changes.entrySet()) {
            int slot = entry.getKey();
            if (slot >= 0 && slot < slots) {
                state.inputLocks.setStackInSlot(slot, entry.getValue());
            }
        }
        state.invalidateTag();
        PEVersion.bump();
    }

    @Inject(method = "serializeNBT", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$serializeNBT(CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = new CompoundTag();
        tag.put("inputlock", TeamVirtualState.get(peOpt$teamId()).inputLocks.serializeNBT());
        cir.setReturnValue(tag);
    }

    @Inject(method = "deserializeNBT", at = @At("HEAD"), cancellable = true, remap = false)
    private void peOpt$deserializeNBT(CompoundTag properties, CallbackInfo ci) {
        TeamVirtualState state = TeamVirtualState.get(peOpt$teamId());
        // Legacy lock data is stored per player capability; merge it into the team handler instead of overwriting.
        ItemStackHandler legacy = new ItemStackHandler(9);
        legacy.deserializeNBT(properties.getCompound("inputlock"));
        for (int slot = 0; slot < legacy.getSlots(); slot++) {
            ItemStack stack = legacy.getStackInSlot(slot);
            if (!stack.isEmpty() && state.inputLocks.getStackInSlot(slot).isEmpty()) {
                state.inputLocks.setStackInSlot(slot, stack);
            }
        }
        state.invalidateTag();
        PEVersion.bump();
        ci.cancel();
    }
}
