package ui;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Station;
import model.ticket;

/** Landing page: brand hero, live stats and quick actions. */
public class DashboardView {

    private final AppNavigator nav;
    private final JScrollPane scroll;
    private final JLabel totalValue = new JLabel("0");
    private final JLabel activeValue = new JLabel("0");
    private final JLabel cancelledValue = new JLabel("0");
    private final JLabel stationsValue = new JLabel("0");

    public DashboardView(AppNavigator nav) {
        this.nav = nav;
        Page page = new Page();

        page.addSection(new HeroPanel(), 18);

        ResponsiveGrid stats = new ResponsiveGrid(180, 16, 92);
        stats.add(new StatCard("ticket", "Total bookings", totalValue, Theme.PRIMARY_SOFT, Theme.PRIMARY));
        stats.add(new StatCard("checkCircle", "Active tickets", activeValue, Theme.SUCCESS_BG, Theme.SUCCESS));
        stats.add(new StatCard("closeCircle", "Cancelled tickets", cancelledValue, Theme.DANGER_BG, Theme.DANGER));
        stats.add(new StatCard("train", "Network stations", stationsValue, Theme.INFO_BG, Theme.INFO));
        page.addSection(stats, 24);

        page.addSection(Ui.text("Quick actions", Theme.bold(17f), Theme.TEXT), 10);

        ResponsiveGrid actions = new ResponsiveGrid(178, 16, 148);
        actions.add(new ActionCard("ticket", "Book Ticket",
                "Plan your trip &amp;<br>check the fare instantly",
                () -> nav.showPage(AppNavigator.PAGE_BOOK)));
        actions.add(new ActionCard("search", "View Booking",
                "Look up any ticket<br>with its Ticket ID",
                () -> nav.showPage(AppNavigator.PAGE_DETAILS)));
        actions.add(new ActionCard("clock", "Booking History",
                "See every booking<br>in one place",
                () -> nav.showPage(AppNavigator.PAGE_HISTORY)));
        actions.add(new ActionCard("closeCircle", "Cancel Ticket",
                "Cancel an active<br>ticket in seconds",
                () -> nav.showPage(AppNavigator.PAGE_CANCEL)));
        page.addSection(actions, 0);

        scroll = page.wrap();
        refresh();
    }

    public JComponent component() {
        return scroll;
    }

    /** Re-reads bookings and stations from the backend. */
    public void refresh() {
        List<ticket> all = nav.backend().allTickets();
        int active = 0;
        int cancelled = 0;
        for (ticket t : all) {
            if ("CANCELLED".equalsIgnoreCase(t.getStatus())) {
                cancelled++;
            } else if ("BOOKED".equalsIgnoreCase(t.getStatus())) {
                active++;
            }
        }
        totalValue.setText(String.valueOf(all.size()));
        activeValue.setText(String.valueOf(active));
        cancelledValue.setText(String.valueOf(cancelled));
        stationsValue.setText(String.valueOf(nav.stations().size()));
    }

    // ------------------------------------------------------------------ hero
    private final class HeroPanel extends JPanel {

        HeroPanel() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(24, 30, 26, 250));

            PillLabel eyebrow = new PillLabel("PUNE METRO RAIL", "train",
                    new Color(255, 255, 255, 34), Color.WHITE);
            eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel title = Ui.text("Travel smart across Pune.", Theme.bold(31f), Color.WHITE);
            JLabel subtitle = new JLabel("<html><div style='width: 450px;'>"
                    + "Book metro tickets in seconds, preview your shortest route and manage every journey in one place."
                    + "</div></html>");
            subtitle.setFont(Theme.regular(13.5f));
            subtitle.setForeground(new Color(255, 255, 255, 208));
            subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            MetroButton book = new MetroButton("Book Ticket", "ticket", MetroButton.Kind.HERO_LIGHT);
            book.addActionListener(e -> nav.showPage(AppNavigator.PAGE_BOOK));
            MetroButton view = new MetroButton("View Booking", "search", MetroButton.Kind.HERO_OUTLINE);
            view.addActionListener(e -> nav.showPage(AppNavigator.PAGE_DETAILS));
            JPanel buttons = Ui.hbox(book, 10, view);
            buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(eyebrow);
            add(Box.createVerticalStrut(12));
            add(title);
            add(Box.createVerticalStrut(8));
            add(subtitle);
            add(Box.createVerticalStrut(18));
            add(buttons);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.prepare(g2);
            int w = getWidth();
            int h = getHeight();
            int cardH = h - 3;

            Theme.fillRounded(g2, 0, 3, w, cardH, 22, new Color(58, 23, 94, 44));
            g2.setPaint(new GradientPaint(0, 0, new Color(0x2E1350), w, cardH, new Color(0x6E37AC)));
            g2.fill(Theme.roundRect(0, 0, w, cardH, 22));

            Shape oldClip = g2.getClip();
            g2.clip(Theme.roundRect(0, 0, w, cardH, 22));

