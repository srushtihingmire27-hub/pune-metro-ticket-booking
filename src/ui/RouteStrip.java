package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import model.Station;

/** Horizontal metro-line style route strip used on the ticket details card. */
public class RouteStrip extends JComponent {

    private static final int STRIP_HEIGHT = 70;
    private List<Station> route = new ArrayList<>();

    public RouteStrip() {
        setOpaque(false);
    }

    public void setRoute(List<Station> stations) {
        this.route = stations == null ? new ArrayList<>() : new ArrayList<>(stations);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int n = route.size();
        if (n == 0) {
            g2.setFont(Theme.regular(13.5f));
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("No route information available.", 4, 34);
            g2.dispose();
            return;
        }

        int padX = Math.min(34, Math.max(14, w / 24));
        double cellW = (w - 2.0 * padX) / n;
        int lineY = 15;
        double[] centers = new double[n];
        for (int i = 0; i < n; i++) {
            centers[i] = padX + cellW * i + cellW / 2.0;
        }

        // Metro line
        g2.setColor(Theme.PRIMARY_SOFT_2);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (n > 1) {
            g2.drawLine((int) Math.round(centers[0]), lineY, (int) Math.round(centers[n - 1]), lineY);
        }

        for (int i = 0; i < n; i++) {
            int cx = (int) Math.round(centers[i]);
            boolean first = i == 0;
            boolean last = i == n - 1;
            if (first || last) {
                g2.setColor(first ? Theme.PRIMARY : Theme.PRIMARY_DARK);
                g2.fillOval(cx - 7, lineY - 7, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 2, lineY - 2, 4, 4);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 5, lineY - 5, 10, 10);
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(2.3f));
                g2.drawOval(cx - 5, lineY - 5, 10, 10);
            }

            Font nameFont = (first || last) ? Theme.bold(13.5f) : Theme.regular(13f);
            g2.setFont(nameFont);
            FontMetrics fm = g2.getFontMetrics();
            int maxW = Math.max(20, (int) cellW - 10);
            String name = Theme.ellipsize(route.get(i).getStationName(), fm, maxW);
            int nameW = fm.stringWidth(name);
            g2.setColor((first || last) ? Theme.TEXT : Theme.TEXT_SECONDARY);
            g2.drawString(name, cx - nameW / 2f, 39);

            if (cellW >= 88) {
                String tag = first ? "SOURCE" : last ? "DESTINATION" : "";
                if (!tag.isEmpty()) {
                    g2.setFont(Theme.caps(9f));
                    FontMetrics tfm = g2.getFontMetrics();
                    int tagW = tfm.stringWidth(tag);
                    g2.setColor(Theme.TEXT_MUTED);
                    g2.drawString(tag, cx - tagW / 2f, 56);
                }
            }
        }
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(320, STRIP_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(200, STRIP_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, STRIP_HEIGHT);
    }
}
