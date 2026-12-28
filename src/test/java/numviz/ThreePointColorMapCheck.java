package numviz;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import numviz.BlackGrayWhiteColorMap16;
import numviz.BlackGrayWhiteColorMap256;
import numviz.BlackGrayWhiteColorMap8;
import numviz.BlueGreenRedColorMap16;
import numviz.BlueGreenRedColorMap256;
import numviz.BlueGreenRedColorMap8;
import numviz.ColorMap;
import numviz.DarkBlueOffWhiteDarkRedColorMap16;
import numviz.DarkBlueOffWhiteDarkRedColorMap256;
import numviz.DarkBlueOffWhiteDarkRedColorMap8;
import numviz.ThreePointColorMap;

/**
 * 制御点カラーマップ9クラス（青シアン緑黄赤・黒灰白・濃青オフ白濃赤 ×
 * 8/16/256段階）の不変条件テスト。
 * 失敗時は AssertionError で終了し、合格時は測定値を表示する。
 */
public class ThreePointColorMapCheck {

    private static int checks = 0;

    public static void main(String[] args) {
        // 青→緑→赤
        checkBlueGreenRed(new BlueGreenRedColorMap8(), 8);
        checkBlueGreenRed(new BlueGreenRedColorMap16(), 16);
        checkBlueGreenRed(new BlueGreenRedColorMap256(), 256);
        // 黒→灰→白
        checkBlackGrayWhite(new BlackGrayWhiteColorMap8(), 8);
        checkBlackGrayWhite(new BlackGrayWhiteColorMap16(), 16);
        checkBlackGrayWhite(new BlackGrayWhiteColorMap256(), 256);
        // 濃い青→オフホワイト→濃い赤
        checkDarkBlueOffWhiteDarkRed(
                new DarkBlueOffWhiteDarkRedColorMap8(), 8);
        checkDarkBlueOffWhiteDarkRed(
                new DarkBlueOffWhiteDarkRedColorMap16(), 16);
        checkDarkBlueOffWhiteDarkRed(
                new DarkBlueOffWhiteDarkRedColorMap256(), 256);
        System.out.println("ALL TESTS PASSED (" + checks + " checks)");
    }

    /** 全系統共通の確認。low/mid/high は制御点（sRGB）。 */
    private static void checkCommon(ThreePointColorMap map, int n,
                                    int[] low, int[] mid, int[] high) {
        String name = map.getClass().getSimpleName();

        // 段階数と表の長さ
        assertEq(name + " getNumColors", map.getNumColors(), n);
        assertEq(name + " colors.length", map.getColors().length, n + 2);

        // 端点は低・高制御点そのもの
        assertColor(name + " first", map.getColor(0),
                low[0], low[1], low[2]);
        assertColor(name + " last", map.getColor(n - 1),
                high[0], high[1], high[2]);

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

        // 色の重複なし（256段階を含む）
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < n; i++) {
            seen.add(map.getColor(i).getRGB());
        }
        assertEq(name + " distinct colors", seen.size(), n);

