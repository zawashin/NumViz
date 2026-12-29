/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package numviz;

import java.awt.*;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public abstract class ColorMap {
    protected int numColors;
    protected Color[] colors;
    protected int blue, green, red;
    protected int black, white;

    public int getNumColors() {
        return numColors;
    }

    /**
     * 色表のコピーを返す。戻り値を書き換えても本体には影響しない。
     * ループ内で毎回呼ぶとコピーの負荷が生じるため、繰り返し使う場合は
     * 呼び出し側で保持するか {@link #getColor(int)} を使うこと。
     */
    public Color[] getColors() {
        return colors.clone();
    }

    public Color getColor(int i) {
        return (colors[i]);
    }

    public Color getWhite() {
        return (colors[white]);
    }

    public Color getBlack() {
        return (colors[black]);
    }

    public Color getBlue() {
        return (colors[blue]);
    }

    public Color getGreen() {
        return (colors[green]);
    }

    public Color getRed() {
        return (colors[red]);
    }


    /**
     * 成分 channel（0=赤、1=緑、2=青）が他2成分に対して最も優位な
     * 色の添字。同点の場合は小さい添字を採る。blue / green / red
     * 添字の設定に使う。
     */
    protected static int mostDominant(int[][] rgb, int channel) {
        int best = 0;
        int bestDominance = Integer.MIN_VALUE;
        for (int i = 0; i < rgb.length; i++) {
            int other = Math.max(rgb[i][(channel + 1) % 3],
                                 rgb[i][(channel + 2) % 3]);
            int dominance = rgb[i][channel] - other;
            if (dominance > bestDominance) {
                bestDominance = dominance;
                best = i;
            }
        }
        return best;
    }
}
