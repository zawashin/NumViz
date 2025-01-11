package numviz;

import javax.swing.*;
import java.awt.*;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */

public class NvFrame extends JFrame {

    protected JPanel panel;
    protected JLabel label;
    protected NvPainter painter;
    protected Image bufferedImage;

    public NvFrame(NvPainter painter) {
        super(); //Sets the title
        this.painter = painter;
        this.bufferedImage = painter.getBufferedImage();
        String os = System.getProperty("os.name");
        if (os != null && os.startsWith("Mac OS X")) {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
        }
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));//Has FlowLayout by default but added it anyway
        label = new JLabel();
        label.setIcon(new ImageIcon(bufferedImage));
        panel.add(label); //Adds Label to Panel
        add(panel); //Adds Panel with all comps to frame
        pack();

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }
    }

    public JLabel getLabel() {
        return label;
    }

    public void repaintLabel() {
        Graphics graphics = bufferedImage.getGraphics();
        painter.clear(graphics);
        painter.paint(graphics);
        label.repaint();
        graphics.dispose();
    }

    @Override
    public void paint(Graphics g) {
        Graphics graphics = bufferedImage.getGraphics();
        painter.clear(graphics);
        painter.paint(graphics);
        label.repaint();
        graphics.dispose();
    }

    @Override
    public void repaint() {
        Graphics graphics = bufferedImage.getGraphics();
        painter.clear(graphics);
        painter.paint(graphics);
        label.repaint();
        graphics.dispose();
    }

    @Override
    public void update(Graphics g) {
        label.repaint();
    }

    public void saveImageAsPng(String filePath) {
        painter.saveImageAsPng(filePath);
    }

}

