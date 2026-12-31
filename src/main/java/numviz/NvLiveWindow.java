package numviz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * 計算と並列に最新スナップショットを描画するライブ表示ウィンドウ。
 *
 * <p>計算スレッドは不変スナップショットを {@link #publish(Object)} で
 * 渡すだけであり、描画を待たない。描画スレッドは約30fpsで
 * 最新スナップショットを確認し、新しいものがあれば
 * {@link NvPainter#render()} と {@link NvPainter#swap()} を行って
 * EDTへ再描画を依頼する。</p>
 *
 * <p>スナップショットの型、描画内容、状態文字列、計算制御は
 * 利用側が与える。NumViz側はウィンドウ、操作部、受け渡しの骨格だけを持つ。</p>
 *
 * @param <T> スナップショットの型
 */
public class NvLiveWindow<T> extends JPanel implements Runnable {

    private static final String[] SPEED_LABELS =
            {"最大速度", "x2", "x1（実時間）", "x0.5", "x0.25"};
    private static final double[] SPEED_VALUES = {0.0, 2.0, 1.0, 0.5, 0.25};

    private final String title;
    private final NvPainter<T> painter;
    private final NvPanel<T> panel;
    private final NvLiveControl control;
    private final Function<T, String> statusText;
    private final boolean showSpeed;

    private final AtomicReference<T> latest = new AtomicReference<>();
    private volatile boolean drawing = true;
    private volatile T drawn;
    private JLabel statusLabel;
    private JFrame frame;

    /**
     * @param title ウィンドウタイトル
     * @param painter スナップショットを描くPainter
     * @param control 計算制御。不要な場合はnull
     * @param statusText スナップショットから状態文字列を作る関数。不要な場合はnull
     * @param showSpeed 速度選択を表示するか
     */
    public NvLiveWindow(String title, NvPainter<T> painter,
                        NvLiveControl control,
                        Function<T, String> statusText,
                        boolean showSpeed) {
        this.title = title;
        this.painter = painter;
        this.panel = new NvPanel<>(painter);
        this.control = control;
        this.statusText = statusText;
        this.showSpeed = showSpeed;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        add(panel, BorderLayout.CENTER);
    }

    /** 計算スレッドから呼ばれる。参照を差し替えるだけなので計算を止めない。 */
    public void publish(T snapshot) {
        latest.set(snapshot);
    }

    /** 描画ループを止める。 */
    public void stopDrawing() {
        drawing = false;
    }

    /** 描画スレッドの本体。 */
    @Override
    public void run() {
        while (drawing) {
            T snapshot = latest.get();
            if (snapshot != null && snapshot != drawn) {
                drawn = snapshot;
                painter.setObject(snapshot);
                painter.render();
                painter.swap();
                SwingUtilities.invokeLater(() -> {
                    panel.repaint();
                    if (statusLabel != null && statusText != null) {
                        statusLabel.setText(statusText.apply(snapshot));
                    }
                });
            }
            try {
                Thread.sleep(33); // 約30 fps
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
     * ウィンドウを開き、描画スレッドを開始する。
     * 計算スレッドの開始は利用側が行う。
     *
     * @return 描画スレッド
     */
    public Thread showWindow() {
        Thread drawThread = new Thread(this, "drawing");
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame(title);
            frame.getContentPane().setBackground(Color.WHITE);
            frame.setLayout(new BorderLayout());
            frame.add(this, BorderLayout.CENTER);

            statusLabel = new JLabel("");
            JPanel controls = new JPanel();
            controls.setBackground(Color.WHITE);

            if (control != null) {
                JButton pauseButton = new JButton("一時停止");
                pauseButton.addActionListener(e -> {
                    if ("一時停止".equals(pauseButton.getText())) {
                        control.pause();
                        pauseButton.setText("再開");
                    } else {
                        control.resume();
                        pauseButton.setText("一時停止");
                    }
                });
                controls.add(pauseButton);

                if (showSpeed) {
                    JComboBox<String> speedBox = new JComboBox<>(SPEED_LABELS);
                    speedBox.addActionListener(e ->
                            control.setSpeed(
                                    SPEED_VALUES[speedBox.getSelectedIndex()]));
                    controls.add(new JLabel("再生速度"));
                    controls.add(speedBox);
                }
            }
            controls.add(statusLabel);
            frame.add(controls, BorderLayout.SOUTH);

            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    if (control != null) {
                        control.stop();
                        control.resume();
                    }
                    stopDrawing();
                    frame.dispose();
                    System.exit(0);
                }
            });
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
        drawThread.start();
        return drawThread;
    }
}
