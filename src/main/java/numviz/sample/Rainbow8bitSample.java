package numviz.sample;

import numviz.NvFrame;

/**
 * @author shin
 */
public class Rainbow8bitSample {

    /**
     * @param args
     */
    public static void main(String[] args) {
        NvFrame frame = new NvFrame(new ColorSamplePainter(800, 600, null));
        frame.setTitle("Rainbow8bit Colors");
        frame.setVisible(true);
        frame.saveImageAsPng("Rainbow8bit");
    }
}
