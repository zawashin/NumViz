package numviz;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.Locale;

/**
 * 値から NumViz の {@link ColorMap} の添字への変換。
 *
 * <p>NumViz の ColorMap には値から色を引く API、値域、範囲外・NaN の
 * 扱いが無いため、その変換は描画側（本クラス）の責任として明示する。
 * 仕様は次のとおりである。</p>
 *
 * <ul>
 *   <li>正規化: {@code t = (value - min) / (max - min)}。
 *       {@code max <= min} の場合は {@code t = 0} とする。</li>
 *   <li>範囲外: {@code t} を [0, 1] に切り取る（下限未満は添字0、
 *       上限超過は添字 {@code numColors - 1}）。+Infinity は上限、
 *       -Infinity は下限として扱う。</li>
 *   <li>添字: {@code round(t * (numColors - 1))}。有効範囲は
 *       0..numColors-1 で、末尾の白・黒枠（添字 numColors 以上）は
 *       使わない。</li>
 *   <li>NaN: 色表に無いマゼンタで描き、異常値であることを見分けられる
 *       ようにする。</li>
 * </ul>
 *
 * <p>カラーバー自体も NumViz には部品が無いため本クラスで描くが、
 * 色は ColorMap の表をそのまま使う。</p>
 */
public final class NvColorScale {

    private NvColorScale() {
    }

    /**
     * 既定の色表。本人の指定により {@link BlueGreenRedColorMap256}
     * （青→シアン→緑→黄→赤）を既定とし、システムプロパティ
     * {@code -Dnumviz.colormap=...} で次の色表を選択できる。
     * 未知の値は既定に倒す。
     *
     * <ul>
     *   <li>{@code bluegreenred256}（既定）: 青→シアン→緑→黄→赤</li>
     *   <li>{@code blackgraywhite256}: 黒→灰→白</li>
     *   <li>{@code darkblueoffwhitedarkred256}:
     *       濃い青→オフホワイト→濃い赤（符号付き量の発散型）</li>
     *   <li>{@code heatmap256}: viridis系（暗い紫→黄、明度が単調）</li>
     * </ul>
     */
    public static ColorMap defaultColorMap() {
        String name = System.getProperty("numviz.colormap",
                "bluegreenred256");
        if ("blackgraywhite256".equalsIgnoreCase(name)) {
            return new BlackGrayWhiteColorMap256();
        }
        if ("darkblueoffwhitedarkred256".equalsIgnoreCase(name)) {
            return new DarkBlueOffWhiteDarkRedColorMap256();
        }
        if ("heatmap256".equalsIgnoreCase(name)) {
            return new HeatmapColorMap256();
        }
        return new BlueGreenRedColorMap256();
    }

    /** 値に対応する色。NaN はマゼンタ。 */
    public static Color color(ColorMap map, double value, double min, double max) {
        if (Double.isNaN(value)) {
            return Color.MAGENTA;
        }
        return map.getColor(index(map, value, min, max));
    }

    /** 値に対応する添字 0..numColors-1。NaN は -1。 */
    public static int index(ColorMap map, double value, double min, double max) {
        if (Double.isNaN(value)) {
            return -1;
        }
        double t = (max > min) ? (value - min) / (max - min) : 0.0;
        if (t < 0.0) {
            t = 0.0;
        } else if (t > 1.0) {
            t = 1.0;
        }
        return (int) Math.round(t * (map.getNumColors() - 1));
    }

    /**
     * 横向きカラーバーを描く。左端が min、右端が max に対応する。
     * 同じ色が連続する列は1つの矩形にまとめて描くため、描画結果は
     * 1列ずつ描く場合と同一で、矩形の数は色表の段数以下になる
     * （SVG出力時の要素数を抑えるため）。
     */
    public static void drawColorBar(Graphics2D g2, ColorMap map,
                             int x, int y, int width, int height) {
        if (width > 0) {
            int runStart = 0;
            int runIndex = colorIndexAt(map, 0, width);
            for (int i = 1; i < width; i++) {
                int idx = colorIndexAt(map, i, width);
                if (idx != runIndex) {
                    g2.setColor(map.getColor(runIndex));
                    g2.fillRect(x + runStart, y, i - runStart, height);
                    runStart = i;
                    runIndex = idx;
                }
            }
            g2.setColor(map.getColor(runIndex));
            g2.fillRect(x + runStart, y, width - runStart, height);
        }
        g2.setColor(Color.BLACK);
        g2.drawRect(x, y, width, height);
    }

    private static int colorIndexAt(ColorMap map, int i, int width) {
        double t = (width > 1) ? (double) i / (width - 1) : 0.0;
        return (int) Math.round(t * (map.getNumColors() - 1));
    }

    /**
     * 目盛りと数値ラベル付きの横向きカラーバーを描く。
     * 左端が {@code min}、右端が {@code max} に対応し、
     * {@code numTicks} 個の目盛りを等間隔に置く（両端を含む）。
     * 目盛りはバーの下へ4画素、ラベルはその下に現在のフォントで
     * 黒で描くため、バーの下にフォントの高さ＋8画素程度の
     * 空きを確保すること。単位は呼び出し側で描く。
     *
     * @param numTicks 目盛りの数。2以上であること
     * @throws IllegalArgumentException {@code numTicks < 2}、
     *         または {@code min}、{@code max} が有限でない場合
     */
    public static void drawColorBarWithTicks(Graphics2D g2, ColorMap map,
                             int x, int y, int width, int height,
                             double min, double max, int numTicks) {
        if (numTicks < 2) {
            throw new IllegalArgumentException(
                    "numTicks must be >= 2: " + numTicks);
        }
        if (!Double.isFinite(min) || !Double.isFinite(max)) {
            throw new IllegalArgumentException(
                    "min and max must be finite: " + min + ", " + max);
        }
        drawColorBar(g2, map, x, y, width, height);
        FontMetrics fm = g2.getFontMetrics();
        int tickTop = y + height;
        int labelBaseline = tickTop + 4 + fm.getAscent();
        g2.setColor(Color.BLACK);
        for (int i = 0; i < numTicks; i++) {
            double t = (double) i / (numTicks - 1);
            int tx = x + (int) Math.round(t * width);
            double value = min + t * (max - min);
            g2.drawLine(tx, tickTop, tx, tickTop + 4);
            String label = formatTick(value);
            int labelX = tx - fm.stringWidth(label) / 2;
            g2.drawString(label, labelX, labelBaseline);
        }
    }

    /**
     * 目盛りラベルの文字列。有効数字4桁で、末尾の0は落とす。
     * 例: {@code 0}、{@code 0.25}、{@code -1.5}、{@code 1200}、
     * {@code 1.235e-05}。
     */
    public static String formatTick(double value) {
        if (value == 0.0) {
            return "0";
        }
        String s = String.format(Locale.ROOT, "%.4g", value);
        int e = s.indexOf('e');
        String mantissa = (e >= 0) ? s.substring(0, e) : s;
        String exponent = (e >= 0) ? s.substring(e) : "";
        if (mantissa.contains(".")) {
            mantissa = mantissa.replaceAll("0+$", "")
                    .replaceAll("\\.$", "");
        }
        return mantissa + exponent;
    }
}
