package numviz.sample;

import numviz.CoolWarm8bit;
import numviz.NvFrame;

/**
 * @author shin
 */
public class CoolWarm8bitSample {

    /**
     * @param args
     */
    public static void main(String[] args) {
        NvFrame frame = new NvFrame(new ColorSamplePainter(800, 600, null, new CoolWarm8bit()));
        frame.setTitle("CoolWarm8bit Colors");
        frame.setVisible(true);
        frame.saveImageAsPng("CoolWarm8bit");
    }
}
