package numviz;

import javax.swing.*;
import java.awt.*;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */

public class NvPanel<T> extends JPanel {

    protected NvPainter<T> painter;

    public NvPanel(NvPainter<T> painter) {
        this.painter = painter;
        setPreferredSize(
                new Dimension(painter.getWidth(), painter.getHeight())
        );
        setDoubleBuffered(true); // 念のため
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(painter.getBufferedImage(), 0, 0, getWidth(), getHeight(),
                null);
    }

    public void saveImageAsPng(String filePath) {
        painter.saveImageAsPng(filePath);
    }

    /** 描画して再描画を要求する。 */
    public void render() {
        painter.render();
        repaint();
    }
}

