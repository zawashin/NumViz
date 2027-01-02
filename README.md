
# NumViz
- **Num**erical Data **Viz**ualization
- 各種数値計算データの可視化
    - JPanelの派生クラスNvPanel
        - NvPanelをJFrameに貼り付ける。
    - NvPainterの派生クラスで描画する
        - FEMのメッシュなどを必要に応じて実装

> NumVizは現在、NumCoreリポジトリ内の `numviz/` モジュールとしても
> 開発しています。このリポジトリの `src/` 以下はモジュール側と
> 同一内容に保ちます。artifact座標 `zawashin:numviz:1.0-SNAPSHOT`
> とパッケージ名 `numviz` はどちらも同じです。

## Mavenプロジェクトとして使う

座標は `zawashin:numviz:1.0-SNAPSHOT`、Java 25前提です。
利用側プロジェクト（SPHinx、DeZero step48など）は複製を持たず、
依存宣言で使います。まずこのリポジトリでローカルインストールします。

```sh
mvn install
```

利用側の `pom.xml` に次を書きます。

```xml
<dependency>
    <groupId>zawashin</groupId>
    <artifactId>numviz</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## ColorMap

- Heatmap系（viridis系、明度単調）: `HeatmapColorMap8/16/256`
- 青→シアン→緑→黄→赤: `BlueGreenRedColorMap8/16/256`
- 黒→灰→白: `BlackGrayWhiteColorMap8/16/256`
- 濃い青→オフホワイト→濃い赤: `DarkBlueOffWhiteDarkRedColorMap8/16/256`
- 抽象基底: `HeatmapColorMap`、`ThreePointColorMap`（OKLab補間）
- その他: `FrenchCoolWarm256`（青→白→赤）、`GrayScale8bit`

色表は末尾2枠が白・黒で、`getWhite()` は白、`getBlack()` は黒を返します。
`getBlue()` / `getGreen()` / `getRed()` は各成分が最も優位な色です。

検証コードは `src/test/java/numviz/` の
`HeatmapColorMapCheck`（897項目）、`ThreePointColorMapCheck`（1,330項目）、
`NvColorScaleCheck`、`NumVizReviewFixCheck`（22項目）です。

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
## SVG出力

既存のペインタはそのまま、`NvPainter.saveImageAsSvg(String)` で
SVGとして保存できます。拡張子 `.svg` が無ければ付けます。

```java
painter.render();
painter.swap();
painter.saveImageAsPng("result");   // result.png（表画像）
painter.saveImageAsSvg("result");   // result.svg（render() を再実行）
```

表画像を書き出すPNGと違い、SVGは `g2` をSVG記録用の Graphics2D
（Apache Batik の `SVGGraphics2D`）へ一時的に差し替えて
`render()` を再実行します。そのため `render()` は、呼ばれるたびに
同じ描画を行う（計算を進めるなどの副作用を持たない）ことが前提です。
差し替え前の `g2` の状態（座標変換、クリップ、フォント、色、線幅、
レンダリングヒント）はSVG側へ引き継がれ、終了後は元の `g2` へ戻して
SVG用 Graphics2D は破棄します。表裏画像とその Graphics2D の対応は
変わりません（`render()` の中で `swap()` するペインタでも同じです）。
描画スレッドが `render()` や `swap()` を実行している最中には
呼ばないでください。

Batik は optional 依存であり、SVGを使わない利用側には引き継がれません。
SVGを使う利用側は、自分の `pom.xml` に次の依存を追加してください。

```xml
<dependency>
    <groupId>org.apache.xmlgraphics</groupId>
    <artifactId>batik-svggen</artifactId>
    <version>1.20</version>
    <optional>true</optional>
</dependency>
```

追加しないまま `saveImageAsSvg` を呼ぶと、不足しているクラス名と
上記の依存宣言を示す `IllegalStateException` が出ます。
PNG保存などSVG以外の機能は、Batik 無しでそのまま使えます。

フォントは埋め込みません。文字は `<text>` 要素として残り、
表示側のフォントで描かれるため、環境により字形や文字幅が
変わることがあります。

描画命令1件がSVG要素1件になるため、粒子や要素の数だけ要素数が
増えます。目盛り付きカラーバーは同色の連続列を1矩形にまとめるため、
矩形は色表の段数（256色表なら最大256件）以下です。
800x600、格子＋目盛り付きカラーバー＋文字を含むサンプル
（`numviz.sample.NvSvgSamplePainter`）での実測は次のとおりです。

| 粒子数 | 要素数 | ファイルサイズ |
|---:|---:|---:|
| 0 | 312 | 約28 KB |
| 500 | 812 | 約66 KB |
| 1,000 | 1,312 | 約104 KB |
| 10,000 | 10,312 | 約786 KB |
| 100,000 | 100,312 | 約7.6 MB |

粒子1点あたり要素1件、約76バイトが目安です。
10万点規模では表示側の描画も重くなるため、その場合はPNG保存を
検討してください。

確認コードは `src/test/java/numviz/NvSvgCheck.java` です
（実行には Batik がクラスパスにあることが必要です）。

```sh
mvn test-compile
java -cp target/classes:target/test-classes:<batikのjar群> numviz.NvSvgCheck
```

## ライセンス

MIT License です。詳細は [LICENSE.md](LICENSE.md) を参照してください。
Copyright (c) 2026 Shin-Ichiro Serizawa
