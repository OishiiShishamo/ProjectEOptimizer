Developed with help from an LLM coding assistant, then reviewed, built and tested in-game by the author. [日本語版はこちら](README.ja.md)

# ProjectE Optimizer

A small Forge Mixin mod that removes the worst hot paths from ProjectE, ProjectExpansion and TeamProjectE in large-scale bases (100,000+ known EMC items, a fully learned Tome of Knowledge, frequent Transmutation Tablet searches).

## What it does

- **Fast tablet search** — `updateClientTargets()` no longer creates and name-resolves an `ItemStack` for every known item on each keystroke. The EMC-sorted list and lowercase display names are cached, and only the 16 visible slots create stacks.
- **Fewer giant set copies** — `getKnowledge()` results are cached by an EMC/knowledge generation counter instead of rebuilding a `HashSet` on every call.
- **Lighter Transmutation Interface** — ProjectExpansion no longer clears its 100k-item array every tick; the owner, knowledge provider, EMC values and prototype stacks are cached, and slot probing no longer re-resolves everything per slot.
- **Team as one player** — with TeamProjectE installed, EMC and knowledge are held by one virtual team player that members proxy through. Legacy `NotSharing` teams are migrated automatically when the level loads.
- **Cheaper team sync** — one network payload is built and reused for all online members; one knowledge-change event is posted for the team owner instead of one per member.
- **Safe with missing optional mods** — ProjectExpansion and TeamProjectE mixins are gated at Mixin-config time; no classes from those mods are shipped or linked at compile time.

See [PERFORMANCE_ANALYSIS.md](PERFORMANCE_ANALYSIS.md) for the full ranked analysis and verification notes.

## Requirements

| Component | Version |
|-----------|---------|
| Minecraft | 1.20.1 |
| Forge | 47.x (built against 47.4.10) |
| Java | 17 |
| ProjectE | 1.0.1 for 1.20.1 (**required**) |
| ProjectExpansion | 1.20.1-1.1.3 (optional) |
| TeamProjectE | 1.1.6 (optional) |

Install on **both the server and client** for the full effect. Server-only still fixes the server-side Transmutation Interface and team handling; client-only still speeds up the tablet search.

## Installation

1. Install Forge 47.x for Minecraft 1.20.1.
2. Install ProjectE. Optionally install ProjectExpansion and/or TeamProjectE.
3. Put `projecteoptimizer-1.20.1-1.0.0.jar` into `mods/` on the server and client.
4. **Before the first launch with TeamProjectE, back up `teamprojecte.nbt`** — legacy per-player knowledge/EMC is converted to shared team data automatically.
5. Start the game. No configuration file is generated; cache thresholds are fixed.

## Building from source

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
./gradlew build
```

Output: `build/libs/projecteoptimizer-1.20.1-1.0.0.jar`.

The compile-only stubs under `src/stubs/java` exist solely so the Mixin annotation processor can see optional mod classes. They are **not** included in the distributed jar.

## Known changes and limitations

- `getSlots()` intentionally still reports the full knowledge size. Capping it would change hopper/AE behaviour, so it was left alone.
- Team lock slots become team-wide. When migrating legacy per-player locks, the first non-empty value wins.
- `PlayerKnowledgeChangeEvent` now fires once for the team owner, not once per member.
- No quantitative TPS/MSPT measurement exists yet; improvement was confirmed qualitatively in a large-item world by the author.
- The original mod sources under `ctx/` are reference copies only. Editing them has no runtime effect; all fixes here are Mixins.

## Licence

This mod is licensed under **GPL-3.0**, matching the GitHub repository and `mods.toml`.

The ProjectE and ProjectExpansion reference sources in `ctx/` are MIT-licensed; TeamProjectE is GPLv3-or-later. Because these Mixins inject into and exchange live data structures with GPLv3 code, this mod is distributed under GPLv3. This is conservative guidance, not legal advice.

References: [FSF GPL FAQ — plugins](https://www.gnu.org/licenses/gpl-faq.html#GPLAndPlugins), [FSF GPL FAQ — MIT and GPL](https://www.gnu.org/licenses/gpl-faq.html#MITAndGPL), [FSF licence list — Expat/MIT](https://www.gnu.org/licenses/license-list.html#Expat), [GPLv3 §5](https://www.gnu.org/licenses/gpl-3.0.html#section5).
