日本語の説明は下にあります。

ProjectE Optimizer trims the expensive hot paths out of ProjectE, ProjectExpansion and TeamProjectE so large GregTech-style bases stay responsive. It was developed with help from an LLM coding assistant, then reviewed, compiled and tested in-game by the author.

Designed for setups with **100,000+ known EMC items**, a fully learned Tome of Knowledge, and frequent typing in the Transmutation Tablet search box — the cases where the stock code rebuilds huge lists on every keystroke.

## What changes

- **Fast tablet search** — the EMC-sorted knowledge list and lowercase display names are cached; only the 16 visible slots create `ItemStack`s instead of all 100,000+ items on every keystroke.
- **Fewer giant set copies** — `getKnowledge()` results are cached and invalidated by an EMC/knowledge generation counter instead of copying `HashSet`s on every call.
- **Transmutation Interface for ProjectExpansion** — no more clearing the whole knowledge array every tick. Owner, provider, EMC values and prototype stacks are cached; hopper/AE slot probing stops re-resolving everything per slot.
- **TeamProjectE as one virtual player** — EMC and knowledge are held by a single team player that members proxy through. Legacy `NotSharing` teams are migrated automatically when the world loads, and knowledge sync sends one payload for all online members.
- **Optional deps stay optional** — ProjectExpansion and TeamProjectE mixins are gated at load time; none of their classes are bundled or linked at compile time.

## Requirements

- Minecraft 1.20.1
- Forge 47.x
- Java 17
- **ProjectE 1.0.1 for 1.20.1** (required)
- ProjectExpansion 1.1.3 (optional)
- TeamProjectE 1.1.6 (optional)

## Installation

1. Install Forge 47.x for Minecraft 1.20.1 and ProjectE.
2. Add ProjectExpansion and/or TeamProjectE if you use them.
3. Put the jar in `mods/` on **both the server and the client**. Server-only still fixes the server-side interface/team paths; client-only still speeds up searches.
4. If you use TeamProjectE, back up `teamprojecte.nbt` before the first launch — old per-player knowledge/EMC is converted to shared team data.
5. No config file is generated; cache thresholds are fixed.

## Notes

- `getSlots()` intentionally still reports the full knowledge size. Capping it would change hopper/AE behaviour, so it was left alone.
- Team lock slots become team-wide; during migration the first non-empty legacy lock wins.
- `PlayerKnowledgeChangeEvent` now fires once for the team owner instead of once per member.
- Full details, including the ranked analysis, are in `PERFORMANCE_ANALYSIS.md` in the source repository.

## Licence

Licensed under **GPL-3.0**, matching the GitHub repository and `mods.toml`. These mixins modify and exchange live data structures with TeamProjectE (GPLv3), so this mod is distributed under GPLv3. This is conservative guidance, not legal advice.

---

## 日本語の説明

ProjectE / ProjectExpansion / TeamProjectE の重い処理を削り、大規模な基地でも快動に保つ Forge 向け Mixin Mod です。開発には LLM コーディングアシスタントを活用し、その後作者がレビュー・ビルド・実機確認を行いました。

**既知アイテムが 10 万個超**、Tome of Knowledge で全知識、Transmutation Tablet の検索欄を頻繁に使うような環境を想定しています。素の状態ではキー入力のたびに巨大なリストを作り直しますが、それをキャッシュで抑えます。

### 主な変更点

- **Tablet 検索の高速化** — EMC 順リストと小文字表示名をキャッシュし、実際にスタックを作るのは表示される 16 スロットだけです。
- **巨大な Set コピーの削減** — `getKnowledge()` の結果を世代カウンタでキャッシュし、呼び出しごとのコピーをなくしました。
- **ProjectExpansion の Transmutation Interface** — 毎 tick の配列クリアを廃止し、owner / provider / EMC / スタックをキャッシュ。ホッパーや AE のスロット走査も軽量化しました。
- **TeamProjectE を 1 プレイヤーとして扱う** — EMC と Knowledge は仮想のチームプレイヤーが保持し、メンバーはそこを経由します。旧 `NotSharing` チームはワールド読み込み時に自動移行し、同期もメンバー全員分を 1 回で送ります。
- **Optional Deps を維持** — ProjectExpansion / TeamProjectE の Mixin はロード時にゲートされ、これらのクラスを jar に含めたりコンパイル時にリンクしたりしません。

### 必要環境

- Minecraft 1.20.1 / Forge 47.x / Java 17
- ProjectE 1.20.1-1.0.1（**必須**）
- ProjectExpansion 1.1.3（任意）
- TeamProjectE 1.1.6（任意）

### 導入方法

1. Forge 47.x と ProjectE を導入します。
2. 使う場合は ProjectExpansion / TeamProjectE も入れます。
3. jar を **サーバーとクライアント両方** の `mods/` に配置します。サーバーのみでも Interface/チーム処理は改善され、クライアントのみでも検索は高速化されます。
4. TeamProjectE を使う場合、初回起動前に `teamprojecte.nbt` をバックアップしてください（旧個人データが共有データへ変換されます）。
5. 設定ファイルは生成されません。

### 注意点

- `getSlots()` は従来どおり全知識数を返します（ホッパーや AE の挙動を変えないため）。
- ロックスロットはチーム共通になり、移行時は最初の非空値が採用されます。
- `PlayerKnowledgeChangeEvent` はメンバーごとではなくチームオーナーに 1 回だけ発火します。
- 詳細な分析はリポジトリの `PERFORMANCE_ANALYSIS.md` を参照してください。
