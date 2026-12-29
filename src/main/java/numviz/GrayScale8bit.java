package numviz;

import java.awt.*;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public class GrayScale8bit extends ColorMap {

    public GrayScale8bit() {
        numColors = 256;
        colors = new Color[numColors + 2];
        white = numColors;
        black = numColors + 1;
        // 全色で成分が等しく優位成分が無いため、blue / green / red は
        // ThreePointColorMap の黒→灰→白系と同じく先頭（黒）を指す。
        blue = 0;
        green = 0;
        red = 0;

        for (int i = 0; i < numColors; i++) {
            // Interpolate RGB values
            int r = i;
            int g = i;
            int b = i;
            colors[i] = new Color(r, g, b);
        }
        colors[white] = new Color(255, 255, 255);
        colors[black] = new Color(0, 0, 0);
    }
}
