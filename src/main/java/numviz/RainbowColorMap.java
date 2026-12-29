package numviz;

import java.awt.Color;

/**
 * 虹色（青→水→緑→黄→赤）カラーマップの基底クラス。
 * 具体クラスは {@link Rgb3bit}（8色）、{@link Rgb4bit}（16色）、
 * {@link Rgb8bit}（256色）で、末尾はビット数である。
 *
 * <p>明度は単調でないため、定量的な値の比較には
 * {@link HeatmapColorMap} 系が向く。</p>
 */
public abstract class RainbowColorMap extends ColorMap {

    protected RainbowColorMap(int numColors) {
        this.numColors = numColors;
        colors = new Color[numColors + 2];
        blue = 0;
        green = numColors / 2;
        red = numColors - 1;
        white = numColors;
        black = numColors + 1;

        for (int i = 0; i < numColors; i++) {
            int r, g, b;
            double level = (double) i / (numColors - 1);
            double weighted = Math.cos(4.0 * Math.PI * level);
            int colVal = (int) ((-weighted / 2.0 + 0.5) * 256);
            if (level >= 0.75) { // 黄～赤
                r = 255;
                g = colVal;
                b = 0;
            } else if (level >= 0.5) { // 緑～黄
                r = colVal;
                g = 255;
                b = 0;
            } else if (level >= 0.25) { // 水～緑
                r = 0;
                g = 255;
                b = colVal;
            } else { // 青～水
                r = 0;
                g = colVal;
                b = 255;
            }
            colors[i] = new Color(r, g, b);
        }

        colors[white] = new Color(255, 255, 255);
        colors[black] = new Color(0, 0, 0);
    }
}
