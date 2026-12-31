package ui;

import java.awt.*;
import javax.swing.JComponent;

/** Small pill shaped label, optionally with a leading icon or status dot. */
public class PillLabel extends JComponent {

    private final String text;
    private final String iconName;
    private final Color dotColor;
    private final Color background;
    private final Color foreground;
    private final Font font;
    private final int height;
    private final int padX;
    private final int iconSize;
    private final int gap;

    public PillLabel(String text, String iconName, Color background, Color foreground) {
        this(text, iconName, null, background, foreground, Theme.caps(10.5f), 28, 12, 14, 6);
    }

    public PillLabel(String text, String iconName, Color dotColor, Color background, Color foreground,
                     Font font, int height, int padX, int iconSize, int gap) {
        this.text = text;
        this.iconName = iconName;
        this.dotColor = dotColor;
        this.background = background;
        this.foreground = foreground;
        this.font = font;
        this.height = height;
        this.padX = padX;
        this.iconSize = iconSize;
        this.gap = gap;
        setFont(font);
        setOpaque(false);
    }

    public static PillLabel dot(String text, Color dotColor, Color background, Color foreground) {
        return new PillLabel(text, null, dotColor, background, foreground, Theme.bold(12f), 28, 12, 8, 7);
    }

    private int contentWidth() {
        FontMetrics fm = getFontMetrics(font);
        int w = fm.stringWidth(text);
        if (iconName != null) {
            w += iconSize + gap;
        } else if (dotColor != null) {
            w += iconSize + gap;
        }
        return w;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int h = Math.min(height, getHeight() > 0 ? getHeight() : height);
        int w = Math.min(getPreferredSize().width, getWidth() > 0 ? getWidth() : getPreferredSize().width);
        int y = (getHeight() - h) / 2;
        Theme.fillRounded(g2, 0, y, w, h, h / 2.0, background);
        FontMetrics fm = getFontMetrics(font);
        int x = padX;
        int cy = y + h / 2;
        if (iconName != null) {
            Icons.paint(g2, iconName, x, cy - iconSize / 2.0, iconSize, foreground);
            x += iconSize + gap;
        } else if (dotColor != null) {
            g2.setColor(dotColor);
            int d = iconSize;
            g2.fillOval(x, cy - d / 2, d, d);
            x += d + gap;
        }
        g2.setFont(font);
        g2.setColor(foreground);
        g2.drawString(text, x, cy + (fm.getAscent() - fm.getDescent()) / 2f);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(contentWidth() + padX * 2, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(contentWidth() + padX * 2, height);
    }
}
