package ui;

import java.awt.*;
import javax.swing.JComponent;

/** A rounded square with a centred vector icon. */
public class IconTile extends JComponent {

    private final String iconName;
    private final int size;
    private final int iconSize;
    private final Color background;
    private final Color foreground;
    private final double radius;

    public IconTile(String iconName, int size, Color background, Color foreground) {
        this(iconName, size, Math.round(size * 0.54f), background, foreground, size * 0.30);
    }

    public IconTile(String iconName, int size, int iconSize, Color background, Color foreground, double radius) {
        this.iconName = iconName;
        this.size = size;
        this.iconSize = iconSize;
        this.background = background;
        this.foreground = foreground;
        this.radius = radius;
    }

    public void setForegroundColor(Color color) {
        // Icons on tinted tiles are static; kept for API symmetry.
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        Color bg = background;
        if (!isEnabled() || (getParent() != null && !getParent().isEnabled())) {
            bg = Theme.alpha(background, 90);
        }
        Theme.fillRounded(g2, 0, 0, w, h, radius, bg);
        Icons.paint(g2, iconName, (w - iconSize) / 2.0, (h - iconSize) / 2.0, iconSize, foreground);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
