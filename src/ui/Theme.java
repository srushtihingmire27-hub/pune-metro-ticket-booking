package ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;

/**
 * Central design tokens for the Pune Metro GUI: colours, typography and
 * small painting helpers. No business logic lives here.
 */
public final class Theme {

    private Theme() {
    }

    // ---------------------------------------------------------------- colours
    public static final Color BG = new Color(0xF5F4F8);
    public static final Color CARD = Color.WHITE;

    /** Pune Metro purple. */
    public static final Color PRIMARY = new Color(0x5B2A86);
    public static final Color PRIMARY_DARK = new Color(0x3A175E);
    public static final Color PRIMARY_BRIGHT = new Color(0x7A3FB8);
    public static final Color PRIMARY_SOFT = new Color(0xF1EAF9);
    public static final Color PRIMARY_SOFT_2 = new Color(0xE2D3F3);
    public static final Color LILAC = new Color(0xC9B2E6);

    public static final Color TEXT = new Color(0x1E1B2E);
    public static final Color TEXT_SECONDARY = new Color(0x625D75);
    public static final Color TEXT_MUTED = new Color(0x928DA3);

    public static final Color BORDER = new Color(0xE7E4EE);
    public static final Color BORDER_STRONG = new Color(0xD4CEE0);
    public static final Color ROW_HOVER = new Color(0xF8F5FC);

    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_BG = new Color(0xE7F6ED);
    public static final Color SUCCESS_BORDER = new Color(0xB9E2C8);

    public static final Color DANGER = new Color(0xC62B2B);
    public static final Color DANGER_DARK = new Color(0xA31F1F);
    public static final Color DANGER_BG = new Color(0xFCEBEB);
    public static final Color DANGER_BORDER = new Color(0xF3C2C2);

    public static final Color WARNING = new Color(0xA15C07);
    public static final Color WARNING_BG = new Color(0xFDF3E3);
    public static final Color WARNING_BORDER = new Color(0xF2D9A8);

    public static final Color INFO = new Color(0x3B5BDB);
    public static final Color INFO_BG = new Color(0xEDF1FE);
    public static final Color INFO_BORDER = new Color(0xC5D2FA);

    public static final Color SIDEBAR_TOP = new Color(0x241040);
    public static final Color SIDEBAR_BOTTOM = new Color(0x4A1F7C);
    public static final Color SIDEBAR_TEXT = new Color(0xE9DFF7);
    public static final Color SIDEBAR_MUTED = new Color(0xB7A4D6);

    // ------------------------------------------------------------------- fonts
    private static final String FAMILY = pickFamily();

    private static String pickFamily() {
        String override = System.getProperty("metro.font");
        if (override != null && !override.isBlank()) {
            return override;
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("mac")) {
            return "Avenir Next";
        }
        if (os.contains("win")) {
            return "Segoe UI";
        }
        return "SansSerif";
    }

    public static Font regular(float size) {
        return new Font(FAMILY, Font.PLAIN, 12).deriveFont(size);
    }

    public static Font bold(float size) {
        return new Font(FAMILY, Font.BOLD, 12).deriveFont(size);
    }

    /** Slightly letter-spaced bold font for small uppercase labels. */
    public static Font caps(float size) {
        return new Font(FAMILY, Font.BOLD, 12).deriveFont(size)
                .deriveFont(Map.of(java.awt.font.TextAttribute.TRACKING, 0.09f));
    }

    // ---------------------------------------------------------------- helpers
    public static Graphics2D prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g;
    }

    public static Shape roundRect(double x, double y, double w, double h, double radius) {
        double r = Math.min(radius, Math.min(w, h) / 2.0);
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }

    public static void fillRounded(Graphics2D g, double x, double y, double w, double h,
                                   double radius, Color fill) {
        if (fill == null || w <= 0 || h <= 0) {
            return;
        }
        g.setColor(fill);
        g.fill(roundRect(x, y, w, h, radius));
    }

    public static void strokeRounded(Graphics2D g, double x, double y, double w, double h,
                                     double radius, Color border, float width) {
        if (border == null || w <= 0 || h <= 0) {
            return;
        }
        g.setColor(border);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double inset = width / 2.0;
        g.draw(roundRect(x + inset, y + inset, w - width, h - width, Math.max(0, radius - inset)));
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color mix(Color a, Color b, float t) {
        float u = 1f - t;
        return new Color(
                Math.round(a.getRed() * u + b.getRed() * t),
                Math.round(a.getGreen() * u + b.getGreen() * t),
                Math.round(a.getBlue() * u + b.getBlue() * t));
    }

    /** Formats a fare the way it is shown across the app, e.g. ₹15 or ₹12.50. */
    public static String money(double amount) {
        if (Math.abs(amount - Math.rint(amount)) < 0.005) {
            return "₹" + Math.round(amount);
        }
        return "₹" + String.format(Locale.ROOT, "%.2f", amount);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Ellipsizes text so it fits within maxWidth pixels. */
    public static String ellipsize(String text, FontMetrics fm, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "…";
        int ellipsisWidth = fm.stringWidth(ellipsis);
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end)) + ellipsisWidth > maxWidth) {
            end--;
        }
        return text.substring(0, Math.max(0, end)).trim() + ellipsis;
    }
}
