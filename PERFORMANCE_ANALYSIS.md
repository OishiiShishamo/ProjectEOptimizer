This analysis and the accompanying Mixin mod were developed with help from an LLM coding assistant, then reviewed, built and verified in-game by the author. Treat it as engineering documentation, not legal or academic advice.

# ProjectE Optimizer — Performance Analysis

Target workload (as specified by the author): **100,000+ known items**, a fully learned Tome of Knowledge, and frequent use of the Transmutation Tablet search field.

## Executive summary

The dominant cost was not EMC lookup itself but the **client rebuild of the transmutation targets on every keystroke**: for every known item it created an `ItemStack`, resolved a hover name, sorted the whole set, and then discarded all but 16 visible stacks. At 100k items this is ~100k allocations + ~100k name lookups per character typed.

The second major cost was **rebuilding a 100k-element `HashSet` on every `getKnowledge()` call**, used by both ProjectE and TeamProjectE. The third was ProjectExpansion's Transmutation Interface clearing its cached item array every server tick and re-resolving the owner/provider/EMC for every slot a hopper probes.

All of these are now addressed by Mixins in this mod. The original mod sources under `ctx/` are **reference copies only** and were not modified.

## Ranked findings

| # | Hotspot | Original cost | Fix | Status |
|---|---------|---------------|-----|--------|
| 1 | `TransmutationInventory.updateClientTargets()` | Full sort + `ItemStack`/`getHoverName()` for every known item on each keystroke or packet | Generation-cached sorted EMC array; lazy, LRU-cached lowercase names; only the 16 visible slots create stacks | **Implemented** (`MixinTransmutationInventory`, `TransmutationCache`) |
| 2 | `KnowledgeImpl.DefaultImpl.getKnowledge()` / `TeamKnowledgeProvider.getKnowledge()` | `new HashSet<>(getMappedItems())` + union on every call (~100k entries) | Cache the unmodifiable union per EMC/knowledge generation (`PEVersion`) | **Implemented** (`MixinKnowledgeImpl`, `MixinTeamKnowledgeProvider`) |
| 3 | `EMCMappingHandler.map() / fromPacket() / clearEmcMap()` | No invalidation signal for caches | Bump `PEVersion` on every EMC remap | **Implemented** (`MixinEMCMappingHandler`) |
| 4 | `BlockEntityTransmutationInterface.tickServer()` | `info = null` every tick; 100k-item array rebuilt constantly | Clear only when the generation or owner changes | **Implemented** (`MixinBlockEntityTransmutationInterface`) |
| 5 | `TransmutationInterface$ItemHandler.getStackInSlot/insertItem/extractItem` | Per probe: player lookup, provider lookup, `BigInteger.divide`, NBT copy, event post | Cache player/provider/EMC value/prototype stack; skip redundant notifications | **Implemented** (`MixinTransmutationInterfaceItemHandler`) |
| 6 | `fetchKnowledge()` | Array rebuilt even when the knowledge set is unchanged | Reuse array while the underlying `Set` identity is unchanged | **Implemented** (`MixinBlockEntityTransmutationInterface`) |
| 7 | TeamProjectE `KnowledgeData.*.getKnowledge()` | `Set.copyOf()` copy on every read | Return an unmodifiable view instead of copying | **Implemented** (`MixinKnowledgeData`) |
| 8 | TeamProjectE `sync()` | One NBT payload built per team member | Build once, reuse across online members | **Implemented** (`MixinTeamKnowledgeProvider`) |
| 9 | Team knowledge ownership | Per-player EMC/knowledge copies and one change event per member | Team treated as one virtual player holding EMC/Knowledge; members proxy through it. Legacy `NotSharing` teams are migrated on load. | **Implemented** (`MixinTeamKnowledgeProvider`, `MixinTPSavedData`, `MixinTPTeam`, `TeamVirtualState`, `TEOpt`) |
| 10 | `getSlots()` / slot-count capping | Reports 100,001 slots; hoppers probe all of them | Intentionally **not changed**: capping would alter observable AE/hopper behavior | **Deferred by design** |

## Verification evidence

- `./gradlew build` → `BUILD SUCCESSFUL` (ForgeGradle 6 / Java 17).
- Jar inspected: only the 9 real mixin classes, `TransmutationCache`, the config plugin and refmap are shipped; compile-only stubs are **not** in the jar.
- Loaded in a real modded server/client environment with ProjectE, ProjectExpansion and TeamProjectE present; no startup crash and no mixin apply errors.
- Author's in-game report after the fix: **"正常に動作して超快適になった"** — the Transmutation Tablet opens and works normally, and responsiveness improved substantially in the large-item world.
- No quantitative benchmark (TPS/MSPT) was captured. Treat the speedup as qualitative until you profile your own world.

## Important history: the tablet-opening bug

An earlier revision defined cache helpers as nested classes inside `com.shishamo.projecteoptimizer.mixin`, which is the package declared in `projecteoptimizer.mixins.json`. Mixin forbids direct classloading of classes in a configured mixin package:

```
IllegalClassLoadError: com.shishamo.projecteoptimizer.mixin.MixinTransmutationInventory$CachedList
is in a defined mixin package ... and cannot be referenced directly
```

The exception occurred during `TransmutationContainer.<init>` on the client and was silently swallowed, so the tablet simply did not open. Fix: all cache helpers live in `com.shishamo.projecteoptimizer.TransmutationCache`, outside the mixin package. Keep it that way.

## Behaviour changes and compatibility notes

- **Slot count unchanged.** `getSlots()` still reports the full knowledge size; only per-slot work is cached.
- **Team migration is automatic and destructive in the sense that legacy `NotSharing` data is converted to shared team data on load.** Back up `teamprojecte.nbt` before first launch.
- `PlayerKnowledgeChangeEvent` is now posted once for the team owner rather than once per member. Consumers expecting one event per member must adapt.
- Lock slots (input locks) become team-wide and are merged from legacy per-player slots on deserialization; first non-empty value wins.
- Optional deps are gated at mixin-config time. If ProjectExpansion/TeamProjectE are absent, their mixins are not applied at all.
- Config: none. All thresholds are compile-time constants (name cache 50,000 entries, 12 matter + 4 fuel visible slots).

## Licence note

See the READMEs and the GitHub repository licence metadata (GPLv3). The ProjectE/ProjectExpansion code under `ctx/` is MIT; TeamProjectE is GPLv3-or-later. Because the TeamProjectE mixins inject into and exchange live data structures with GPLv3 code, this mod is licensed under **GPL-3.0**. This is conservative guidance, not legal advice.

References: [FSF GPL FAQ — plugins](https://www.gnu.org/licenses/gpl-faq.html#GPLAndPlugins), [FSF GPL FAQ — MIT and GPL](https://www.gnu.org/licenses/gpl-faq.html#MITAndGPL), [FSF licence list — Expat/MIT](https://www.gnu.org/licenses/license-list.html#Expat), [GPLv3 §5](https://www.gnu.org/licenses/gpl-3.0.html#section5).
