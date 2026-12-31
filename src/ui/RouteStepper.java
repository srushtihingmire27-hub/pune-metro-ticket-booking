package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import model.Station;

/** Vertical station-by-station route list used in the booking preview. */
public class RouteStepper extends JComponent {

    private static final int ROW_HEIGHT = 44;
    private List<Station> route = new ArrayList<>();

    public RouteStepper() {
        setOpaque(false);
    }

    public void setRoute(List<Station> stations) {
        this.route = stations == null ? new ArrayList<>() : new ArrayList<>(stations);
        revalidate();
        repaint();
    }

    public List<Station> getRoute() {
        return new ArrayList<>(route);
    }

    private int contentHeight() {
        return Math.max(1, route.size()) * ROW_HEIGHT + 8;
    }

    @Override
    protected void paintComponent(Graphics g) {
        int n = route.size();
        if (n == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int top = 4;
        int axisX = 13;

        // connecting line
        g2.setColor(Theme.PRIMARY_SOFT_2);
        g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int firstY = top + ROW_HEIGHT / 2;
        int lastY = top + (n - 1) * ROW_HEIGHT + ROW_HEIGHT / 2;
        if (n > 1) {
            g2.drawLine(axisX, firstY, axisX, lastY);
        }

        for (int i = 0; i < n; i++) {
            int cy = top + i * ROW_HEIGHT + ROW_HEIGHT / 2;
            boolean first = i == 0;
            boolean last = i == n - 1;

            if (first) {
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(axisX - 7, cy - 7, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(axisX - 2, cy - 2, 4, 4);
            } else if (last) {
                g2.setColor(Theme.PRIMARY_DARK);
                g2.fillOval(axisX - 7, cy - 7, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(axisX - 2, cy - 2, 4, 4);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillOval(axisX - 5, cy - 5, 10, 10);
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(2.4f));
                g2.drawOval(axisX - 5, cy - 5, 10, 10);
            }

            String tag = first ? "SOURCE" : last ? "DESTINATION" : null;
            int tagW = 0;
            if (tag != null) {
                g2.setFont(Theme.caps(9.5f));
                FontMetrics tfm = g2.getFontMetrics();
                tagW = tfm.stringWidth(tag);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(tag, w - tagW - 2, cy + (tfm.getAscent() - tfm.getDescent()) / 2f);
            }

            Font nameFont = (first || last) ? Theme.bold(14.5f) : Theme.regular(14.2f);
            g2.setFont(nameFont);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor((first || last) ? Theme.TEXT : Theme.TEXT_SECONDARY);
            int maxNameW = Math.max(20, w - 36 - (tagW > 0 ? tagW + 14 : 0));
            String name = Theme.ellipsize(route.get(i).getStationName(), fm, maxNameW);
            g2.drawString(name, 36, cy + (fm.getAscent() - fm.getDescent()) / 2f);
        }
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, contentHeight());
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(140, contentHeight());
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, contentHeight());
    }
}
