
# NumViz
- **Num**erical Data **Viz**ualization
- 各種数値計算データの可視化
    - JPanelの派生クラスNvPanel
        - NvPanelをJFrameに貼り付ける。
    - NvPainterの派生クラスで描画する
        - FEMのメッシュなどを必要に応じて実装

> NumVizは現在、NumCoreリポジトリ内の `numviz/` モジュールとしても
> 開発しています。このリポジトリの `src/` 以下はモジュール側と
> 同一内容に保ちます。artifact座標 `zawashin:NumViz:1.0-SNAPSHOT`
> とパッケージ名 `numviz` はどちらも同じです。

## Mavenプロジェクトとして使う

座標は `zawashin:NumViz:1.0-SNAPSHOT`、Java 25前提です。
利用側プロジェクト（SPHinx、DeZero step48など）は複製を持たず、
依存宣言で使います。まずこのリポジトリでローカルインストールします。

```sh
mvn install
```

利用側の `pom.xml` に次を書きます。

```xml
<dependency>
    <groupId>zawashin</groupId>
    <artifactId>NumViz</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## ColorMap

- Heatmap系（viridis系、明度単調）: `HeatmapColorMap8/16/256`
- 青→シアン→緑→黄→赤: `BlueGreenRedColorMap8/16/256`
- 黒→灰→白: `BlackGrayWhiteColorMap8/16/256`
- 濃い青→オフホワイト→濃い赤: `DarkBlueOffWhiteDarkRedColorMap8/16/256`
- 抽象基底: `HeatmapColorMap`、`ThreePointColorMap`（OKLab補間）、
  `RainbowColorMap`（虹色。`Rgb3bit/4bit/8bit` の基底）
- その他: `FrenchCoolWarm256`（青→白→赤）、`GrayScale8bit`

色表は末尾2枠が白・黒で、`getWhite()` は白、`getBlack()` は黒を返します。
`getBlue()` / `getGreen()` / `getRed()` は各成分が最も優位な色です。

検証コードは `src/test/java/numviz/` の
`HeatmapColorMapCheck`（900項目）、`ThreePointColorMapCheck`（1,330項目）、
`NvColorScaleCheck`、`NumVizReviewFixCheck`（19項目）です。

```sh
mvn test-compile
java -cp target/classes:target/test-classes numviz.HeatmapColorMapCheck
java -cp target/classes:target/test-classes numviz.ThreePointColorMapCheck
java -cp target/classes:target/test-classes numviz.NvColorScaleCheck
java -cp target/classes:target/test-classes numviz.NumVizReviewFixCheck
```

## ライブ表示骨格

- `NvColorScale`: 値から色への変換、既定色表、カラーバー描画（目盛り・ラベル付きあり）
- `NvPainter.fitBounds`: 物理座標の範囲に合わせた倍率・オフセット決定
- `NvLiveWindow<T>`: 不変スナップショットの受け渡し、約30fps描画、
  JFrameと操作部
- `NvLiveControl`: 一時停止・再開・停止・速度変更のコールバック

計算側は `NvLiveWindow.publish(snapshot)` で最新スナップショットを渡し、
描画側はそれだけを読みます。
