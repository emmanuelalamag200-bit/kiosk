package kiosk.frontend;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/** A pill-shaped button with a fill color, optional outline, and a hover effect. */
class RoundButton extends JButton {

    private final Color fill;
    private final Color outline;
    private final int arc;
    private boolean hover;

    RoundButton(String text, Color fill, Color textColor, Color outline, int arc) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        this.arc = arc;
        setForeground(textColor);
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setBorder(new EmptyBorder(10, 22, 10, 22));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hover ? darker(fill) : fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);   // draws the text
    }

    private static Color darker(Color c) {
        return new Color(Math.max(0, c.getRed() - 14),
                Math.max(0, c.getGreen() - 14),
                Math.max(0, c.getBlue() - 14));
    }
}