        // 中心の2色が中制御点を挟む:
        // 中制御点に最も近い色は中心2色のどちらかであり、
        // 中心2色はどちらも低・高制御点より中制御点に近い。
        Color midColor = new Color(mid[0], mid[1], mid[2]);
        int closest = 0;
        double closestDist = Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            double d = oklabDistance(map.getColor(i), midColor);
            if (d < closestDist) {
                closestDist = d;
                closest = i;
            }
        }
        assertTrue(name + " closest to mid is a center color (index="
                        + closest + ")",
                closest == n / 2 - 1 || closest == n / 2);
        for (int idx : new int[] {n / 2 - 1, n / 2}) {
            double dMid = oklabDistance(map.getColor(idx), midColor);
            assertTrue(name + " center[" + idx + "] nearer mid than low",
                    dMid < oklabDistance(map.getColor(idx),
                            new Color(low[0], low[1], low[2])));
            assertTrue(name + " center[" + idx + "] nearer mid than high",
                    dMid < oklabDistance(map.getColor(idx),
                            new Color(high[0], high[1], high[2])));
        }

        // 範囲外添字は基底仕様どおり例外
        assertThrows(name + " getColor(-1)", () -> map.getColor(-1));
        assertThrows(name + " getColor(n+2)", () -> map.getColor(n + 2));

        System.out.printf(
                "%s: n=%d first=%s center=%s/%s last=%s"
                        + " blue=%s green=%s red=%s%n",
                name, n, hex(map.getColor(0)),
                hex(map.getColor(n / 2 - 1)), hex(map.getColor(n / 2)),
                hex(map.getColor(n - 1)),
                hex(map.getBlue()), hex(map.getGreen()), hex(map.getRed()));
        if (n <= 16) {
            StringBuilder sb = new StringBuilder("  colors:");
            for (int i = 0; i < n; i++) {
                sb.append(' ').append(hex(map.getColor(i)));
            }
            System.out.println(sb);
        }
    }

    private static void checkBlueGreenRed(ThreePointColorMap map, int n) {
        checkCommon(map, n,
                new int[] {0x00, 0x00, 0xFF},
                new int[] {0x00, 0xFF, 0x00},
                new int[] {0xFF, 0x00, 0x00});
        String name = map.getClass().getSimpleName();
        // 低端は青優位、中央付近は緑優位、高端は赤優位
        assertTrue(name + " low is blue-dominant",
                dominance(map.getColor(0), 2) > 0);
        assertTrue(name + " center-low is green-dominant",
                dominance(map.getColor(n / 2 - 1), 1) > 0);
        assertTrue(name + " center-high is green-dominant",
                dominance(map.getColor(n / 2), 1) > 0);
        assertTrue(name + " high is red-dominant",
                dominance(map.getColor(n - 1), 0) > 0);
        assertTrue(name + " getBlue is low end",
                map.getBlue().equals(map.getColor(0)));
        assertTrue(name + " getRed is high end",
                map.getRed().equals(map.getColor(n - 1)));
        // 途中を明るくした5制御点版: t=0.25付近はシアン寄り、
        // t=0.75付近は黄寄りで、旧3制御点版の同位置
        // （#00AABF付近と #D0A800付近）より明度が高い
        int quarter = (int) Math.round(0.25 * (n - 1));
        int threeQuarter = (int) Math.round(0.75 * (n - 1));
        Color q = map.getColor(quarter);
        Color tq = map.getColor(threeQuarter);
        assertTrue(name + " quarter is cyan-ish " + hex(q),
                q.getGreen() >= 200 && q.getBlue() >= 200
                        && q.getRed() < 100);
        assertTrue(name + " three-quarter is yellow-ish " + hex(tq),
                tq.getRed() >= 200 && tq.getGreen() >= 200
                        && tq.getBlue() < 100);
        assertTrue(name + " quarter brighter than old #00AABF",
                oklabL(q) > oklabL(new Color(0x00, 0xAA, 0xBF)));
        assertTrue(name + " three-quarter brighter than old #D0A800",
                oklabL(tq) > oklabL(new Color(0xD0, 0xA8, 0x00)));
        System.out.printf("  %s quarter[%d]=%s L=%.4f (old 0.6763)"
                        + " three-quarter[%d]=%s L=%.4f (old 0.7462)%n",
                name, quarter, hex(q), oklabL(q),
                threeQuarter, hex(tq), oklabL(tq));
    }

    private static void checkBlackGrayWhite(ThreePointColorMap map, int n) {
        checkCommon(map, n,
                new int[] {0x00, 0x00, 0x00},
                new int[] {0x80, 0x80, 0x80},
                new int[] {0xFF, 0xFF, 0xFF});
        String name = map.getClass().getSimpleName();
        // 全色が純灰色で、明度（OKLab L）とグレースケール値が狭義単調
        double prevL = -1.0;
        double prevGray = -1.0;
        double minDL = Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            Color c = map.getColor(i);
            assertTrue(name + " pure gray at " + i,
                    c.getRed() == c.getGreen()
                            && c.getGreen() == c.getBlue());
            double l = oklabL(c);
            double gray = gray601(c);
            if (i > 0) {
                assertTrue(name + " L increasing at " + i, l > prevL);
                assertTrue(name + " gray increasing at " + i,
                        gray > prevGray);
                minDL = Math.min(minDL, l - prevL);
            }
            prevL = l;
            prevGray = gray;
        }
        // 優位成分が無いため blue/green/red 添字はすべて0（先頭の黒）
        assertTrue(name + " getBlue is first color",
                map.getBlue().equals(map.getColor(0)));
        assertTrue(name + " getGreen is first color",
                map.getGreen().equals(map.getColor(0)));
        assertTrue(name + " getRed is first color",
                map.getRed().equals(map.getColor(0)));
        System.out.printf("  %s L %.4f->%.4f minDL=%.6f%n",
                name, oklabL(map.getColor(0)),
                oklabL(map.getColor(n - 1)), minDL);
    }

    private static void checkDarkBlueOffWhiteDarkRed(
            ThreePointColorMap map, int n) {
        checkCommon(map, n,
                new int[] {0x1F, 0x3A, 0x93},
                new int[] {0xF7, 0xF3, 0xE8},
                new int[] {0xA5, 0x2A, 0x2A});
        String name = map.getClass().getSimpleName();
        // 明度は中央で最大（中心2色のどちらか）で、
        // 中央までは単調増加、中央からは単調減少
        int argmax = 0;
        for (int i = 1; i < n; i++) {
            if (oklabL(map.getColor(i)) > oklabL(map.getColor(argmax))) {
                argmax = i;
            }
        }
        assertTrue(name + " L max at center (index=" + argmax + ")",
                argmax == n / 2 - 1 || argmax == n / 2);
        for (int i = 1; i <= argmax; i++) {
            assertTrue(name + " L increasing to center at " + i,
                    oklabL(map.getColor(i)) > oklabL(map.getColor(i - 1)));
        }
        for (int i = argmax + 1; i < n; i++) {
            assertTrue(name + " L decreasing from center at " + i,
                    oklabL(map.getColor(i)) < oklabL(map.getColor(i - 1)));
        }
        // 低端は青優位、高端は赤優位
        assertTrue(name + " low is blue-dominant",
                dominance(map.getColor(0), 2) > 0);
        assertTrue(name + " high is red-dominant",
                dominance(map.getColor(n - 1), 0) > 0);
        System.out.printf("  %s L low=%.4f max=%.4f (index %d) high=%.4f%n",
                name, oklabL(map.getColor(0)),
                oklabL(map.getColor(argmax)), argmax,
                oklabL(map.getColor(n - 1)));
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
