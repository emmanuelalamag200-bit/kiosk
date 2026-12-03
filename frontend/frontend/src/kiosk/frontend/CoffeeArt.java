package kiosk.frontend;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

/** The coffee cup illustration shown on the landing page. */
class CoffeeArt extends JComponent {

    CoffeeArt() {
        setPreferredSize(new Dimension(440, 380));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // card + circle backdrop
        g2.setColor(new Color(0xCDD9BD));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 48, 48);
        int d = Math.min(w, h) - 70;
        g2.setColor(new Color(0xDDE6D0));
        g2.fillOval((w - d) / 2, (h - d) / 2, d, d);

        // cup geometry
        int cw = (int) (d * 0.56);
        int ch = (int) (d * 0.42);
        int cx = w / 2 - cw / 2 - 12;
        int cy = h / 2 - ch / 2 + d / 12;

        // saucer
        g2.setColor(new Color(0xB9C6A8));
        g2.fillOval(cx - cw / 6, cy + ch - ch / 8, cw + cw / 3, ch / 4);

        // handle
        g2.setColor(new Color(0xF7F3EA));
        g2.setStroke(new BasicStroke(ch / 7f));
        g2.drawArc(cx + cw - ch / 4, cy + ch / 8, ch * 2 / 3, ch * 2 / 3, -90, 180);

        // cup body
        g2.fillRoundRect(cx, cy, cw, ch, ch / 2, ch / 2);
        g2.fillRect(cx, cy, cw, ch / 3);

        // coffee surface
        g2.setColor(new Color(0x6B4129));
        g2.fillOval(cx + 6, cy - ch / 14, cw - 12, ch / 5);
        g2.setColor(new Color(0xB8672A));
        g2.fillOval(cx + cw / 5, cy - ch / 24, cw * 3 / 5, ch / 8);

        // steam
        g2.setColor(new Color(0x5A, 0x4A, 0x3F, 120));
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i <= 3; i++) {
            int x = cx + cw * i / 4;
            Path2D steam = new Path2D.Double();
            steam.moveTo(x, cy - ch / 6.0);
            steam.curveTo(x - 16, cy - ch / 3.0, x + 16, cy - ch / 2.2, x, cy - ch * 0.7);
            g2.draw(steam);
        }
        g2.dispose();
    }
}
