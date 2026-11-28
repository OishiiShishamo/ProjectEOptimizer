開発には LLM コーディングアシスタントを活用し、その後作者がレビュー・ビルド・実機確認を行いました。[English version](README.md)

# ProjectE Optimizer

ProjectE / ProjectExpansion / TeamProjectE の、「知っているアイテムが 10 万個超」「Tome of Knowledge で全知識」「Transmutation Tablet の検索を頻繁に使う」ような大規模環境における重い処理を削る、小さな Forge Mixin Mod です。

## 何をするか

- **Tablet 検索の高速化**: `updateClientTargets()` がキー入力のたびに全既知アイテムの `ItemStack` 生成と表示名解決を行うのをやめました。EMC 順のリストと小文字化した表示名をキャッシュし、実際にスタックを作るのは表示される 16 スロットだけです。
- **10 万要素の Set コピーを削減**: `getKnowledge()` の結果を EMC/知識の世代カウンタでキャッシュし、呼び出しごとの `HashSet` 再構築をなくしました。
- **Transmutation Interface を軽量化**: ProjectExpansion が毎 tick 配列を捨てるのをやめ、owner / provider / EMC / プロトタイプスタックをキャッシュします。ホッパーなどのスロット走査でも毎回の再解決をしません。
- **チームを 1 プレイヤーとして扱う**: TeamProjectE が入っている場合、EMC と Knowledge は仮想のチームプレイヤーが保持し、各プレイヤーはそこを経由します。旧 `NotSharing` チームはワールド読み込み時に自動移行されます。
- **同期を軽量化**: オンラインメンバー全員分の NBT を 1 回だけ作って使い回し、知識変更イベントもチームオーナーに対して 1 回だけ発火させます。
- **Optional Deps に安全**: ProjectExpansion / TeamProjectE の Mixin は Mixin 設定時にゲートされます。これらのクラスを jar に含めず、コンパイル時依存も作りません。

ランク付けした分析と検証内容は [PERFORMANCE_ANALYSIS.md](PERFORMANCE_ANALYSIS.md) を参照してください。

## 必要環境

| コンポーネント | バージョン |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.x（47.4.10 でビルド） |
| Java | 17 |
| ProjectE | 1.20.1 向け 1.0.1（**必須**） |
| ProjectExpansion | 1.20.1-1.1.3（任意） |
| TeamProjectE | 1.1.6（任意） |

全効果を得るには **サーバーとクライアントの両方** に入れてください。サーバーのみでも Transmutation Interface とチーム処理は改善され、クライアントのみでも Tablet 検索は高速化されます。

## 導入方法

1. Minecraft 1.20.1 用 Forge 47.x を導入します。
2. ProjectE を入れます。必要に応じて ProjectExpansion / TeamProjectE も入れます。
3. `projecteoptimizer-1.20.1-1.0.0.jar` をサーバーとクライアントの `mods/` に配置します。
4. **TeamProjectE と初回起動する前に `teamprojecte.nbt` をバックアップしてください。** 旧来のプレイヤー別 Knowledge / EMC は自動的にチーム共有データへ変換されます。
5. 起動します。設定ファイルは生成されません。キャッシュの閾値は固定値です。

## ソースからビルド

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
./gradlew build
```

出力: `build/libs/projecteoptimizer-1.20.1-1.0.0.jar`

`src/stubs/java` のコンパイル専用スタブは、Mixin のアノテーションプロセッサに任意 Mod のクラスを見せるためだけのもので、配布 jar には含まれません。

## 変更点と制限

- `getSlots()` は従来どおり全知識数を返します。制限するとホッパーや AE の挙動が変わるため、意図的に変更していません。
- ロックスロットはチーム共通になります。旧来の個人ロックを移行する際は、最初の非空値が採用されます。
- `PlayerKnowledgeChangeEvent` はメンバーごとではなく、チームオーナーに対して 1 回発火します。
- 定量計測（TPS / MSPT）はまだありません。作者の大きなアイテム数環境での実機確認による体感的な改善です。
- `ctx/` 配下の元 Mod ソースは参照用コピーです。書き換えても実行時には反映されません。すべての修正はこの Mod の Mixin で行っています。

## ライセンス

本 Mod は **GPL-3.0** です。GitHub リポジトリと `mods.toml` の表記に合わせています。理由は以下を参照してください。

`ctx/` の ProjectE / ProjectExpansion 参照ソースは MIT、TeamProjectE は GPLv3-or-later です。これらの Mixin は GPLv3 のコードに注入し、生存するデータ構造をやり取りするため、本 Mod は GPLv3 で配布します。これは保守的な運用指針であり、法的助言ではありません。

参考: [FSF GPL FAQ — プラグイン](https://www.gnu.org/licenses/gpl-faq.html#GPLAndPlugins), [FSF GPL FAQ — MIT と GPL](https://www.gnu.org/licenses/gpl-faq.html#MITAndGPL), [FSF ライセンス一覧 — Expat/MIT](https://www.gnu.org/licenses/license-list.html#Expat), [GPLv3 §5](https://www.gnu.org/licenses/gpl-3.0.html#section5)。
