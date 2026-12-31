package ui;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Small hand-drawn vector icons (24x24 view box) so the UI keeps a crisp,
 * consistent look on every platform without image assets or icon fonts.
 */
public final class Icons {

    private Icons() {
    }

    /** Returns a standard Swing icon. */
    public static Icon icon(String name, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                paint(g, name, x, y, size, color);
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** Paints an icon with its top-left corner at (x, y). */
    public static void paint(Graphics g0, String name, double x, double y, double size, Color color) {
        if (name == null || color == null || size <= 0) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        Theme.prepare(g);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(color);
        BasicStroke stroke = new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g.setStroke(stroke);

        switch (name) {
            case "grid" -> {
                fillRound(g, 3.6, 3.6, 7.2, 7.2, 2.1);
                fillRound(g, 13.2, 3.6, 7.2, 7.2, 2.1);
                fillRound(g, 3.6, 13.2, 7.2, 7.2, 2.1);
                fillRound(g, 13.2, 13.2, 7.2, 7.2, 2.1);
            }
            case "ticket" -> {
                g.draw(Theme.roundRect(3.2, 5.4, 17.6, 13.2, 2.6));
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        1f, new float[]{1.8f, 2.2f}, 0f));
                line(g, 15, 7.2, 15, 16.8);
                g.setStroke(stroke);
                line(g, 6.4, 10, 11.2, 10);
                line(g, 6.4, 14, 9.8, 14);
            }
            case "search" -> {
                g.draw(new Ellipse2D.Double(4.0, 4.0, 12.4, 12.4));
                g.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                line(g, 15.2, 15.2, 20.3, 20.3);
            }
            case "clock" -> {
                g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
                Path2D p = new Path2D.Double();
                p.moveTo(12, 7.3);
                p.lineTo(12, 12.3);
                p.lineTo(15.6, 14.5);
                g.draw(p);
            }
            case "closeCircle" -> {
                g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
                line(g, 9, 9, 15, 15);
                line(g, 15, 9, 9, 15);
            }
            case "close" -> {
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                line(g, 6, 6, 18, 18);
                line(g, 18, 6, 6, 18);
            }
            case "check" -> {
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D p = new Path2D.Double();
                p.moveTo(4.8, 12.6);
                p.lineTo(9.8, 17.4);
                p.lineTo(19.2, 7.2);
                g.draw(p);
            }
            case "checkCircle" -> {
                g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
                Path2D p = new Path2D.Double();
                p.moveTo(8.1, 12.2);
                p.lineTo(10.9, 15.0);
                p.lineTo(16.0, 9.3);
                g.draw(p);
            }
            case "arrowRight" -> {
                line(g, 4.5, 12, 19, 12);
                Path2D p = new Path2D.Double();
                p.moveTo(13.8, 6.8);
                p.lineTo(19, 12);
                p.lineTo(13.8, 17.2);
                g.draw(p);
            }
            case "chevronDown" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(6.5, 9.5);
                p.lineTo(12, 15);
                p.lineTo(17.5, 9.5);
                g.draw(p);
            }
            case "chevronRight" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(9.5, 6.5);
                p.lineTo(15, 12);
                p.lineTo(9.5, 17.5);
                g.draw(p);
            }
            case "swap" -> {
                line(g, 8.6, 5.2, 8.6, 18.8);
                Path2D a = new Path2D.Double();
                a.moveTo(5.2, 8.6);
                a.lineTo(8.6, 5.2);
                a.lineTo(12.0, 8.6);
                g.draw(a);
                line(g, 15.4, 18.8, 15.4, 5.2);
                Path2D b = new Path2D.Double();
                b.moveTo(12.0, 15.4);
                b.lineTo(15.4, 18.8);
                b.lineTo(18.8, 15.4);
                g.draw(b);
            }
            case "info" -> {
                g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
                line(g, 12, 11, 12, 16.2);
                fillCircle(g, 12, 7.9, 1.15);
            }
            case "alert" -> {
                g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
                line(g, 12, 7.1, 12, 12.8);
                fillCircle(g, 12, 16.4, 1.15);
            }
            case "user" -> {
                g.draw(new Ellipse2D.Double(8.1, 4.2, 7.8, 7.8));
                g.draw(new Arc2D.Double(4.6, 13.6, 14.8, 14.4, 0, 180, Arc2D.OPEN));
            }
            case "train" -> {
                g.draw(Theme.roundRect(5.2, 2.8, 13.6, 14.6, 3.4));
                line(g, 8.2, 8.4, 15.8, 8.4);
                fillCircle(g, 9.0, 13.2, 1.05);
                fillCircle(g, 15.0, 13.2, 1.05);
                line(g, 8.2, 17.5, 6.5, 21.2);
                line(g, 15.8, 17.5, 17.5, 21.2);
            }
            case "refresh" -> {
                // Circular arrow: an open ring with a solid arrow head at the top-right.
                g.draw(new Arc2D.Double(4.8, 4.8, 14.4, 14.4, 75, -295, Arc2D.OPEN));
                double a = Math.toRadians(75);
                double r = 7.2;
                double sx = 12 + r * Math.cos(a);
                double sy = 12 - r * Math.sin(a);
                double tx = Math.sin(a);
                double ty = Math.cos(a);
                double nx = Math.cos(a);
                double ny = -Math.sin(a);
                Path2D head = new Path2D.Double();
                head.moveTo(sx + tx * 4.4, sy + ty * 4.4);
                head.lineTo(sx - tx * 1.6 + nx * 3.1, sy - ty * 1.6 + ny * 3.1);
                head.lineTo(sx - tx * 1.6 - nx * 3.1, sy - ty * 1.6 - ny * 3.1);
                head.closePath();
                g.fill(head);
            }
            case "rupee" -> {
                g.setFont(Theme.bold(19f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("₹", (24 - fm.stringWidth("₹")) / 2f, (24 - fm.getHeight()) / 2f + fm.getAscent());
            }
            default -> {
                // Fallback: a neutral dot so an unknown icon name never crashes the UI.
                fillCircle(g, 12, 12, 3);
            }
        }
        g.dispose();
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void fillRound(Graphics2D g, double x, double y, double w, double h, double r) {
        g.fill(Theme.roundRect(x, y, w, h, r));
    }

    private static void fillCircle(Graphics2D g, double cx, double cy, double r) {
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }
}
