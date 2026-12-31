package numviz;

import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Swing frame hosting a NumViz painter. */
public class NvFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final transient NvPainter<?> painter;
    private final transient NvPanel<?> panel;

    public NvFrame(NvPainter<?> painter) {
        this.painter = painter;
        this.panel = new NvPanel<>(painter);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        add(panel);
        pack();
    }

    public void repaintLabel() {
        Runnable update = () -> {
            painter.render();
            painter.swap();
            panel.repaint();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }
}
