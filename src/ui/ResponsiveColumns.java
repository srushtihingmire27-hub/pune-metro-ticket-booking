package ui;

import java.awt.*;
import javax.swing.JPanel;

/**
 * Two components side by side when there is enough width, stacked vertically
 * otherwise. Must be a direct child of a {@link Page} section so its width is
 * known when the preferred height is measured.
 */
public class ResponsiveColumns extends JPanel {

    private final Component left;
    private final Component right;
    private final int twoColumnMinWidth;
    private final double leftRatio;
    private final int gap;

    public ResponsiveColumns(Component left, Component right, int twoColumnMinWidth, double leftRatio, int gap) {
        this.left = left;
        this.right = right;
        this.twoColumnMinWidth = twoColumnMinWidth;
        this.leftRatio = leftRatio;
        this.gap = gap;
        setOpaque(false);
        setLayout(null);
        super.add(left);
        super.add(right);
    }

    public boolean isTwoColumn(int width) {
        return width >= twoColumnMinWidth;
    }

    private int columnHeight(Component c, int width) {
        c.setSize(Math.max(1, width), Short.MAX_VALUE);
        return Math.max(1, c.getPreferredSize().height);
    }

    private int layoutColumns(int width, boolean applyBounds) {
        int w = Math.max(1, width);
        if (isTwoColumn(w)) {
            int usable = Math.max(0, w - gap);
            int lw = (int) Math.round(usable * leftRatio);
            int rw = usable - lw;
            int lh = columnHeight(left, lw);
            int rh = columnHeight(right, rw);
            int h = Math.max(lh, rh);
            if (applyBounds) {
                left.setBounds(0, 0, lw, h);
                right.setBounds(lw + gap, 0, rw, h);
            }
            return h;
        }
        int lh = columnHeight(left, w);
        int rh = columnHeight(right, w);
        if (applyBounds) {
            left.setBounds(0, 0, w, lh);
            right.setBounds(0, lh + gap, w, rh);
        }
        return lh + gap + rh;
    }

    @Override
    public void doLayout() {
        layoutColumns(getWidth(), true);
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : twoColumnMinWidth;
        return new Dimension(w, layoutColumns(w, false));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
