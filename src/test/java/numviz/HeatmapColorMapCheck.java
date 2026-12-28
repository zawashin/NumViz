package numviz;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import numviz.ColorMap;
import numviz.HeatmapColorMap;
import numviz.HeatmapColorMap16;
import numviz.HeatmapColorMap256;
import numviz.HeatmapColorMap8;
import numviz.Rgb8bit;
import numviz.RgbNbit;

/**
 * HeatmapColorMap8 / 16 / 256 の不変条件テスト。
 * 失敗時は AssertionError で終了し、合格時は測定値を表示する。
 */
public class HeatmapColorMapCheck {

    private static int checks = 0;

    public static void main(String[] args) {
        checkMap(new HeatmapColorMap8(), 8, 0);
        checkMap(new HeatmapColorMap16(), 16, 0);
        checkMap(new HeatmapColorMap256(), 256, 6);
        compareWithRgb();
        System.out.println("ALL TESTS PASSED (" + checks + " checks)");
    }

    private static void checkMap(HeatmapColorMap map, int n,
                                 int expectedRepairs) {
        String name = map.getClass().getSimpleName();

        // 段階数と表の長さ
        assertEq(name + " getNumColors", map.getNumColors(), n);
        assertEq(name + " colors.length", map.getColors().length, n + 2);
        assertEq(name + " repairs", map.getQuantizationRepairCount(),
                expectedRepairs);

        // 端点（制御点の両端そのもの）
        assertColor(name + " first", map.getColor(0), 0x44, 0x01, 0x54);
        assertColor(name + " last", map.getColor(n - 1), 0xFD, 0xE7, 0x25);

        // 末尾2枠の白・黒と getWhite/getBlack の整合
        assertColor(name + " getWhite", map.getWhite(), 255, 255, 255);
        assertColor(name + " getBlack", map.getBlack(), 0, 0, 0);
        assertTrue(name + " getColor(n)==white",
                map.getColor(n).equals(map.getWhite()));
        assertTrue(name + " getColor(n+1)==black",
                map.getColor(n + 1).equals(map.getBlack()));

        // blue/green/red は各成分が最も優位な色（再計算して照合）
        assertTrue(name + " getBlue is most blue-dominant",
                map.getBlue().equals(map.getColor(mostDominant(map, 2))));
        assertTrue(name + " getGreen is most green-dominant",
                map.getGreen().equals(map.getColor(mostDominant(map, 1))));
        assertTrue(name + " getRed is most red-dominant",
                map.getRed().equals(map.getColor(mostDominant(map, 0))));
        assertTrue(name + " blue dominance > 0",
                dominance(map.getBlue(), 2) > 0);
        assertTrue(name + " green dominance > 0",
                dominance(map.getGreen(), 1) > 0);
        assertTrue(name + " red dominance > 0",
                dominance(map.getRed(), 0) > 0);

        // 重複なし、明度（OKLab L）・相対輝度・グレースケールの狭義単調性
        Set<Integer> seen = new HashSet<>();
        double minDL = Double.MAX_VALUE;
        double minDE = Double.MAX_VALUE;
        double maxDE = 0.0;
        double sumDE = 0.0;
        for (int i = 0; i < n; i++) {
            Color c = map.getColor(i);
            seen.add(c.getRGB());
            if (i > 0) {
                Color prev = map.getColor(i - 1);
                double dL = oklabL(c) - oklabL(prev);
                minDL = Math.min(minDL, dL);
                assertTrue(name + " L increasing at " + i, dL > 0.0);
                assertTrue(name + " luminance increasing at " + i,
                        luminance(c) > luminance(prev));
                assertTrue(name + " gray increasing at " + i,
                        gray601(c) > gray601(prev));
                double dE = oklabDistance(prev, c);
                minDE = Math.min(minDE, dE);
                maxDE = Math.max(maxDE, dE);
                sumDE += dE;
            }
        }
        assertEq(name + " distinct colors", seen.size(), n);

        // 範囲外添字は基底仕様どおり例外
        assertThrows(name + " getColor(-1)", () -> map.getColor(-1));
        assertThrows(name + " getColor(n+2)", () -> map.getColor(n + 2));

        // 色覚シミュレーション（Machado et al. 2009、重症度1.0）
        // 8・16段階では順序と区別が保たれることを要求する。
        // 256段階は隣接色が融合しうるため測定値の表示のみとする。
        StringBuilder cvd = new StringBuilder();
        for (int type = 0; type < 3; type++) {
            int distinct = 0;
            int lDecreases = 0;
            Set<Integer> simSeen = new HashSet<>();
            double prevL = -1.0;
            for (int i = 0; i < n; i++) {
                Color sim = simulateCvd(map.getColor(i), type);
                simSeen.add(sim.getRGB());
                double l = oklabL(sim);
                if (l <= prevL) {
                    lDecreases++;
                }
                prevL = l;
            }
            distinct = simSeen.size();
            cvd.append(String.format(" %s:distinct=%d,Ldec=%d",
                    CVD_NAMES[type], distinct, lDecreases));
            if (n <= 16) {
                assertEq(name + " CVD distinct " + CVD_NAMES[type],
                        distinct, n);
                assertEq(name + " CVD L decreases " + CVD_NAMES[type],
                        lDecreases, 0);
            }
        }

        System.out.printf(
                "%s: n=%d first=%s last=%s blue=%s green=%s red=%s%n"
                        + "  L %.4f->%.4f minDL=%.6f dE min/mean/max="
                        + "%.4f/%.4f/%.4f gray %.1f->%.1f repairs=%d%n"
                        + "  CVD%s%n",
                name, n, hex(map.getColor(0)), hex(map.getColor(n - 1)),
                hex(map.getBlue()), hex(map.getGreen()), hex(map.getRed()),
                oklabL(map.getColor(0)), oklabL(map.getColor(n - 1)), minDL,
                minDE, sumDE / (n - 1), maxDE,
                gray601(map.getColor(0)), gray601(map.getColor(n - 1)),
                map.getQuantizationRepairCount(), cvd);
        if (n <= 16) {
            StringBuilder sb = new StringBuilder("  colors:");
            for (int i = 0; i < n; i++) {
                sb.append(' ').append(hex(map.getColor(i)));
            }
            System.out.println(sb);
        }
    }

