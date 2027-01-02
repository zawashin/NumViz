package numviz;
/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public abstract class NvPainter<T> {

    protected final String png = "png";
    protected T object;
    protected volatile BufferedImage frontImage;
    protected BufferedImage backImage;
    protected ColorMap colorMap;
    protected Color backGroundColor;
    protected String dataPath;
    protected int width;
    protected int height;
    protected double xMax, xMin, yMax, yMin, dmax;
    protected double x0, y0;
    protected double scale;
    protected int xOffset, yOffset;
    /** 裏画像への描画用。swap() のたびに表側と入れ替わる。 */
    protected Graphics2D g2;
    /** 表画像に紐付く Graphics2D。swap() で g2 と入れ替わる。 */
    private Graphics2D frontG2;


    /**
     * @param width
     * @param height
     * @param object
     */
    public NvPainter(int width, int height, T object) {
        this(width, height, object, NvColorScale.defaultColorMap());
    }

    /**
     * @param width
     * @param height
     * @param object
     * @param colorMap
     */
    public NvPainter(int width, int height, T object, ColorMap colorMap) {
        this.object = object;
        this.width = width;
        this.height = height;
        frontImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        backImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        this.colorMap = colorMap;
        backGroundColor = colorMap.getWhite();
        frontG2 = frontImage.createGraphics();
        applyRenderingHints(frontG2);
        g2 = backImage.createGraphics();
        applyRenderingHints(g2);
    }

    /** 描画対象を差し替える。ライブ表示で最新スナップショットを渡すために使う。 */
    public void setObject(T object) {
        this.object = object;
    }

    /** 現在の描画対象を返す。 */
    public T getObject() {
        return object;
    }

    protected void applyRenderingHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /**
     * @param backGroundColor
     */
    public void setBackGroundColor(Color backGroundColor) {
        this.backGroundColor = backGroundColor;
    }

    /**
     * 色表を差し替える。背景色は変更しないため、背景も変える場合は
     * {@link #setBackGroundColor(Color)} を併せて呼ぶこと。
     *
     * @param colorMap
     */
    public void setColorMap(ColorMap colorMap) {
        this.colorMap = colorMap;
    }

    /**
     * @param dataPath
     */
    public void setDataPath(String dataPath) {
        this.dataPath = dataPath;
    }

    /**
     * @return
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return
     */
    public BufferedImage getBufferedImage() {
        return frontImage;
    }

    public double getX0() {
        return x0;
    }

    public void setX0(double x0) {
        this.x0 = x0;
    }

    public int getXoffset() {
        return xOffset;
    }

    public void setXoffset(int xOffset) {
        this.xOffset = xOffset;
    }

    public double getY0() {
        return y0;
    }

    public void setY0(double y0) {
        this.y0 = y0;
    }

    /**
     * @return
     */
    public int getYoffset() {
        return yOffset;
    }

    /**
     * @param yOffset
     */
    public void setYoffset(int yOffset) {
        this.yOffset = yOffset;
    }

    /** 座標変換の倍率。初期値は0で、そのままでは {@link #getXY} は常にオフセット位置を返す。 */
    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    /**
     * 物理座標の範囲が画像に収まるよう、縦横比を保って
     * {@code scale} とオフセットを決める。余白は0である。
     *
     * @see #fitBounds(double, double, double, double, int)
     */
    public void fitBounds(double xMin, double xMax,
                          double yMin, double yMax) {
        fitBounds(xMin, xMax, yMin, yMax, 0);
    }

    /**
     * 物理座標の範囲 {@code [xMin, xMax] x [yMin, yMax]} が、
     * 四辺に {@code margin} 画素の余白を残して画像に収まるよう、
     * 縦横比を保って {@code scale}、{@code xOffset}、{@code yOffset}
     * を決める。範囲の中心は画像の中心に置く。決めた値は
     * {@link #getXY(double, double)} にそのまま使える。
     *
     * <p>片方向の幅が0（線分や点の範囲）の場合は、もう一方の幅で
     * 倍率を決める。両方向とも幅0の場合は倍率1で中心に置く。</p>
     *
     * @param margin 四辺の余白（画素）。0以上で、画像の幅・高さの
     *        半分未満であること
     * @throws IllegalArgumentException 範囲が逆転している、有限でない、
     *         または余白が大きすぎる場合
     */
    public void fitBounds(double xMin, double xMax,
                          double yMin, double yMax, int margin) {
        if (!Double.isFinite(xMin) || !Double.isFinite(xMax)
                || !Double.isFinite(yMin) || !Double.isFinite(yMax)
                || xMax < xMin || yMax < yMin) {
            throw new IllegalArgumentException(
                    "invalid bounds: [" + xMin + ", " + xMax + "] x ["
                            + yMin + ", " + yMax + "]");
        }
        if (margin < 0 || 2 * margin >= width || 2 * margin >= height) {
            throw new IllegalArgumentException(
                    "margin too large: " + margin
                            + " for " + width + "x" + height);
        }
        double dx = xMax - xMin;
        double dy = yMax - yMin;
        double sx = (dx > 0.0) ? (width - 2.0 * margin) / dx
                : Double.POSITIVE_INFINITY;
        double sy = (dy > 0.0) ? (height - 2.0 * margin) / dy
                : Double.POSITIVE_INFINITY;
        scale = Math.min(sx, sy);
        if (!Double.isFinite(scale)) {
            scale = 1.0;
        }
        x0 = 0.5 * (xMin + xMax);
        y0 = 0.5 * (yMin + yMax);
        xOffset = (int) Math.round(width / 2.0 - scale * x0);
        yOffset = (int) Math.round(height / 2.0 + scale * y0);
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        dmax = Math.max(dx, dy);
    }

    /**
     * 裏画像へ描画し、{@link #swap()} で表と入れ替える。
     * 再描画の要求（repaint）は呼び出し側の責任である。
     * {@link NvPanel#render()} 経由の場合はパネルが repaint する。
     */
    public abstract void render();

    /**
     * @param g
     */
    public void clear(Graphics g) {
        g.setColor(backGroundColor);
        g.fillRect(0, 0, width, height);
    }

    /**
     * 表画像と裏画像を入れ替える。入れ替え後の裏画像には2フレーム前の
     * 内容が残るため、描画前に {@link #clear(Graphics)} が必要である。
     * Graphics2D は画像ごとに保持して一緒に入れ替えるため、フォント・
     * 線幅・色の設定はフレームをまたいで引き継がれる。一方、座標変換と
     * クリップは累積を防ぐため入れ替え時に初期状態へ戻し、レンダリング
     * ヒントも既定を再適用する。
     * 描画スレッドと表示（EDT）が別々の場合、表示中の画像へ描き込む
     * 可能性がある点に注意すること（volatile は参照の可視性のみを保つ）。
     */
    public void swap() {
        BufferedImage tmpImage = frontImage;
        frontImage = backImage;
        backImage = tmpImage;
        Graphics2D tmpG2 = frontG2;
        frontG2 = g2;
        g2 = tmpG2;
        g2.setTransform(new java.awt.geom.AffineTransform());
        g2.setClip(null);
        applyRenderingHints(g2);
    }

    /** 表裏の Graphics2D を破棄する。以後このペインタは使えない。 */
    public void dispose() {
        frontG2.dispose();
        g2.dispose();
    }

    /**
     * @param g
     */
    public void fillWhite(Graphics g) {
        g.setColor(Color.white);
        g.fillRect(0, 0, width, height);
    }

    /**
     * @param g
     */
    public void fillBlack(Graphics g) {
        g.setColor(colorMap.getBlack());
        g.fillRect(0, 0, width, height);
    }

    /**
     * 表画像をPNGとして保存する。拡張子 {@code .png} が無ければ付ける。
     *
     * @param dataPath 保存先パス
     * @throws UncheckedIOException 保存に失敗した場合
     */
    public void saveImageAsPng(String dataPath) {
        if (dataPath.endsWith(".png")) {
            this.dataPath = dataPath;
        } else {
            this.dataPath = dataPath + "." + png;
        }
        try {
            if (!ImageIO.write(frontImage, png, new File(this.dataPath))) {
                throw new IOException("no PNG writer available");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "failed to save PNG: " + this.dataPath, e);
        }
    }

    /**
     * 現在の描画対象をSVGとして保存する。拡張子 {@code .svg} が
     * 無ければ付ける。既存のペインタはそのまま使える。
     *
     * <p>表画像を書き出す {@link #saveImageAsPng(String)} と違い、
     * こちらは {@code g2} をSVG記録用の Graphics2D へ一時的に
     * 差し替えて {@link #render()} を再実行する。そのため
     * {@code render()} は、呼ばれるたびに同じ描画を行う
     * （計算を進めるなどの副作用を持たない）ことが前提である。
     * 差し替え前の {@code g2} の状態（座標変換、クリップ、フォント、
     * 色、線幅、レンダリングヒント）はSVG側へ引き継がれる。
     * 終了後は元の {@code g2} へ戻し、SVG用 Graphics2D は破棄する。
     * 表裏画像とその Graphics2D の対応は変わらない
     * （{@code render()} の中で {@link #swap()} するペインタでも同じ）。
     * 描画スレッドが {@code render()} や {@link #swap()} を実行している
     * 最中に呼んではならない。</p>
     *
     * <p>描画命令1件がSVG要素1件になるため、粒子や要素の数だけ
     * 要素数が増え、ファイルも大きくなる。目安はREADMEの
     * 「SVG出力」を参照すること。フォントは埋め込まないため、
     * 文字は表示側のフォントで描かれる。</p>
     *
     * <p>Apache Batik は optional 依存であり、SVGを使わない利用側には
     * 引き継がれない。SVGを使う利用側は、自分の {@code pom.xml} に
     * 次の依存を追加すること。</p>
     *
     * <pre>{@code
     * <dependency>
     *     <groupId>org.apache.xmlgraphics</groupId>
     *     <artifactId>batik-svggen</artifactId>
     *     <version>1.20</version>
     * </dependency>
     * }</pre>
     *
     * @param dataPath 保存先パス
     * @throws IllegalStateException Batik がクラスパスに無い場合
     * @throws UncheckedIOException 保存に失敗した場合
     */
    public void saveImageAsSvg(String dataPath) {
        if (dataPath.endsWith(".svg")) {
            this.dataPath = dataPath;
        } else {
            this.dataPath = dataPath + ".svg";
        }
        try {
            NvSvgExporter.save(this, this.dataPath);
        } catch (NoClassDefFoundError e) {
            throw new IllegalStateException(
                    "SVG output requires Apache Batik, which is an"
                            + " optional dependency of NumViz and is not"
                            + " on the classpath (missing class: "
                            + e.getMessage() + "). Add the following to"
                            + " your pom.xml:\n"
                            + "<dependency>\n"
                            + "    <groupId>org.apache.xmlgraphics</groupId>\n"
                            + "    <artifactId>batik-svggen</artifactId>\n"
                            + "    <version>1.20</version>\n"
                            + "</dependency>",
                    e);
        }
    }

    /**
     * SVG出力用に裏画像用 {@code g2} を差し替え、元のものを返す。
     * 復旧は {@link #endSvgRender(Graphics2D, Graphics2D)} で行う。
     */
    Graphics2D beginSvgRender(Graphics2D svgG2) {
        Graphics2D original = g2;
        g2 = svgG2;
        return original;
    }

    /**
     * {@link #beginSvgRender(Graphics2D)} の差し替えを元へ戻す。
     * {@code render()} の中で {@link #swap()} が呼ばれた場合は、
     * SVG用 Graphics2D が表側へ移り、表裏画像も入れ替わっているため、
     * 画像の入れ替えも含めて差し替え前の対応へ戻す。
     * SVG用 Graphics2D の破棄は呼び出し側（NvSvgExporter）が行う。
     */
    void endSvgRender(Graphics2D svgG2, Graphics2D original) {
        if (g2 == svgG2) {
            g2 = original;
        } else if (frontG2 == svgG2) {
            BufferedImage tmpImage = frontImage;
            frontImage = backImage;
            backImage = tmpImage;
            frontG2 = g2;
            g2 = original;
        }
    }

    /** 物理座標を画素座標へ変換する。丸めは四捨五入で、負の座標でも向きは変わらない。 */
    public int[] getXY(double x, double y) {
        int xc = xOffset + (int) Math.round(scale * x);
        int yc = yOffset - (int) Math.round(scale * y);
        return new int[]{xc, yc};
    }

}
