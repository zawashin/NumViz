package numviz.sample;

import numviz.FrenchCoolWarm8bit;
import numviz.NvPanel;

import javax.swing.*;

/**
 * @author shin
 */
public class FrenchCoolWarm8bitSample {

    /**
     * @param args
     */
    static void main(String[] args) {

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
            NvPanel<Void> panel = new NvPanel<>(new ColorSamplePainter(800, 600, new FrenchCoolWarm8bit()));
            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setTitle("Rainbow8bit Colors");
            frame.setContentPane(panel);  // add(panel) より明確
            frame.pack();                 // ★ preferredSize を反映
            frame.setResizable(false);    // ★ 変形不可
            frame.setLocationRelativeTo(null); // 画面中央
            frame.setVisible(true);
            panel.render();
            panel.saveImageAsPng("FrenchCoolWarm8bitSample");
        });
    }
}
