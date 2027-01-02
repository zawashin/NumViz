package numviz;

import org.apache.batik.svggen.SVGGeneratorContext;
import org.apache.batik.svggen.SVGGraphics2D;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.RectangularShape;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@link NvPainter#saveImageAsSvg(String)} の実体。
 * Apache Batik の {@link SVGGraphics2D}（Graphics2D の実装で、描画命令を
 * SVG要素として記録する）をペインタの {@code g2} と一時的に差し替えて
 * {@code render()} を再実行し、記録されたSVGをファイルへ書き出す。
 *
 * <p>Batik は optional 依存であるため、このクラスは
 * {@code org.apache.xmlgraphics:batik-svggen} がクラスパスにある場合に
 * のみ読み込まれる。無い場合の分かりやすいエラーへの変換は
 * {@link NvPainter#saveImageAsSvg(String)} 側で行う。</p>
 *
 * <p>Graphics2D の生成・保持・破棄の所在は次のとおりである。
 * SVG用 {@code SVGGraphics2D} はこのメソッドで生成し、描画と書き出しが
 * 終わったら（例外時も含めて）必ず {@code dispose()} する。
 * ペインタ本来の表裏 {@code Graphics2D} は生成も破棄もせず、
 * 差し替え前後で元の対応（表画像と表用、裏画像と裏用）に戻す。
 * {@code render()} の中で {@code swap()} するペインタでも対応が
 * 崩れないよう、復旧は {@link NvPainter#endSvgRender} が行う。</p>
 */
final class NvSvgExporter {

    private static final String SVG_NAMESPACE =
            "http://www.w3.org/2000/svg";

    private NvSvgExporter() {
    }

    static void save(NvPainter<?> painter, String path) {
        // DOM実装はJDK標準のものを使う（batik-dom への依存を増やさない）。
        DOMImplementation domImpl;
        try {
            domImpl = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().getDOMImplementation();
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException(
                    "failed to create DOM implementation for SVG", e);
        }
        Document document =
                domImpl.createDocument(SVG_NAMESPACE, "svg", null);
        SVGGeneratorContext context =
                SVGGeneratorContext.createDefault(document);
        // フォントは埋め込まない。文字は <text> 要素として残り、
        // 表示側のフォントで描かれるため、環境により字形が変わりうる。
        context.setEmbeddedFontsOn(false);
        // 座標は小数点以下3桁まで。粒子数が多い場合のファイルサイズを抑える。
        context.setPrecision(3);

        SVGGraphics2D svgG2 = new SVGGraphics2D(context, false);
        try {
            svgG2.setSVGCanvasSize(
                    new Dimension(painter.width, painter.height));
            copyState(painter.g2, svgG2);
            fillBackground(painter, svgG2);

            Graphics2D original = painter.beginSvgRender(svgG2);
            try {
                painter.render();
            } finally {
                painter.endSvgRender(svgG2, original);
            }

            // render() が成功してからファイルを開くため、
            // 描画途中で例外が出ても中途半端なSVGは残らない。
            try (BufferedWriter writer = Files.newBufferedWriter(
                    Path.of(path), StandardCharsets.UTF_8)) {
                svgG2.stream(writer, false);
            } catch (IOException e) {
                throw new UncheckedIOException(
                        "failed to save SVG: " + path, e);
            }
        } finally {
            svgG2.dispose();
        }
    }

    /**
     * ペインタの現在の {@code g2} の状態（座標変換、クリップ、フォント、
     * 色、線幅、レンダリングヒントなど）をSVG側へ引き継ぐ。
     * {@code render()} の外で設定された状態もSVGに効かせるためである。
     */
    private static void copyState(Graphics2D from, Graphics2D to) {
        to.setTransform(new AffineTransform(from.getTransform()));
        Shape clip = from.getClip();
        if (clip instanceof RectangularShape rect) {
            clip = (Shape) rect.clone();
        }
        to.setClip(clip);
        to.setFont(from.getFont());
        to.setColor(from.getColor());
        to.setBackground(from.getBackground());
        to.setPaint(from.getPaint());
        to.setStroke(from.getStroke());
        to.setComposite(from.getComposite());
        to.setRenderingHints(from.getRenderingHints());
    }

    /**
     * 背景色で全面を塗る。座標変換とクリップの影響を受けないよう、
     * 一時的に初期状態へ戻してから塗り、元の状態へ復旧する。
     * {@code render()} 内の {@code clear(g2)} と重なっても結果は同じである。
     */
    private static void fillBackground(NvPainter<?> painter,
                                       Graphics2D svgG2) {
        if (painter.backGroundColor == null) {
            return;
        }
        AffineTransform transform = svgG2.getTransform();
        Shape clip = svgG2.getClip();
        Paint paint = svgG2.getPaint();
        svgG2.setTransform(new AffineTransform());
        svgG2.setClip(null);
        svgG2.setColor(painter.backGroundColor);
        svgG2.fillRect(0, 0, painter.width, painter.height);
        svgG2.setTransform(transform);
        svgG2.setClip(clip);
        svgG2.setPaint(paint);
    }
}
