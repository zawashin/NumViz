package numviz.sample;/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import numviz.ColorMap;
import numviz.NvPainter;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public class ColorSamplePainter extends NvPainter<Void> {

    /**
     *
     */
    public ColorSamplePainter(int width, int height) {
        super(width, height, null);
    }

    /**
     *
     */
    public ColorSamplePainter(int width, int height, ColorMap colorMap) {
        super(width, height, null, colorMap);
    }

    /**
     *
     */
    @Override
    public void render() {

        clear(g2);
        double level = colorMap.getNumColors();
        for (int i = 0; i < level; i++) {
            int dw = (int) (width / level + 0.5) + 1;
            g2.setColor(colorMap.getColor(i));
            g2.fillRect((int) (i * width / level), 0, dw, height);
        }
        g2.setColor(colorMap.getWhite());
        swap();
    }
}
