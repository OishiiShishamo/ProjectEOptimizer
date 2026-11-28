package cn.leomc.teamprojecte;

import java.util.Set;
import java.util.UUID;
import moze_intel.projecte.api.ItemInfo;

public class KnowledgeData {
    public class Sharing {
        public Set<ItemInfo> getKnowledge(UUID player) { return Set.of(); }
    }

    public class NotSharing {
        public Set<ItemInfo> getKnowledge(UUID player) { return Set.of(); }
    }
}
