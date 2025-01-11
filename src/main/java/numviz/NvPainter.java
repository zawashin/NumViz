package numviz;
/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;

/**
 * @author Shin-Ichiro Serizawa <zawashin@outlook.com>
 */
public abstract class NvPainter {

    /**
     *
     */
    protected final String png = "png";
    protected String dataPath;
    protected double xmax, xmin, ymax, ymin, dmax;
    protected double x0, y0;
    protected double scale;
    protected int width;
    protected int height;
    protected int xOffset, yOffset;
    protected Image bufferedImage;
    protected ColorMap colorMap;
    protected Object object;
    protected Color backGroundColor;

    /**
     * @param width
     * @param height
     * @param object
     */
    public NvPainter(int width, int height, Object object) {
        this.width = width;
        this.height = height;
        this.object = object;
        bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        colorMap = new Rainbow8bit();
        backGroundColor = colorMap.getWhite();
    }

    /**
     * @param width
     * @param height
     * @param object
     * @param colorMap
     */
    public NvPainter(int width, int height, Object object, ColorMap colorMap) {
        this.width = width;
        this.height = height;
        this.object = object;
        bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        this.colorMap = colorMap;
        backGroundColor = colorMap.getWhite(); // 標準で背景は白
    }

    /**
     * @param backGroundColor
     */
    public void setBackGroundColor(Color backGroundColor) {
        this.backGroundColor = backGroundColor;
    }

    /**
     * @param colorMap
     */
    public void setColorMap(ColorMap colorMap) {
        this.colorMap = colorMap;
    }

    /**
     * @return
     */
    public String getDataPath() {
        return dataPath;
    }

    /**
     * @param dataPath
     */
    public void setDataPath(String dataPath) {
        this.dataPath = dataPath;
    }

    /**
     * @return
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return
     */
    public Image getBufferedImage() {
        return bufferedImage;
    }

    public void multiplyScale(double ratio) {
        this.scale *= ratio;
        Graphics g = bufferedImage.getGraphics();
        paint(g);
        g.dispose();
    }

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    public double getX0() {
        return x0;
    }

    public void setX0(double x0) {
        this.x0 = x0;
    }

    public int getXoffset() {
        return xOffset;
    }

    public void setXoffset(int xOffset) {
        this.xOffset = xOffset;
    }

    public double getY0() {
        return y0;
    }

    public void setY0(double y0) {
        this.y0 = y0;
    }

    /**
     * @return
     */
    public int getYoffset() {
        return yOffset;
    }

    /**
     * @param yOffset
     */
    public void setYoffset(int yOffset) {
        this.yOffset = yOffset;
    }

    /**
     * @param g
     */
    public void clear(Graphics g) {
        g.setColor(backGroundColor);
        g.fillRect(0, 0, width, height);
    }

    /**
     * @param g
     */
    public void fillWhite(Graphics g) {
        g.setColor(Color.white);
        g.fillRect(0, 0, width, height);
    }

    /**
     * @param g
     */
    public void fillBlack(Graphics g) {
        g.setColor(colorMap.getBlack());
        g.fillRect(0, 0, width, height);
    }

    /**
     * @param dataPath
     */
    public void saveImageAsPng(String dataPath) {
        if (bufferedImage == null) {
            bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_BGR);
        }
        Graphics2D g = (Graphics2D) bufferedImage.getGraphics();
        clear(g);
        paint(g);
        if (dataPath.endsWith(".png")) {
            this.dataPath = dataPath;
        } else {
            this.dataPath = dataPath + "." + png;
        }
        try {
            ImageIO.write((RenderedImage) bufferedImage, png, new File(this.dataPath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param g
     */
    public abstract void paint(Graphics g);

    public int[] getXY(double x, double y) {
        int xc = xOffset + (int) (scale * x);
        int yc = yOffset - (int) (scale * y);
        return new int[]{xc, yc};
    }
    /*                int xc = xOffset + (int) (scale * x);
                int yc = yOffset - (int) (scale * y);

     */
}
