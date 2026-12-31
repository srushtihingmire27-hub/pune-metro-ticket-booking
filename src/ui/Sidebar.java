package ui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Branded left navigation rail. */
public class Sidebar extends JPanel {

    private final Map<String, NavButton> buttons = new LinkedHashMap<>();

    public Sidebar(Consumer<String> onNavigate, int stationCount) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(26, 18, 20, 18));
        setPreferredSize(new Dimension(252, 720));

        JPanel brandText = Ui.vbox(
                Ui.text("Pune Metro", Theme.bold(20f), Color.WHITE),
                1,
                Ui.text("TICKET BOOKING", Theme.caps(9.5f), Theme.SIDEBAR_MUTED));
        JPanel brand = Ui.hbox(new BrandMark(), 12, brandText);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(brand);
        add(Box.createVerticalStrut(32));

        JLabel menu = Ui.text("MENU", Theme.caps(10f), Theme.SIDEBAR_MUTED);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        add(menu);
        add(Box.createVerticalStrut(10));

        addNav(AppNavigator.PAGE_DASHBOARD, "Dashboard", "grid", onNavigate);
        addNav(AppNavigator.PAGE_BOOK, "Book Ticket", "ticket", onNavigate);
        addNav(AppNavigator.PAGE_DETAILS, "Ticket Details", "search", onNavigate);
        addNav(AppNavigator.PAGE_HISTORY, "Booking History", "clock", onNavigate);
        addNav(AppNavigator.PAGE_CANCEL, "Cancel Ticket", "closeCircle", onNavigate);

        add(Box.createVerticalGlue());

        RoundedPanel liveCard = new RoundedPanel(14, new Color(255, 255, 255, 18), new Color(255, 255, 255, 34), 0);
        liveCard.setLayout(new BoxLayout(liveCard, BoxLayout.Y_AXIS));
        liveCard.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        liveCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        PillLabel live = PillLabel.dot("NETWORK LIVE", new Color(0x4ADE80), new Color(255, 255, 255, 22),
                new Color(0xDCFCE7));
        live.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel stations = Ui.text(stationCount + " stations connected", Theme.bold(13f), Color.WHITE);
        JLabel note = Ui.text("Shortest route, every time.", Theme.regular(11.8f), Theme.SIDEBAR_MUTED);
        liveCard.add(live);
        liveCard.add(Box.createVerticalStrut(10));
        liveCard.add(stations);
        liveCard.add(Box.createVerticalStrut(3));
        liveCard.add(note);
        liveCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, liveCard.getPreferredSize().height));
        add(liveCard);

        add(Box.createVerticalStrut(14));
        JLabel version = Ui.text("Pune Metro GUI  •  v1.0", Theme.regular(10.8f), Theme.SIDEBAR_MUTED);
        version.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        add(version);
    }

    private void addNav(String page, String label, String icon, Consumer<String> onNavigate) {
        NavButton button = new NavButton(label, icon);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> onNavigate.accept(page));
        buttons.put(page, button);
        add(button);
        add(Box.createVerticalStrut(5));
    }

    public void setActive(String page) {
        for (Map.Entry<String, NavButton> entry : buttons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(page));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR_TOP, w, h, Theme.SIDEBAR_BOTTOM));
        g2.fillRect(0, 0, w, h);

        // Subtle decorative shapes
        g2.setColor(new Color(255, 255, 255, 11));
        g2.fillOval(-110, h - 210, 260, 260);
        g2.setColor(new Color(255, 255, 255, 8));
        g2.fillOval(w - 95, 92, 180, 180);
        g2.setColor(new Color(255, 255, 255, 28));
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawOval(-60, h - 150, 160, 160);
        g2.dispose();
    }

    /** White rounded tile with the metro train glyph. */
    private static final class BrandMark extends JComponent {
        BrandMark() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.prepare(g2);
            int s = Math.min(getWidth(), getHeight());
            int x = (getWidth() - s) / 2;
            int y = (getHeight() - s) / 2;
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fill(Theme.roundRect(x, y + 2, s, s, s * 0.30));
            g2.setColor(Color.WHITE);
            g2.fill(Theme.roundRect(x, y, s, s, s * 0.30));
            Icons.paint(g2, "train", x + s * 0.19, y + s * 0.19, s * 0.62, Theme.PRIMARY);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(42, 42);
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
}
