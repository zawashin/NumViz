package numviz;

import numviz.sample.NvSvgSamplePainter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * SVG出力（{@link NvPainter#saveImageAsSvg(String)}）の確認。
 * 実行には Batik（optional依存）がクラスパスにあることが必要である。
 * 引数で出力先ディレクトリを指定できる（省略時は一時ディレクトリ）。
 */
public final class NvSvgCheck {
    private NvSvgCheck() {
    }

    public static void main(String[] args) throws Exception {
        Path dir = (args.length > 0)
                ? Files.createDirectories(Path.of(args[0]))
                : Files.createTempDirectory("numviz-svg-check");

        NvSvgSamplePainter painter = new NvSvgSamplePainter(800, 600, 500);
        painter.render();
        painter.swap();
        painter.saveImageAsPng(dir.resolve("sample").toString());
        painter.saveImageAsSvg(dir.resolve("sample").toString());

        Path svg = dir.resolve("sample.svg");
        require(Files.exists(svg), "svg exists");
        require(Files.exists(dir.resolve("sample.png")), "png exists");
        String text = Files.readString(svg, StandardCharsets.UTF_8);
        require(text.contains("<svg"), "svg root element");
        require(text.contains("800"), "svg width");
        require(text.contains("600"), "svg height");
        require(text.contains("NumViz SVG sample"), "title text in svg");
        require(text.contains("<text"), "text elements in svg");
        require(text.contains(">-1<") || text.contains(">-1.0<"),
                "colorbar tick label -1 in svg");
        require(text.contains(">1<") || text.contains(">1.0<"),
                "colorbar tick label 1 in svg");
        require(text.contains(">value<"), "colorbar unit text in svg");
        long elements = java.util.regex.Pattern.compile("<[a-zA-Z]")
                .matcher(text).results().count();
        require(elements > 500, "svg elements > particle count: " + elements);
        System.out.println("NvSvgCheck: svg bytes=" + Files.size(svg)
                + " elements=" + elements);

        // SVG出力後も g2 が元に戻っており、通常描画とPNG保存ができること
        painter.render();
        painter.swap();
        painter.saveImageAsPng(dir.resolve("sample-after-svg").toString());
        long nonWhite = countNonWhite(dir.resolve("sample-after-svg.png"));
        require(nonWhite > 1000, "png after svg non-white: " + nonWhite);
        System.out.println("NvSvgCheck: png after svg non-white=" + nonWhite);

        // render() の中で swap() するペインタでも表裏が崩れないこと
        NvSvgSamplePainter swapping = new NvSvgSamplePainter(800, 600, 100);
        swapping.setSwapInRender(true);
        swapping.render();
        BufferedImage frontBefore = swapping.getBufferedImage();
        swapping.saveImageAsSvg(dir.resolve("swapping").toString());
        require(swapping.getBufferedImage() == frontBefore,
                "front image unchanged by svg output");
        swapping.render();
        swapping.saveImageAsPng(dir.resolve("swapping").toString());
        long swappingNonWhite = countNonWhite(dir.resolve("swapping.png"));
        require(swappingNonWhite > 1000,
                "swap-in-render png non-white: " + swappingNonWhite);
        System.out.println("NvSvgCheck: swap-in-render png non-white="
                + swappingNonWhite);

        System.out.println("NvSvgCheck: OK (output: " + dir + ")");
    }

    private static long countNonWhite(Path png) throws Exception {
        BufferedImage image = ImageIO.read(new File(png.toString()));
        require(image != null, "png readable: " + png);
        long count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0x00FFFFFF) != 0x00FFFFFF) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
