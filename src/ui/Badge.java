package ui;

import java.awt.*;
import javax.swing.JComponent;

/** Soft coloured status pill, e.g. BOOKED / CANCELLED. */
public class Badge extends JComponent {

    private String text;
    private Color foreground;
    private Color background;
    private boolean showDot = true;

    public Badge(String text, Color foreground, Color background) {
        this.text = text;
        this.foreground = foreground;
        this.background = background;
        setOpaque(false);
    }

    public static Badge status(String status) {
        Badge badge = new Badge("", Theme.TEXT_SECONDARY, Theme.BG);
        badge.setStatus(status);
        return badge;
    }

    public void setStatus(String status) {
        if ("BOOKED".equalsIgnoreCase(status)) {
            set("BOOKED", Theme.SUCCESS, Theme.SUCCESS_BG);
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            set("CANCELLED", Theme.DANGER, Theme.DANGER_BG);
        } else {
            set(status == null ? "—" : status.toUpperCase(), Theme.TEXT_SECONDARY, Theme.BG);
        }
    }

    public void set(String text, Color foreground, Color background) {
        this.text = text;
        this.foreground = foreground;
        this.background = background;
        revalidate();
        repaint();
    }

    public String getText() {
        return text;
    }

    private Font font() {
        return Theme.caps(10.5f);
    }

    private int pillWidth() {
        FontMetrics fm = getFontMetrics(font());
        return 11 + (showDot ? 7 + 6 : 0) + fm.stringWidth(text) + 11;
    }

    private static final int PILL_HEIGHT = 26;

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = pillWidth();
        int h = PILL_HEIGHT;
        int y = Math.max(0, (getHeight() - h) / 2);
        Theme.fillRounded(g2, 0, y, w, h, h / 2.0, background);
        int cy = y + h / 2;
        int x = 11;
        if (showDot) {
            g2.setColor(foreground);
            g2.fillOval(x, cy - 3, 7, 7);
            x += 13;
        }
        g2.setFont(font());
        g2.setColor(foreground);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x, cy + (fm.getAscent() - fm.getDescent()) / 2f);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(pillWidth(), PILL_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(pillWidth(), PILL_HEIGHT);
    }
}