    /** 既存 Rgb 系との明度単調性の比較（測定値の表示と方向の確認）。 */
    private static void compareWithRgb() {
        for (ColorMap map : new ColorMap[] {
                new RgbNbit(3), new RgbNbit(4), new Rgb8bit() }) {
            int n = map.getNumColors();
            int decreases = 0;
            double prevL = oklabL(map.getColor(0));
            for (int i = 1; i < n; i++) {
                double l = oklabL(map.getColor(i));
                if (l <= prevL) {
                    decreases++;
                }
                prevL = l;
            }
            System.out.printf("%s: n=%d L non-increasing steps=%d/%d%n",
                    map.getClass().getSimpleName()
                            + (map instanceof RgbNbit ? "(n=" + n + ")" : ""),
                    n, decreases, n - 1);
            assertTrue("Rgb L is not monotonic (n=" + n + ")",
                    decreases > 0);
        }
    }

    // --- 補助 ---

    private static int mostDominant(ColorMap map, int channel) {
        int best = 0;
        int bestDominance = Integer.MIN_VALUE;
        for (int i = 0; i < map.getNumColors(); i++) {
            int d = dominance(map.getColor(i), channel);
            if (d > bestDominance) {
                bestDominance = d;
                best = i;
            }
        }
        return best;
    }

    private static int dominance(Color c, int channel) {
        int[] rgb = {c.getRed(), c.getGreen(), c.getBlue()};
        return rgb[channel]
                - Math.max(rgb[(channel + 1) % 3], rgb[(channel + 2) % 3]);
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X",
                c.getRed(), c.getGreen(), c.getBlue());
    }

    private static double gray601(Color c) {
        return 0.299 * c.getRed() + 0.587 * c.getGreen()
                + 0.114 * c.getBlue();
    }

    private static double srgbToLinear(double c) {
        return (c <= 0.04045) ? c / 12.92
                : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static double luminance(Color c) {
        return 0.2126 * srgbToLinear(c.getRed() / 255.0)
                + 0.7152 * srgbToLinear(c.getGreen() / 255.0)
                + 0.0722 * srgbToLinear(c.getBlue() / 255.0);
    }

    private static double[] oklab(Color c) {
        double r = srgbToLinear(c.getRed() / 255.0);
        double g = srgbToLinear(c.getGreen() / 255.0);
        double b = srgbToLinear(c.getBlue() / 255.0);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g
                + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g
                + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g
                + 0.6299787005 * b);
        return new double[] {
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s,
        };
    }

    private static double oklabL(Color c) {
        return oklab(c)[0];
    }

    private static double oklabDistance(Color a, Color b) {
        double[] x = oklab(a);
        double[] y = oklab(b);
        double dx = x[0] - y[0];
        double dy = x[1] - y[1];
        double dz = x[2] - y[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static final String[] CVD_NAMES = {
        "protanopia", "deuteranopia", "tritanopia",
    };

    /** Machado, Oliveira & Fernandes (2009) の行列（重症度1.0、sRGB値に適用）。 */
    private static final double[][][] CVD_MATRICES = {
        {{0.152286, 1.052583, -0.204868},
         {0.114503, 0.786281, 0.099216},
         {-0.003882, -0.048116, 1.051998}},
        {{0.367322, 0.860646, -0.227968},
         {0.280085, 0.672501, 0.047413},
         {-0.011820, 0.042940, 0.968881}},
        {{1.255528, -0.076749, -0.178779},
         {-0.078411, 0.930809, 0.147602},
         {0.004733, 0.691367, 0.303900}},
    };

    private static Color simulateCvd(Color c, int type) {
        double[][] m = CVD_MATRICES[type];
        int[] in = {c.getRed(), c.getGreen(), c.getBlue()};
        int[] out = new int[3];
        for (int row = 0; row < 3; row++) {
            double v = m[row][0] * in[0] + m[row][1] * in[1]
                    + m[row][2] * in[2];
            out[row] = Math.max(0, Math.min(255, (int) Math.round(v)));
        }
        return new Color(out[0], out[1], out[2]);
    }

    private static void assertTrue(String label, boolean condition) {
        checks++;
        if (!condition) {
            throw new AssertionError("FAILED: " + label);
        }
    }

    private static void assertEq(String label, int actual, int expected) {
        checks++;
        if (actual != expected) {
            throw new AssertionError("FAILED: " + label
                    + " expected=" + expected + " actual=" + actual);
        }
    }

    private static void assertColor(String label, Color actual,
                                    int r, int g, int b) {
        checks++;
        if (actual.getRed() != r || actual.getGreen() != g
                || actual.getBlue() != b) {
            throw new AssertionError("FAILED: " + label + " expected=#"
                    + String.format("%02X%02X%02X", r, g, b)
                    + " actual=" + hex(actual));
        }
    }

    private static void assertThrows(String label, Runnable action) {
        checks++;
        try {
            action.run();
        } catch (ArrayIndexOutOfBoundsException expected) {
            return;
        }
        throw new AssertionError("FAILED: " + label
                + " did not throw ArrayIndexOutOfBoundsException");
    }
}
