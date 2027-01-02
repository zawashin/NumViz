package numviz.sample;

import numviz.NvColorScale;
import numviz.NvPainter;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.util.Random;

/**
 * SVG出力の確認用サンプル。格子（メッシュ相当）、色付き粒子、
 * 目盛り・ラベル付きカラーバー、タイトル文字を含む。
 * 粒子配置は固定シードで毎回同じであり、{@code render()} は
 * 何度呼んでも同じ描画を行う。
 */
public class NvSvgSamplePainter extends NvPainter<Void> {

    private final int particleCount;
    private boolean swapInRender;

    public NvSvgSamplePainter(int width, int height, int particleCount) {
        super(width, height, null);
        this.particleCount = particleCount;
        fitBounds(-1.0, 1.0, -1.0, 1.0, 60);
    }

    /** render() の中で swap() するペインタの確認用。 */
    public void setSwapInRender(boolean swapInRender) {
        this.swapInRender = swapInRender;
    }

    @Override
    public void render() {
        clear(g2);

        // 格子と対角線（三角形メッシュ相当）
        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(new Color(180, 180, 180));
        for (int i = 0; i <= 10; i++) {
            double v = -1.0 + 0.2 * i;
            int[] a = getXY(v, -1.0);
            int[] b = getXY(v, 1.0);
            g2.drawLine(a[0], a[1], b[0], b[1]);
            int[] c = getXY(-1.0, v);
            int[] d = getXY(1.0, v);
            g2.drawLine(c[0], c[1], d[0], d[1]);
            if (i < 10) {
                int[] e = getXY(v, -1.0);
                int[] f = getXY(v + 0.2, 1.0);
                g2.drawLine(e[0], e[1], f[0], f[1]);
            }
        }

        // 粒子（色は x 座標に対応）
        Random random = new Random(42L);
        for (int i = 0; i < particleCount; i++) {
            double x = -0.95 + 1.9 * random.nextDouble();
            double y = -0.95 + 1.9 * random.nextDouble();
            int[] p = getXY(x, y);
            g2.setColor(NvColorScale.color(colorMap, x, -1.0, 1.0));
            g2.fillOval(p[0] - 3, p[1] - 3, 6, 6);
        }

        // タイトルと軸ラベル
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g2.drawString("NumViz SVG sample", 60, 32);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawString("x", width - 40, height / 2);
        g2.drawString("y", width / 2, 48);

        // 目盛り・ラベル付きカラーバー
        NvColorScale.drawColorBarWithTicks(g2, colorMap,
                80, height - 64, width - 160, 16, -1.0, 1.0, 5);
        g2.setColor(Color.BLACK);
        g2.drawString("value", width - 72, height - 50);

        if (swapInRender) {
            swap();
        }
    }
}
