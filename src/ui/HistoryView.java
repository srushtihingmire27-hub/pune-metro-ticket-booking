package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import model.Station;
import model.passenger;
import model.ticket;

/**
 * Booking History page: every ticket from ticketmanager in a clean table.
 * Rows refresh automatically after bookings and cancellations.
 */
public class HistoryView {

    private static final String[] COLUMNS = {
            "Ticket ID", "Passenger", "Passenger ID", "From", "To", "Stops", "Fare", "Status"
    };
    private static final int ROW_HEIGHT = 46;
    private static final int HEADER_HEIGHT = 40;

    private final AppNavigator nav;
    private final JScrollPane scroll;
    private final Page page = new Page();

    private final JLabel totalValue = new JLabel("0");
    private final JLabel activeValue = new JLabel("0");
    private final JLabel cancelledValue = new JLabel("0");
    private final JLabel countLabel = Ui.text(" ", Theme.regular(12f), Theme.TEXT_MUTED);

    private final List<Row> rows = new ArrayList<>();
    private final HistoryModel model = new HistoryModel();
    private final JTable table = new JTable(model);
    private final JScrollPane tableScroll;
    private final JPanel tableHolder = Ui.vbox();
    private final JPanel emptyHolder = Ui.vbox();

    private static final class Row {
        ticket ticket;
        int stops;
        String referenceId;
    }

    public HistoryView(AppNavigator nav) {
        this.nav = nav;

        // ---- KPI row
        ResponsiveGrid stats = new ResponsiveGrid(200, 16, 92);
        stats.add(new StatCard("ticket", "Total bookings", totalValue, Theme.PRIMARY_SOFT, Theme.PRIMARY));
        stats.add(new StatCard("checkCircle", "Active tickets", activeValue, Theme.SUCCESS_BG, Theme.SUCCESS));
        stats.add(new StatCard("closeCircle", "Cancelled tickets", cancelledValue, Theme.DANGER_BG, Theme.DANGER));
        page.addSection(stats, 18);

        // ---- Table card
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        configureTable();

        tableScroll = new JScrollPane(table);
        tableScroll.setBorder(null);
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        tableScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        ClippedRoundedPanel tableBox = new ClippedRoundedPanel(12, Color.WHITE, Theme.BORDER, 0);
        tableBox.setLayout(new BorderLayout());
        tableBox.add(tableScroll, BorderLayout.CENTER);
        tableHolder.add(tableBox);
        tableHolder.setVisible(false);

        buildEmptyState();

        MetroButton refreshButton = MetroButton.secondary("Refresh", "refresh").compact();
        refreshButton.setToolTipText("Reload bookings from TicketManager");
        refreshButton.addActionListener(e -> refresh());

        JPanel headerLeft = Ui.vbox(
                Ui.text("All bookings", Theme.bold(17f), Theme.TEXT),
                3,
                Ui.text("Double-click a row to open that ticket's details.", Theme.regular(12.3f),
                        Theme.TEXT_SECONDARY));
        JPanel header = Ui.hbox(headerLeft, null, refreshButton);

        card.add(header);
        card.add(Box.createVerticalStrut(14));
        card.add(tableHolder);
        card.add(emptyHolder);
        card.add(Box.createVerticalStrut(12));
        card.add(countLabel);

        page.addSection(card, 0);
        scroll = page.wrap();
    }

    public JComponent component() {
        return scroll;
    }

    public void onShow() {
        refresh();
    }

    /** Reloads all tickets, stats and the table from the backend. */
    public void refresh() {
        rows.clear();
        List<ticket> all = nav.backend().allTickets();
        int active = 0;
        int cancelled = 0;
        for (ticket t : all) {
            List<Station> route = nav.backend().findRoute(t.getSource(), t.getDestination());
            Row row = new Row();
            row.ticket = t;
            row.stops = route.isEmpty() ? 0 : Math.max(0, route.size() - 1);
            String ref = t.getPassenger().getReferenceId();
            row.referenceId = (ref == null || ref.isBlank()) ? "—" : ref;
            rows.add(row);
            if ("CANCELLED".equalsIgnoreCase(t.getStatus())) {
                cancelled++;
            } else if ("BOOKED".equalsIgnoreCase(t.getStatus())) {
                active++;
            }
        }

        totalValue.setText(String.valueOf(all.size()));
        activeValue.setText(String.valueOf(active));
        cancelledValue.setText(String.valueOf(cancelled));
        model.fireTableDataChanged();
        table.clearSelection();

        boolean hasRows = !rows.isEmpty();
        tableHolder.setVisible(hasRows);
        emptyHolder.setVisible(!hasRows);
        if (hasRows) {
            int viewportHeight = rows.size() * ROW_HEIGHT;
            table.setPreferredScrollableViewportSize(new Dimension(600, viewportHeight));
            tableScroll.setPreferredSize(new Dimension(600, HEADER_HEIGHT + viewportHeight));
        }
        countLabel.setText(hasRows
                ? "Showing " + rows.size() + (rows.size() == 1 ? " booking" : " bookings")
                : "No bookings yet");
        tableHolder.revalidate();
        emptyHolder.revalidate();
        page.revalidate();
        page.repaint();
    }

    // ------------------------------------------------------------- table setup
    private void configureTable() {
        table.setRowHeight(ROW_HEIGHT);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(false);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.TEXT);
        table.setFont(Theme.regular(13.5f));
        table.setSelectionBackground(new Color(0xF3EEFA));
        table.setSelectionForeground(Theme.TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setFocusable(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, HEADER_HEIGHT));
        table.getTableHeader().setBackground(new Color(0xFAF9FC));

