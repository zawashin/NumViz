package numviz.sample;/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import numviz.NvPainter;
import numviz.ColorMap;

import java.awt.*;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public class ColorSamplePainter extends NvPainter {

    /**
     *
     */
    public ColorSamplePainter(int width, int height, Object model) {
        super(width, height, model);
    }

    /**
     *
     */
    public ColorSamplePainter(int width, int height, Object model, ColorMap colorMap) {
        super(width, height, model, colorMap);
    }

    /**
     *
     */
    @Override
    public void paint(Graphics g) {

        double level = colorMap.getNumColors();
        for (int i = 0; i < level; i++) {
            int dw = (int) (width / level + 0.5) + 1;
            g.setColor(colorMap.getColor(i));
            g.fillRect((int) (i * width / level), 0, dw, height);
        }
        g.setColor(colorMap.getWhite());
        //g.drawLine(0, 0, width, height);
    }
}
