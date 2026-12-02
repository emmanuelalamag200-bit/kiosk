package kiosk;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.JPanel;

/** Draws a top-down latte with a tulip pattern and coffee beans (no image files needed). */
public class CoffeeArt extends JPanel {

    private static final Color SAUCER = new Color(0xF7F3EA);
    private static final Color RING = new Color(0xB9C6A8);
    private static final Color CUP = new Color(0xFFFDF8);
    private static final Color FOAM = new Color(0xF6E6CF);
    private static final Color BEAN = new Color(0x4A2B1A);
    private static final Color BG = new Color(0xDDE6D0);

    public CoffeeArt() {
        setOpaque(false);
        setPreferredSize(new Dimension(440, 440));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        double s = Math.min(getWidth(), getHeight()) / 400.0;
        g2.translate((getWidth() - 400 * s) / 2, (getHeight() - 400 * s) / 2);
        g2.scale(s, s);

        // shadow + saucer
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fill(new Ellipse2D.Double(28, 42, 356, 344));
        g2.setColor(SAUCER);
        g2.fill(new Ellipse2D.Double(20, 20, 360, 360));
        g2.setColor(RING);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(new Ellipse2D.Double(50, 50, 300, 300));

        // handle
        g2.setColor(CUP);
        g2.setStroke(new BasicStroke(22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new CubicCurve2D.Double(318, 168, 372, 160, 372, 244, 318, 236));

        // cup + coffee
        g2.fill(new Ellipse2D.Double(72, 72, 256, 256));
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(189, 178), 157f,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(0xC58A55), new Color(0x8A5230), new Color(0x4F2C19)}));
        g2.fill(new Ellipse2D.Double(88, 88, 224, 224));

        // tulip latte art
        g2.setColor(FOAM);
        g2.fill(leaf(200, 120, 242, 134, 250, 170, 200, 184, 150, 170, 158, 134));
        g2.fill(leaf(200, 158, 238, 168, 244, 198, 200, 210, 156, 198, 162, 168));
        g2.fill(leaf(200, 192, 230, 200, 234, 224, 200, 234, 166, 224, 170, 200));
        g2.setColor(new Color(0x8A5230));
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(200, 112, 200, 262));
        g2.setColor(FOAM);
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new CubicCurve2D.Double(200, 262, 196, 270, 204, 276, 200, 282));

        // highlight
        AffineTransform old = g2.getTransform();
        g2.rotate(Math.toRadians(-35), 160, 150);
        g2.setColor(new Color(255, 255, 255, 36));
        g2.fill(new Ellipse2D.Double(134, 141, 52, 18));
        g2.setTransform(old);

        // beans
        bean(g2, 32, 68, 1.0, -30);
        bean(g2, 358, 328, 1.0, 40);
        bean(g2, 377, 64, 0.85, 70);
        bean(g2, 57, 354, 0.85, 15);
        bean(g2, 296, 365, 0.7, -50);
        g2.dispose();
    }

    /** Builds a closed leaf shape from two Bezier curves. */
    private Path2D leaf(double x0, double y0, double a1, double b1, double a2, double b2,
                        double x1, double y1, double c1, double d1, double c2, double d2) {
        Path2D p = new Path2D.Double();
        p.moveTo(x0, y0);
        p.curveTo(a1, b1, a2, b2, x1, y1);
        p.curveTo(c1, d1, c2, d2, x0, y0);
        p.closePath();
        return p;
    }

    private void bean(Graphics2D g2, double cx, double cy, double scale, double angle) {
        AffineTransform old = g2.getTransform();
        g2.translate(cx, cy);
        g2.rotate(Math.toRadians(angle));
        g2.scale(scale, scale);
        g2.setColor(BEAN);
        g2.fill(new Ellipse2D.Double(-17, -26, 34, 52));
        g2.setColor(new Color(BG.getRed(), BG.getGreen(), BG.getBlue(), 140));
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new CubicCurve2D.Double(0, -26, -9, -9, 9, 9, 0, 26));
        g2.setTransform(old);
    }
}
