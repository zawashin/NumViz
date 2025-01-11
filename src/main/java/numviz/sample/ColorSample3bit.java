package numviz.sample;

import numviz.Rainbow3Bit;
import numviz.NvFrame;

/**
 * @author shin
 */
public class ColorSample3bit {

    /**
     * @param args
     */
    public static void main(String[] args) {
        NvFrame frame = new NvFrame(new ColorSamplePainter(800, 600, null, new Rainbow3Bit()));
        frame.setTitle("3bit Colors");
        frame.setVisible(true);
        frame.saveImageAsPng("Rainbow3bit");
    }
}
