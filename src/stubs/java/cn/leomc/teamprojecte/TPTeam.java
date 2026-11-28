package cn.leomc.teamprojecte;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import moze_intel.projecte.api.ItemInfo;

public class TPTeam {
    private UUID teamUUID;
    private UUID owner;
    private Object knowledge;
    private Object emc;

    public static TPTeam getOrCreateTeam(UUID player) { return null; }
    public UUID getOwner() { return owner; }
    public List<UUID> getAll() { return List.of(); }
    public Set<ItemInfo> getKnowledge(UUID player) { return Set.of(); }
    public BigInteger getEmc(UUID player) { return BigInteger.ZERO; }
    public boolean hasFullKnowledge(UUID player) { return false; }
    public boolean isSharingEMC() { return false; }
    public boolean isSharingKnowledge() { return false; }
    public void markDirty() {}
}
