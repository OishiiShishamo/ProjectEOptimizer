package cn.leomc.teamprojecte;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class TPSavedData extends SavedData {
    final Map<UUID, TPTeam> teams = new HashMap<>();

    public TPSavedData() {}

    public TPSavedData(CompoundTag tag) {}

    @Override
    public CompoundTag save(CompoundTag tag) { return tag; }
}
