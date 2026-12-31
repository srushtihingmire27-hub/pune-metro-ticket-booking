package ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.border.EmptyBorder;

/**
 * Rounded panel that clips its children to the rounded outline. Useful for
 * gradient headers and table containers whose children would otherwise cover
 * the corners.
 */
public class ClippedRoundedPanel extends RoundedPanel {

    public ClippedRoundedPanel(int radius, Color fill, Color borderColor, int padding) {
        super(radius, fill, borderColor, padding);
    }

    public ClippedRoundedPanel(int radius, Color fill, Color borderColor) {
        super(radius, fill, borderColor, 0);
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius * 2f, radius * 2f));
        super.paint(g2);
        g2.dispose();
        if (borderColor != null) {
            Graphics2D g3 = (Graphics2D) g.create();
            Theme.prepare(g3);
            Theme.strokeRounded(g3, 0.5, 0.5, getWidth() - 1, getHeight() - 1, radius, borderColor, 1.15f);
            g3.dispose();
        }
    }
}
