package numviz;

import java.awt.Color;

/** Checks value-to-color conversion. */
public final class NvColorScaleCheck {
    private NvColorScaleCheck() {
    }

    public static void main(String[] args) {
        ColorMap map = NvColorScale.defaultColorMap();
        require(NvColorScale.index(map, 0.0, 0.0, 1.0) == 0, "min index");
        require(NvColorScale.index(map, 1.0, 0.0, 1.0)
                == map.getNumColors() - 1, "max index");
        require(NvColorScale.index(map, -1.0, 0.0, 1.0) == 0, "clamp low");
        require(NvColorScale.index(map, 2.0, 0.0, 1.0)
                == map.getNumColors() - 1, "clamp high");
        require(NvColorScale.index(map, Double.NaN, 0.0, 1.0) == -1,
                "NaN index");
        require(Color.MAGENTA.equals(
                NvColorScale.color(map, Double.NaN, 0.0, 1.0)), "NaN color");
        require("0".equals(NvColorScale.formatTick(0.0)), "tick 0");
        require("0.25".equals(NvColorScale.formatTick(0.25)), "tick 0.25");
        require("-1.5".equals(NvColorScale.formatTick(-1.5)), "tick -1.5");
        require("1200".equals(NvColorScale.formatTick(1200.0)), "tick 1200");
        require("1.235e-05".equals(NvColorScale.formatTick(0.000012345)),
                "tick small");
        require("100".equals(NvColorScale.formatTick(100.0)), "tick 100");

        // 目盛り付きカラーバーが描けること（例外が出ないこと）
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(
                        320, 80, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = img.createGraphics();
        NvColorScale.drawColorBarWithTicks(
                g2, map, 20, 10, 280, 16, -1.0, 1.0, 5);
        g2.dispose();
        boolean tickDrawn = false;
        for (int px = 0; px < 320 && !tickDrawn; px++) {
            for (int py = 27; py < 80; py++) {
                if ((img.getRGB(px, py) >>> 24) != 0) {
                    tickDrawn = true;
                    break;
                }
            }
        }
        require(tickDrawn, "ticks drawn below bar");

        System.out.println("NvColorScaleCheck: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
