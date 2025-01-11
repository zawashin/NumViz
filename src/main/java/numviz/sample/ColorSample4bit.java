package numviz.sample;

import numviz.Rainbow4Bit;
import numviz.NvFrame;

/**
 * @author shin
 */
public class ColorSample4bit {

    /**
     * @param args
     */
    public static void main(String[] args) {
        NvFrame frame = new NvFrame(new ColorSamplePainter(800, 600, null, new Rainbow4Bit()));
        frame.setTitle("Rainbow 4bit Colors");
        frame.setVisible(true);
        frame.saveImageAsPng("Rainbow4bit");
    }
}
