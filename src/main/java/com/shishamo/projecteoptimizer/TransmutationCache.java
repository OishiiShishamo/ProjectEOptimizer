package com.shishamo.projecteoptimizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.locale.Language;

/**
 * Cache helpers live outside the mixin package: Mixin forbids direct classloading of
 * any class in a configured mixin package, including nested helper classes.
 */
public final class TransmutationCache {
    private static final int NAME_CACHE_MAX = 50_000;
    private static final Map<ItemInfo, String> NAME_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<ItemInfo, String>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<ItemInfo, String> eldest) {
                    return size() > NAME_CACHE_MAX;
                }
            });
    private static Object lastLanguage;
    private static CachedList cached;

    private TransmutationCache() {}

    public static CachedList get(long gen, IKnowledgeProvider provider) {
        Object language = Language.getInstance();
        if (lastLanguage != language) {
            NAME_CACHE.clear();
            lastLanguage = language;
            gen = -1;
            cached = null;
        }
        if (cached == null || cached.gen != gen || cached.provider != provider) {
            cached = new CachedList(provider.getKnowledge(), gen, provider);
        }
        return cached;
    }

    public static boolean matches(CachedEntry entry, String needle) {
        if (entry.nameFailed) {
            return true;
        }
        String name = NAME_CACHE.get(entry.info);
        if (name == null) {
            try {
                name = entry.info.createStack().getHoverName().getString().toLowerCase(Locale.ROOT);
            } catch (Exception e) {
                ProjectEOptimizer.LOGGER.error("Failed to check filter", e);
                entry.nameFailed = true;
                return true;
            }
            NAME_CACHE.put(entry.info, name);
        }
        return name.contains(needle);
    }

    public static final class CachedEntry {
        public final ItemInfo info;
        public final long emc;
        public boolean nameFailed;

        public CachedEntry(ItemInfo info, long emc) {
            this.info = info;
            this.emc = emc;
        }
    }

    public static final class CachedList {
        public final CachedEntry[] entries;
        public final long gen;
        public final IKnowledgeProvider provider;

        private CachedList(Set<ItemInfo> source, long gen, IKnowledgeProvider provider) {
            List<CachedEntry> entries = new ArrayList<>(source.size());
            for (ItemInfo info : source) {
                long emc = EMCHelper.getEmcValue(info);
                if (emc > 0) {
                    entries.add(new CachedEntry(info, emc));
                }
            }
            entries.sort((a, b) -> Long.compare(b.emc, a.emc));
            this.entries = entries.toArray(new CachedEntry[0]);
            this.gen = gen;
            this.provider = provider;
        }
    }
}
