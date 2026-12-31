package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Flat, rounded, custom painted button with hover / pressed / disabled states. */
public class MetroButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, SOFT, GHOST, DANGER, DANGER_SOFT, HERO_LIGHT, HERO_OUTLINE }

    private final Kind kind;
    private final String iconName;
    private int boxHeight = 44;
    private int padX = 18;
    private int iconSize = 18;
    private int iconGap = 8;
    private int radius = 12;
    private int iconOnlySide = -1;
    private boolean stretchWidth;
    private boolean hovered;

    public MetroButton(String text, String iconName, Kind kind) {
        super(text == null ? "" : text);
        this.kind = kind;
        this.iconName = iconName;
        setFont(Theme.bold(14f));
        configure();
    }

    public static MetroButton primary(String text, String icon) {
        return new MetroButton(text, icon, Kind.PRIMARY);
    }

    public static MetroButton secondary(String text, String icon) {
        return new MetroButton(text, icon, Kind.SECONDARY);
    }

    public static MetroButton soft(String text, String icon) {
        return new MetroButton(text, icon, Kind.SOFT);
    }

    public static MetroButton ghost(String text, String icon) {
        return new MetroButton(text, icon, Kind.GHOST);
    }

    public static MetroButton danger(String text, String icon) {
        return new MetroButton(text, icon, Kind.DANGER);
    }

    private void configure() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setIconTextGap(0);
        setBorder(BorderFactory.createEmptyBorder(0, padX, 0, padX));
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

    /** Smaller variant (36px tall) for secondary actions inside cards. */
    public MetroButton compact() {
        boxHeight = 36;
        padX = 14;
        iconSize = 16;
        iconGap = 7;
        radius = 10;
        setFont(Theme.bold(13f));
        setBorder(BorderFactory.createEmptyBorder(0, padX, 0, padX));
        revalidate();
        repaint();
        return this;
    }

    /** Allows the button to grow horizontally inside BoxLayout rows/columns. */
    public MetroButton stretch() {
        stretchWidth = true;
        revalidate();
        return this;
    }

    /** Square icon-only button (text should be empty). */
    public MetroButton iconOnly(int side) {
        iconOnlySide = side;
        iconSize = Math.round(side * 0.40f);
        radius = Math.max(9, Math.round(side * 0.27f));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        revalidate();
        repaint();
        return this;
    }

    @Override
    public void setEnabled(boolean b) {
        super.setEnabled(b);
        setCursor(b ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    private Color backgroundColor(boolean hover, boolean press) {
        return switch (kind) {
            case PRIMARY -> press ? Theme.PRIMARY_DARK : hover ? new Color(0x6C36A4) : Theme.PRIMARY;
            case SECONDARY -> press ? new Color(0xEFEAF6) : hover ? new Color(0xFAF8FD) : Color.WHITE;
            case SOFT -> press ? new Color(0xDCC9EE) : hover ? new Color(0xE7D9F5) : Theme.PRIMARY_SOFT;
            case GHOST -> press ? Theme.PRIMARY_SOFT_2 : hover ? Theme.PRIMARY_SOFT : new Color(0, 0, 0, 0);
            case DANGER -> press ? Theme.DANGER_DARK : hover ? new Color(0xB32727) : Theme.DANGER;
            case DANGER_SOFT -> press ? new Color(0xF5D2D2) : hover ? new Color(0xF9E0E0) : Theme.DANGER_BG;
            case HERO_LIGHT -> press ? new Color(0xE6D9F4) : hover ? new Color(0xF2EBFA) : Color.WHITE;
            case HERO_OUTLINE -> press ? new Color(255, 255, 255, 70) : hover ? new Color(255, 255, 255, 46)
                    : new Color(255, 255, 255, 24);
        };
    }

    private Color foregroundColor() {
        return switch (kind) {
            case PRIMARY, DANGER, HERO_OUTLINE -> Color.WHITE;
            case HERO_LIGHT -> Theme.PRIMARY_DARK;
            case SECONDARY -> Theme.TEXT;
            case SOFT, GHOST -> Theme.PRIMARY;
            case DANGER_SOFT -> Theme.DANGER;
        };
    }

    private Color borderColor(boolean hover) {
        return switch (kind) {
            case SECONDARY -> hover ? new Color(0xB894DA) : Theme.BORDER_STRONG;
            case HERO_OUTLINE -> new Color(255, 255, 255, hover ? 175 : 120);
            default -> null;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        boolean en = isEnabled();
        boolean hover = en && (hovered || getModel().isRollover());
        boolean press = en && getModel().isPressed() && getModel().isArmed();

        Color bg = backgroundColor(hover, press);
        Color fg = foregroundColor();
        Color bc = borderColor(hover);
        if (!en) {
            bg = Theme.alpha(bg, bg.getAlpha() > 0 ? Math.min(bg.getAlpha(), 85) : 0);
            fg = Theme.alpha(fg, 115);
            bc = bc == null ? null : Theme.alpha(bc, 110);
        }

        boolean shadow = en && (kind == Kind.PRIMARY || kind == Kind.DANGER || kind == Kind.HERO_LIGHT
                || kind == Kind.DANGER_SOFT);
        int bottom = (shadow && h > 8) ? 2 : 0;
        int bh = h - bottom;

        if (shadow) {
            Theme.fillRounded(g2, 0, bottom, w, bh, radius, Theme.alpha(bg, 42));
        }
        Theme.fillRounded(g2, 0, 0, w, bh, radius, bg);
        if (bc != null) {
            Theme.strokeRounded(g2, 0.5, 0.5, w - 1, bh - 1, radius, bc, 1.15f);
        }
        if (isFocusOwner() && en) {
            Theme.strokeRounded(g2, 2.5, 2.5, w - 5, bh - 5, Math.max(4, radius - 2), Theme.alpha(fg, 110), 1.3f);
        }

        String text = getText();
        FontMetrics fm = g2.getFontMetrics(getFont());
        int textW = text.isEmpty() ? 0 : fm.stringWidth(text);
        int iconW = iconName != null ? iconSize : 0;
        int gap = (iconW > 0 && textW > 0) ? iconGap : 0;
        int contentW = iconW + gap + textW;
        int x = Math.max(4, (w - contentW) / 2);
        int cy = bh / 2;
        if (iconName != null) {
            Icons.paint(g2, iconName, x, cy - iconSize / 2.0, iconSize, fg);
            x += iconW + gap;
        }
        if (!text.isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(fg);
            g2.drawString(text, x, cy + (fm.getAscent() - fm.getDescent()) / 2f);
        }
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        if (iconOnlySide > 0) {
            return new Dimension(iconOnlySide, iconOnlySide);
        }
        FontMetrics fm = getFontMetrics(getFont());
        int textW = getText().isEmpty() ? 0 : fm.stringWidth(getText());
        int iconW = iconName != null ? iconSize : 0;
        int gap = (iconW > 0 && textW > 0) ? iconGap : 0;
        return new Dimension(padX * 2 + iconW + gap + textW + 2, boxHeight);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(stretchWidth ? Integer.MAX_VALUE : pref.width, pref.height);
    }
}
