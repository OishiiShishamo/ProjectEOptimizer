LLMコーディングアシスタントの支援を受けて開発し、その後、作者がコードレビュー・ビルド・ゲーム内での動作確認を行いました。[English version](README.md)

# ProjectE Optimizer

ProjectE / ProjectExpansion(任意) / TeamProjectE(任意)を使用する大規模環境向けの、小規模なForge Mixin Modです。EMC対応アイテムが10,000個を超え、Tome of Knowledgeですべての知識を習得しており、Transmutation Tabletの検索を頻繁に利用するような環境で、負荷の大きい処理を削減します。

## 主な機能

- **Transmutation Tabletの検索を高速化**: `updateClientTargets()`は、キー入力のたびに全既知アイテムの`ItemStack`を生成して表示名を取得する処理を行わなくなります。EMC順に並べたアイテムリストと、小文字化した表示名をキャッシュし、`ItemStack`を生成するのは画面に表示する16スロット分だけです。
- **大規模なSetのコピーを削減**: `getKnowledge()`の戻り値をEMC / Knowledgeの世代カウンターに基づいてキャッシュし、呼び出しのたびに約100,000件の要素を持つ`HashSet`を再構築する処理をなくします。
- **Transmutation Interfaceの負荷を軽減**: ProjectExpansionが毎tick破棄していたアイテム配列を、必要な場合にのみ再構築するよう変更します。また、所有者（owner）、Knowledge Provider、EMC値、プロトタイプの`ItemStack`をキャッシュすることで、ホッパーなどによるスロット走査時に同じ情報を繰り返し取得する処理を削減します。
- **チームを1人のプレイヤーとして扱う**: TeamProjectEが導入されている場合、EMCとKnowledgeは仮想のチームプレイヤーが一元管理し、各メンバーのプレイヤーはその共有データを参照します。従来の`NotSharing`形式のチームデータは、ワールドの読み込み時に自動的に移行されます。
- **チームデータの同期を効率化**: オンラインメンバーごとに生成していたネットワークペイロードを1回だけ生成して再利用します。また、Knowledgeの変更イベントはメンバーごとではなく、チームオーナーに対して1回だけ発火します。
- **任意依存Modがなくても動作**: ProjectExpansionとTeamProjectE向けのMixinは、Mixin設定の読み込み時に適用可否を判定します。これらのModのクラスは配布jarに含めず、コンパイル時の依存関係も作りません。

最適化項目の詳細な分析と検証結果については、[PERFORMANCE_ANALYSIS.md](PERFORMANCE_ANALYSIS.md) を参照してください。

## 動作要件

| コンポーネント | バージョン |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.x（47.4.10でビルド） |
| Java | 17 |
| ProjectE | 1.20.1向け1.0.1（**必須**） |
| ProjectExpansion | 1.20.1-1.1.3（任意） |
| TeamProjectE | 1.1.6（任意） |

すべての最適化を適用するには、**サーバーとクライアントの両方に導入してください**。サーバー側だけに導入した場合も、サーバー側のTransmutation Interfaceとチーム処理が軽量化されます。クライアント側だけに導入した場合は、Transmutation Tabletの検索が高速化されます。

## インストール

1. Minecraft 1.20.1対応のForge 47.xをインストールします。
2. ProjectEをインストールします。必要に応じてProjectExpansionやTeamProjectEもインストールしてください。
3. `projecteoptimizer-1.20.1-1.0.0.jar`を、サーバーとクライアントそれぞれの`mods/`ディレクトリに配置します。
4. **TeamProjectEを導入して初めて起動する前に、`teamprojecte.nbt`をバックアップしてください。** 旧形式でプレイヤーごとに保存されていたKnowledgeとEMCは、自動的にチーム共有データへ変換されます。
5. ゲームを起動します。設定ファイルは生成されず、キャッシュ関連の上限値は固定されています。

## ソースコードからビルド

```bash
./gradlew build
```

生成物: `build/libs/projecteoptimizer-1.20.1-1.0.0.jar`

`src/stubs/java`以下のスタブは、Mixinアノテーションプロセッサが任意依存Modのクラスを参照できるようにするための、コンパイル専用コードです。配布jarには含まれません。

## 仕様上の変更点と制限事項

- `getSlots()`は従来どおり、Knowledgeの全件数を返します。スロット数を制限するとHopperやAEの挙動が変わるため、意図的に変更していません。
- Input Lockのスロットはチーム全体で共有されます。旧形式のプレイヤー別ロックを移行する際、各スロットでは最初に見つかった空でない値が採用されます。
- `PlayerKnowledgeChangeEvent`は、メンバーごとではなくチームオーナーに対して1回だけ発火します。
- TPS / MSPTなどの定量的なベンチマークは実施していません。大規模なアイテム数のワールドで作者が実機確認し、体感できる性能改善を確認しています。