            g2.setColor(new Color(255, 255, 255, 14));
            g2.fillOval(w - 238, -100, 300, 300);
            g2.setColor(new Color(255, 255, 255, 9));
            g2.fillOval(w - 132, 76, 210, 210);
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(new Color(255, 255, 255, 38));
            g2.drawOval(w - 238, -100, 300, 300);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawOval(w - 132, 76, 210, 210);

            // Floating metro ticket illustration
            Graphics2D t = (Graphics2D) g2.create();
            double cx = w - 142;
            double cy = cardH / 2.0;
            t.rotate(Math.toRadians(-8), cx, cy);
            int tw = 152;
            int th = 88;
            int tx = (int) Math.round(cx - tw / 2.0);
            int ty = (int) Math.round(cy - th / 2.0);

            Theme.fillRounded(t, tx, ty + 6, tw, th, 16, new Color(24, 8, 44, 70));
            Theme.fillRounded(t, tx, ty, tw, th, 16, new Color(255, 255, 255, 34));
            Theme.strokeRounded(t, tx + 0.5, ty + 0.5, tw - 1, th - 1, 16, new Color(255, 255, 255, 96), 1.2f);

            // perforation line
            t.setColor(new Color(255, 255, 255, 100));
            t.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, new float[]{2.4f, 4.2f}, 0f));
            t.drawLine(tx + tw - 42, ty + 11, tx + tw - 42, ty + th - 11);

            Theme.fillRounded(t, tx + 14, ty + 15, 36, 36, 10, new Color(255, 255, 255, 44));
            Icons.paint(t, "train", tx + 22, ty + 23, 20, Color.WHITE);
            Theme.fillRounded(t, tx + 14, ty + 60, 58, 6, 3, new Color(255, 255, 255, 210));
            Theme.fillRounded(t, tx + 14, ty + 71, 38, 5, 2.5, new Color(255, 255, 255, 125));

            int badge = 24;
            int bx = tx + tw - 42 + (42 - badge) / 2;
            int by = ty + (th - badge) / 2;
            Theme.fillRounded(t, bx, by, badge, badge, 8, new Color(255, 255, 255, 40));
            Icons.paint(t, "arrowRight", bx + 5, by + 5, 14, Color.WHITE);
            t.dispose();

            g2.setClip(oldClip);
            g2.dispose();
        }
    }

    // ----------------------------------------------------------- action card
    private static final class ActionCard extends RoundedPanel {
        private boolean hover;

        ActionCard(String icon, String title, String descriptionHtml, Runnable onClick) {
            super(16, Theme.CARD, Theme.BORDER, 0);
            setBorder(BorderFactory.createEmptyBorder(15, 16, 14, 12));
            setLayout(new GridBagLayout());

            IconTile tile = new IconTile(icon, 38, Theme.PRIMARY_SOFT, Theme.PRIMARY);
            JLabel arrow = new JLabel(Icons.icon("arrowRight", 18, Theme.PRIMARY));
            JLabel titleLabel = Ui.text(title, Theme.bold(15f), Theme.TEXT);
            JLabel descLabel = new JLabel("<html>" + descriptionHtml + "</html>");
            descLabel.setFont(Theme.regular(12.2f));
            descLabel.setForeground(Theme.TEXT_SECONDARY);

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.gridy = 0;
            gc.anchor = GridBagConstraints.WEST;
            gc.insets = new Insets(0, 0, 12, 0);
            add(tile, gc);

            gc.gridx = 1;
            gc.weightx = 1;
            gc.anchor = GridBagConstraints.EAST;
            gc.insets = new Insets(0, 0, 12, 4);
            add(arrow, gc);

            gc.gridx = 0;
            gc.gridy = 1;
            gc.gridwidth = 2;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.anchor = GridBagConstraints.WEST;
            gc.insets = new Insets(0, 0, 4, 0);
            add(titleLabel, gc);

            gc.gridx = 0;
            gc.gridy = 2;
            gc.gridwidth = 2;
            gc.weightx = 1;
            gc.weighty = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.anchor = GridBagConstraints.NORTHWEST;
            gc.insets = new Insets(0, 0, 0, 0);
            add(descLabel, gc);

            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        onClick.run();
                    }
                }
            };
            addMouseListener(mouse);
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        onClick.run();
                    }
                }
            });
        }

        @Override
        protected void paintSurface(Graphics2D g2, int w, int h) {
            if (hover) {
                Theme.fillRounded(g2, 0, 2, w, h - 2, radius, Theme.alpha(Theme.PRIMARY_DARK, 26));
                Theme.fillRounded(g2, 0, 0, w, h - 2, radius, new Color(0xFCFAFF));
                Theme.strokeRounded(g2, 0.5, 0.5, w - 1, h - 3, radius, new Color(0xC3A6E2), 1.3f);
            } else {
                Theme.fillRounded(g2, 0, 0, w, h, radius, fill);
                Theme.strokeRounded(g2, 0.5, 0.5, w - 1, h - 1, radius, borderColor, 1.15f);
            }
        }
    }
}
