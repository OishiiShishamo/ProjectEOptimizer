日本語の説明は下にあります。

ProjectE Optimizer trims the expensive hot paths out of ProjectE, ProjectExpansion and TeamProjectE so large modded environment bases stay responsive. It was developed with help from an LLM coding assistant, then reviewed, compiled and tested in-game by the author.

Designed for setups with **10,000+ known EMC items**, a fully learned Tome of Knowledge, and frequent typing in the Transmutation Tablet search box — the cases where the stock code rebuilds huge lists on every keystroke.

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

## Notes

- `getSlots()` intentionally still reports the full knowledge size. Capping it would change hopper/AE behaviour, so it was left alone.
- Team lock slots become team-wide; during migration the first non-empty legacy lock wins.
- `PlayerKnowledgeChangeEvent` now fires once for the team owner instead of once per member.
- Full details, including the ranked analysis, are in `PERFORMANCE_ANALYSIS.md` in the source repository.

---

## 日本語の説明

ProjectE / ProjectExpansion / TeamProjectEの負荷が大きい処理を最適化し、大規模なMod環境でも快適に動作するようにするForge向けMixin Modです。LLMコーディングアシスタントの支援を受けて開発し、その後、作者がコードレビュー・ビルド・ゲーム内での動作確認を行いました。

EMCが登録されたアイテムが1万種類以上あり、Tome of Knowledgeですべての知識を習得済みで、Transmutation Tabletの検索欄を頻繁に利用するような環境を想定しています。通常の実装ではキー入力のたびに巨大なリストが再構築されますが、このModではキャッシュによってその処理を削減します。

### 主な変更点

- **Transmutation Tabletの検索を高速化** — EMC順に並べたKnowledgeのリストと、小文字化した表示名をキャッシュします。キー入力のたびに全アイテムの`ItemStack`を生成する代わりに、画面に表示される16スロット分だけ生成します。
- **巨大なSetのコピーを削減** — `getKnowledge()`の結果をキャッシュし、EMC／Knowledgeの世代カウンターによって更新します。これにより、呼び出しのたびに`HashSet`をコピーする処理を削減します。
- **ProjectExpansionのTransmutation Interfaceを最適化** — 毎tick、Knowledge全体を保持する配列をクリアする処理をなくします。所有者、Knowledge Provider、EMC値、プロトタイプの`ItemStack`をキャッシュし、ホッパーやAEによるスロット走査時に同じ情報を繰り返し取得する処理も削減します。
- **TeamProjectEのチームを1人の仮想プレイヤーとして扱う** — EMCとKnowledgeを仮想のチームプレイヤーが一元管理し、各メンバーはその共有データを参照します。旧形式の`NotSharing`チームはワールド読み込み時に自動移行されます。また、Knowledgeの同期に使うネットワークペイロードは、オンラインメンバー全員に対して1回だけ生成します。
- **任意依存Modとの互換性を維持** — ProjectExpansionとTeamProjectE向けのMixinは、ロード時に対象Modの有無に応じて適用を制御します。これらのModのクラスは配布jarに含まれず、コンパイル時のリンクも行いません。

### 必要環境

- Minecraft 1.20.1
- Forge 47.x
- Java 17
- ProjectE 1.20.1向け1.0.1（**必須**）
- ProjectExpansion 1.1.3（任意）
- TeamProjectE 1.1.6（任意）

### 注意点

- `getSlots()`は従来どおり、Knowledge全体に対応するスロット数を返します。上限を設けるとホッパーやAEの挙動が変わるため、意図的に変更していません。
- Input Lockのスロットはチーム全体で共有されます。旧形式のプレイヤー別ロックを移行する際、各スロットでは最初に見つかった空でない値が採用されます。
- `PlayerKnowledgeChangeEvent`はメンバーごとではなく、チームオーナーに対して1回だけ発火します。
- 詳細な分析と検証結果については、リポジトリ内の`PERFORMANCE_ANALYSIS.md`を参照してください。
