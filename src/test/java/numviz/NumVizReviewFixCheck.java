package numviz;

import java.awt.Color;
import java.io.File;
import java.io.UncheckedIOException;

/**
 * 2026-12-29 のコードレビュー指摘への修正確認。
 * FrenchCoolWarm256 の添字、GrayScale8bit の白黒枠、
 * getColors() のコピー、保存失敗の伝播、setScale と getXY の丸めを見る。
 */
public class NumVizReviewFixCheck {

    private static int checks;

    public static void main(String[] args) {
        FrenchCoolWarm256 french = new FrenchCoolWarm256();
        check("French getBlue is blue",
                french.getBlue().equals(new Color(0, 0, 255)));
        check("French getRed is red-dominant",
                french.getRed().getRed() == 255
                        && french.getRed().getBlue() < 16);
        check("French getGreen is center",
                french.getGreen().equals(french.getColor(128)));

        GrayScale8bit gray = new GrayScale8bit();
        check("GrayScale length", gray.getColors().length == 258);
        check("GrayScale white frame",
                gray.getColor(256).equals(Color.WHITE)
                        && gray.getWhite().equals(Color.WHITE));
        check("GrayScale black frame",
                gray.getColor(257).equals(Color.BLACK)
                        && gray.getBlack().equals(Color.BLACK));
        check("GrayScale ramp unchanged",
                gray.getColor(0).equals(Color.BLACK)
                        && gray.getColor(255).equals(Color.WHITE));

        BlueGreenRedColorMap256 map = new BlueGreenRedColorMap256();
        Color[] copy = map.getColors();
        copy[0] = Color.MAGENTA;
        check("getColors returns a copy",
                !map.getColor(0).equals(Color.MAGENTA));

        TestPainter painter = new TestPainter();
        painter.setScale(10.0);
        painter.setXoffset(100);
        painter.setYoffset(100);
        int[] p = painter.getXY(1.26, -1.26);
        check("getXY rounds", p[0] == 113 && p[1] == 113);
        int[] q = painter.getXY(-1.26, 1.26);
        check("getXY rounds negative", q[0] == 87 && q[1] == 87);

        boolean thrown = false;
        try {
            painter.saveImageAsPng(
                    "no-such-dir-xyz" + File.separator + "out");
        } catch (UncheckedIOException e) {
            thrown = true;
        }
        check("save failure throws UncheckedIOException", thrown);

        // fitBounds: 800x600 に [0,4]x[0,2]、余白50
        TestPainter wide = new TestPainter(800, 600);
        wide.fitBounds(0.0, 4.0, 0.0, 2.0, 50);
        check("fitBounds scale", wide.getScale() == 175.0);
        int[] lo = wide.getXY(0.0, 0.0);
        int[] hi = wide.getXY(4.0, 2.0);
        check("fitBounds corners", lo[0] == 50 && lo[1] == 475
                && hi[0] == 750 && hi[1] == 125);
        int[] center = wide.getXY(2.0, 1.0);
        check("fitBounds center", center[0] == 400 && center[1] == 300);

        // 縦が律速する場合
        TestPainter tall = new TestPainter(800, 600);
        tall.fitBounds(0.0, 1.0, 0.0, 4.0, 0);
        check("fitBounds tall scale", tall.getScale() == 150.0);
        int[] tlo = tall.getXY(0.0, 0.0);
        int[] thi = tall.getXY(1.0, 4.0);
        check("fitBounds tall corners", tlo[0] == 325 && tlo[1] == 600
                && thi[0] == 475 && thi[1] == 0);

        // 点の範囲と不正な入力
        TestPainter point = new TestPainter(100, 100);
        point.fitBounds(3.0, 3.0, -2.0, -2.0, 10);
        int[] pc = point.getXY(3.0, -2.0);
        check("fitBounds point", point.getScale() == 1.0
                && pc[0] == 50 && pc[1] == 50);
        check("fitBounds reversed throws", throwsIae(
                () -> point.fitBounds(1.0, 0.0, 0.0, 1.0, 0)));
        check("fitBounds margin throws", throwsIae(
                () -> point.fitBounds(0.0, 1.0, 0.0, 1.0, 50)));

        // swap() をまたいでフォント・線幅が保持され、変換は戻ること
        TestPainter state = new TestPainter(100, 100);
        java.awt.Font font = new java.awt.Font(
                java.awt.Font.SERIF, java.awt.Font.BOLD, 20);
        state.g2.setFont(font);
        state.g2.setStroke(new java.awt.BasicStroke(3.0f));
        state.g2.translate(10.0, 10.0);
        state.swap();
        state.swap();
        check("font kept across swaps", state.g2.getFont().equals(font));
        check("stroke kept across swaps",
                ((java.awt.BasicStroke) state.g2.getStroke())
                        .getLineWidth() == 3.0f);
        check("transform reset by swap",
                state.g2.getTransform().isIdentity());
        state.dispose();

        System.out.println("NumVizReviewFixCheck: " + checks + " checks OK");
    }

    private static void check(String name, boolean ok) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAILED: " + name);
        }
    }

    private static boolean throwsIae(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static class TestPainter extends NvPainter<Void> {
        TestPainter() {
            super(10, 10, null);
        }

        TestPainter(int width, int height) {
            super(width, height, null);
        }

        @Override
        public void render() {
            clear(g2);
            swap();
        }
    }
}
