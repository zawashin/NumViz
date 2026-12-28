
# NumViz
- **Num**erical Data **Viz**ualization
- 各種数値計算データの可視化
    - JPanelの派生クラスNVPanel
        - NVPanelをJFrameに貼り付ける。
    - NVPanelの描画クラス
        - FEMのメッシュ
        - など

## Mavenプロジェクトとして使う

座標は `zawashin:NumViz:1.0-SNAPSHOT`、Java 21以上です。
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

## ColorMap拡張（2026-12-28統合）

SPHinx側にあった複製をここへ統合し、8・16段階版も含めました。

- Heatmap系（viridis系、明度単調）: `HeatmapColorMap8/16/256`
- 青→シアン→緑→黄→赤: `BlueGreenRedColorMap8/16/256`
- 黒→灰→白: `BlackGrayWhiteColorMap8/16/256`
- 濃い青→オフホワイト→濃い赤: `DarkBlueOffWhiteDarkRedColorMap8/16/256`
- 抽象基底: `HeatmapColorMap`、`ThreePointColorMap`（OKLab補間）

検証コードは `src/test/java/numviz/` の
`HeatmapColorMapCheck`（900項目）と `ThreePointColorMapCheck`（1,330項目）です。

```sh
mvn test-compile
java -cp target/classes:target/test-classes numviz.HeatmapColorMapCheck
java -cp target/classes:target/test-classes numviz.ThreePointColorMapCheck
```
