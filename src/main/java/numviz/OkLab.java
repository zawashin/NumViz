package numviz;

/**
 * sRGB と OKLab 色空間の変換（Björn Ottosson の定義）。
 * {@link HeatmapColorMap} と {@link ThreePointColorMap} で共有する。
 */
final class OkLab {

    private OkLab() {
    }

    static double srgbToLinear(double c) {
        return (c <= 0.04045) ? c / 12.92
                : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int linearToSrgb255(double c) {
        double clamped = Math.max(0.0, Math.min(1.0, c));
        double v = (clamped <= 0.0031308) ? 12.92 * clamped
                : 1.055 * Math.pow(clamped, 1.0 / 2.4) - 0.055;
        return (int) Math.round(v * 255.0);
    }

    static double[] srgbToOklab(int[] c) {
        double r = srgbToLinear(c[0] / 255.0);
        double g = srgbToLinear(c[1] / 255.0);
        double b = srgbToLinear(c[2] / 255.0);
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

    static int[] oklabToSrgb(double[] lab) {
        double l = lab[0] + 0.3963377774 * lab[1] + 0.2158037573 * lab[2];
        double m = lab[0] - 0.1055613458 * lab[1] - 0.0638541728 * lab[2];
        double s = lab[0] - 0.0894841775 * lab[1] - 1.2914855480 * lab[2];
        l = l * l * l;
        m = m * m * m;
        s = s * s * s;
        double r = +4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
        double g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
        double b = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s;
        return new int[] {
            linearToSrgb255(r), linearToSrgb255(g), linearToSrgb255(b),
        };
    }
}
