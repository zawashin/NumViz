package numviz.sample;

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
import numviz.FrenchCoolWarm256;
import numviz.GrayScale8bit;
import numviz.HeatmapColorMap16;
import numviz.HeatmapColorMap256;
import numviz.HeatmapColorMap8;
import numviz.NvPainter;
import numviz.NvPanel;
import numviz.Rgb3bit;
import numviz.Rgb4bit;
import numviz.Rgb8bit;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.List;

/**
 * 全ColorMapクラスをカラーバー一覧として描画し、PNGへ保存する。
 * 既存サンプル（Color8bitSampleなど）と同じく、ウィンドウ表示と
 * PNG保存の両方を行う。ヘッドレス環境ではPNG保存のみ行う。
 *
 * <p>実行例:
 * <pre>
 *   mvn test-compile
 *   java -cp target/classes:target/test-classes numviz.sample.AllColorMapsSample
 * </pre>
 * PNGはカレントディレクトリの AllColorMaps.png へ保存される。
 */
public class AllColorMapsSample {

    /** 描画対象の全ColorMap（具象クラスのみ）。 */
    static List<ColorMap> allColorMaps() {
        return List.of(
                new Rgb3bit(),
                new Rgb4bit(),
                new Rgb8bit(),
                new GrayScale8bit(),
                new FrenchCoolWarm256(),
                new HeatmapColorMap8(),
                new HeatmapColorMap16(),
                new HeatmapColorMap256(),
                new BlueGreenRedColorMap8(),
                new BlueGreenRedColorMap16(),
                new BlueGreenRedColorMap256(),
                new BlackGrayWhiteColorMap8(),
                new BlackGrayWhiteColorMap16(),
                new BlackGrayWhiteColorMap256(),
                new DarkBlueOffWhiteDarkRedColorMap8(),
                new DarkBlueOffWhiteDarkRedColorMap16(),
                new DarkBlueOffWhiteDarkRedColorMap256());
    }

    static void main(String[] args) {
        List<ColorMap> colorMaps = allColorMaps();
        AllColorMapsPainter painter = new AllColorMapsPainter(colorMaps);

        if (GraphicsEnvironment.isHeadless()) {
            painter.render();
            painter.saveImageAsPng("AllColorMaps");
            System.out.println("saved AllColorMaps.png (" + colorMaps.size() + " color maps)");
            return;
        }

        if (System.getProperty("os.name").startsWith("Mac")) {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
        }
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception _) {
        }
        SwingUtilities.invokeLater(() -> {
            NvPanel<Void> panel = new NvPanel<>(painter);
            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setTitle("All ColorMaps");
            frame.setContentPane(panel);  // add(panel) より明確
            frame.pack();                 // ★ preferredSize を反映
            frame.setResizable(false);    // ★ 変形不可
            frame.setLocationRelativeTo(null); // 画面中央
            frame.setVisible(true);
            panel.render();
            panel.saveImageAsPng("AllColorMaps");
        });
    }

    /** 全ColorMapを、クラス名ラベル付きのカラーバー一覧として描画する。 */
    static class AllColorMapsPainter extends NvPainter<Void> {

        private static final int LABEL_WIDTH = 330;
        private static final int BAR_WIDTH = 640;
        private static final int ROW_HEIGHT = 36;
        private static final int MARGIN = 15;

        private final List<ColorMap> colorMaps;

        AllColorMapsPainter(List<ColorMap> colorMaps) {
            super(LABEL_WIDTH + BAR_WIDTH + 2 * MARGIN,
                    colorMaps.size() * ROW_HEIGHT + 2 * MARGIN,
                    null);
            this.colorMaps = colorMaps;
        }

        @Override
        public void render() {
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, width, height);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            for (int row = 0; row < colorMaps.size(); row++) {
                ColorMap colorMap = colorMaps.get(row);
                int y = MARGIN + row * ROW_HEIGHT;
                int barHeight = ROW_HEIGHT - 10;

                g2.setColor(Color.BLACK);
                String label = colorMap.getClass().getSimpleName()
                        + " (" + colorMap.getNumColors() + ")";
                g2.drawString(label, MARGIN, y + barHeight - 4);

                int level = colorMap.getNumColors();
                for (int i = 0; i < level; i++) {
                    int x0 = LABEL_WIDTH + (int) ((long) i * BAR_WIDTH / level);
                    int x1 = LABEL_WIDTH + (int) ((long) (i + 1) * BAR_WIDTH / level);
                    g2.setColor(colorMap.getColor(i));
                    g2.fillRect(x0, y, Math.max(1, x1 - x0), barHeight);
                }
                g2.setColor(Color.GRAY);
                g2.drawRect(LABEL_WIDTH, y, BAR_WIDTH, barHeight);
            }
            swap();
        }
    }
}
