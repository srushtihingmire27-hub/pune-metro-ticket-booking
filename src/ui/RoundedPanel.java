package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** A non-opaque panel that paints itself as a rounded rectangle. */
public class RoundedPanel extends JPanel {

    protected Color fill;
    protected Color borderColor;
    protected int radius;

    public RoundedPanel(int radius, Color fill, Color borderColor, int padding) {
        this.radius = radius;
        this.fill = fill;
        this.borderColor = borderColor;
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(new EmptyBorder(padding, padding, padding, padding));
    }

    public RoundedPanel(int radius, Color fill, Color borderColor) {
        this(radius, fill, borderColor, 0);
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        paintSurface(g2, getWidth(), getHeight());
        g2.dispose();
    }

    protected void paintSurface(Graphics2D g2, int w, int h) {
        if (fill != null) {
            Theme.fillRounded(g2, 0, 0, w, h, radius, fill);
        }
        if (borderColor != null) {
            Theme.strokeRounded(g2, 0.5, 0.5, w - 1, h - 1, radius, borderColor, 1.15f);
        }
    }

    /** Rounded cards keep their preferred height inside BoxLayout stacks and only grow in width. */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