        TableColumnModel cm = table.getColumnModel();
        int[] pref = {80, 170, 124, 114, 114, 58, 78, 112};
        int[] min = {68, 100, 92, 80, 80, 52, 66, 96};
        int[] alignments = {
                SwingUtilities.LEFT, SwingUtilities.LEFT, SwingUtilities.LEFT, SwingUtilities.LEFT,
                SwingUtilities.LEFT, SwingUtilities.CENTER, SwingUtilities.RIGHT, SwingUtilities.LEFT};
        TableCellRenderer[] renderers = {
                new IdRenderer(), new PassengerRenderer(), new MutedRenderer(), new BaseCell(SwingUtilities.LEFT),
                new BaseCell(SwingUtilities.LEFT), new CenterRenderer(), new FareRenderer(), new StatusRenderer()};

        for (int i = 0; i < COLUMNS.length; i++) {
            cm.getColumn(i).setPreferredWidth(pref[i]);
            cm.getColumn(i).setMinWidth(min[i]);
            cm.getColumn(i).setHeaderRenderer(new HeaderRenderer(alignments[i]));
            cm.getColumn(i).setCellRenderer(renderers[i]);
        }

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0 && row < rows.size()) {
                        nav.openTicketDetails(rows.get(row).ticket.getTicketId());
                    }
                }
            }
        });
    }

    private void buildEmptyState() {
        MetroButton firstBooking = MetroButton.primary("Book Your First Ticket", "ticket").compact();
        firstBooking.addActionListener(e -> nav.showPage(AppNavigator.PAGE_BOOK));
        JPanel content = Ui.vbox(
                new IconTile("clock", 56, Theme.PRIMARY_SOFT, Theme.PRIMARY),
                14,
                Ui.text("No bookings yet", Theme.bold(17f), Theme.TEXT),
                6,
                Ui.html("When you book a ticket, it will appear here with its passenger, route, "
                        + "fare and status.", 360, 13f, Theme.TEXT_SECONDARY),
                14,
                firstBooking);
        emptyHolder.add(Ui.centered(content));
        emptyHolder.setBorder(BorderFactory.createEmptyBorder(26, 0, 30, 0));
        emptyHolder.setVisible(false);
    }

    // ---------------------------------------------------------------- model
    private final class HistoryModel extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Row row = rows.get(rowIndex);
            ticket t = row.ticket;
            passenger p = t.getPassenger();
            return switch (columnIndex) {
                case 0 -> "#" + t.getTicketId();
                case 1 -> p.getPassengerName();
                case 2 -> row.referenceId;
                case 3 -> t.getSource().getStationName();
                case 4 -> t.getDestination().getStationName();
                case 5 -> String.valueOf(row.stops);
                case 6 -> Theme.money(t.getFare());
                case 7 -> t.getStatus();
                default -> "";
            };
        }
    }

    // ------------------------------------------------------------- renderers
    private static Color rowBackground(boolean selected, int row) {
        if (selected) {
            return new Color(0xF3EEFA);
        }
        return row % 2 == 1 ? new Color(0xFBFAFD) : Color.WHITE;
    }

    private static class BaseCell extends JLabel implements TableCellRenderer {
        BaseCell(int alignment) {
            setOpaque(true);
            setHorizontalAlignment(alignment);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setFont(Theme.regular(13.5f));
            setForeground(Theme.TEXT);
            setBackground(rowBackground(isSelected, row));
            return this;
        }
    }

    private static final class IdRenderer extends BaseCell {
        IdRenderer() {
            super(SwingUtilities.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(Theme.bold(13.5f));
            setForeground(Theme.PRIMARY);
            return this;
        }
    }

    private static final class PassengerRenderer extends BaseCell {
        PassengerRenderer() {
            super(SwingUtilities.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(Theme.bold(13.5f));
            return this;
        }
    }

    private static final class MutedRenderer extends BaseCell {
        MutedRenderer() {
            super(SwingUtilities.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setForeground(Theme.TEXT_SECONDARY);
            return this;
        }
    }

    private static final class CenterRenderer extends BaseCell {
        CenterRenderer() {
            super(SwingUtilities.CENTER);
        }
    }

    private static final class FareRenderer extends BaseCell {
        FareRenderer() {
            super(SwingUtilities.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(Theme.bold(13.5f));
            return this;
        }
    }

    /** Header cell: soft background, small uppercase-style label, bottom rule. */
    private static final class HeaderRenderer extends JLabel implements TableCellRenderer {
        HeaderRenderer(int alignment) {
            setOpaque(true);
            setHorizontalAlignment(alignment);
            setFont(Theme.caps(10f));
            setForeground(Theme.TEXT_MUTED);
            setBackground(new Color(0xFAF9FC));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            return this;
        }
    }

    /** Paints the coloured status pill inside the cell. */
    private static final class StatusRenderer extends JPanel implements TableCellRenderer {
        private String status = "";
        private Color background = Color.WHITE;

        StatusRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            status = value == null ? "" : value.toString();
            background = rowBackground(isSelected, row);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.prepare(g2);
            g2.setColor(background);
            g2.fillRect(0, 0, getWidth(), getHeight());
            Badge badge = Badge.status(status);
            Dimension d = badge.getPreferredSize();
            badge.setSize(d);
            g2.translate(12, Math.max(0, (getHeight() - d.height) / 2));
            badge.paint(g2);
            g2.dispose();
        }
    }
}
