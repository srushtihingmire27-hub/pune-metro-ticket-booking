package ui;

import java.awt.*;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Thin, rounded, arrow-free scrollbar so scrolling matches the flat card
 * design on every platform (installed explicitly, independent of the LAF).
 */
public class SlimScrollBarUI extends BasicScrollBarUI {

    private static final int THICKNESS = 10;
    private static final int THUMB_WIDTH = 7;

    public static void install(JScrollBar bar) {
        bar.setUI(new SlimScrollBarUI());
        bar.setOpaque(false);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private JButton zeroButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        button.setFocusable(false);
        button.setBorder(null);
        return button;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(THICKNESS, 48);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(THUMB_WIDTH, 36);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // The page background shows through; no separate track is drawn.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        Color color = isDragging ? Theme.PRIMARY
                : isThumbRollover() ? new Color(0x8C84A0)
                : new Color(0xBDB7CB);
        int x = r.x + (r.width - THUMB_WIDTH) / 2;
        int h = Math.max(16, r.height - 8);
        Theme.fillRounded(g2, x, r.y + 4, THUMB_WIDTH, h, THUMB_WIDTH / 2.0, color);
        g2.dispose();
    }
}
