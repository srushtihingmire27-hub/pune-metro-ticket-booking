package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Sidebar navigation item. */
public class NavButton extends JButton {

    private final String iconName;
    private boolean active;
    private boolean hovered;

    public NavButton(String text, String iconName) {
        super(text);
        this.iconName = iconName;
        setFont(Theme.bold(14f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(0, 45, 0, 12));
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
        getModel().addChangeListener(e -> repaint());
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            repaint();
        }
    }

    public boolean isActive() {
        return active;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        boolean hover = hovered || getModel().isRollover();
        Color fg;
        if (active) {
            Theme.fillRounded(g2, 0, 1, w, h - 2, 12, Theme.alpha(Theme.PRIMARY_DARK, 60));
            Theme.fillRounded(g2, 0, 0, w, h - 2, 12, Color.WHITE);
            fg = Theme.PRIMARY;
        } else {
            if (hover || getModel().isPressed()) {
                Theme.fillRounded(g2, 0, 0, w, h, 12, new Color(255, 255, 255, 26));
            }
            fg = hover ? Color.WHITE : Theme.SIDEBAR_TEXT;
        }
        int cy = (h - (active ? 2 : 0)) / 2;
        Icons.paint(g2, iconName, 15, cy - 9, 18, fg);
        g2.setFont(active ? Theme.bold(14f) : Theme.regular(14.2f));
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 45, cy + (fm.getAscent() - fm.getDescent()) / 2f);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(216, 46);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(120, 46);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 46);
    }
}
