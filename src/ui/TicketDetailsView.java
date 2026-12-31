package ui;

import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Station;
import model.passenger;
import model.ticket;

/**
 * Ticket Details page. Searches via ticketmanager.getTicketHistory(id) and
 * reads passenger, journey, fare and status straight from the ticket object.
 */
public class TicketDetailsView {

    private static final String STATE_EMPTY = "empty";
    private static final String STATE_NOT_FOUND = "notFound";
    private static final String STATE_TICKET = "ticket";

    private final AppNavigator nav;
    private final JScrollPane scroll;

    private final MetroTextField ticketField = new MetroTextField("e.g. 1");
    private final JLabel errorLabel = Ui.errorLabel();
    private final JPanel emptyPanel;
    private final JPanel notFoundPanel;
    private final JLabel notFoundText = Ui.html("", 340, 13f, Theme.TEXT_SECONDARY);
    private final JPanel ticketHolder = Ui.vbox();
    private final JPanel resultHost = Ui.vbox();
    private final Page page = new Page();

    private Integer displayedTicketId = null;
    private String state = STATE_EMPTY;

    public TicketDetailsView(AppNavigator nav) {
        this.nav = nav;

        // ---- Search card
        RoundedPanel searchCard = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        searchCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        searchCard.setLayout(new BoxLayout(searchCard, BoxLayout.Y_AXIS));

        MetroButton searchButton = MetroButton.primary("Search Ticket", "search");
        searchButton.addActionListener(e -> search());
        ticketField.addActionListener(e -> search());
        Ui.onChange(ticketField, () -> {
            ticketField.setError(false);
            Ui.setError(errorLabel, null);
        });

        JPanel searchRow = Ui.hbox(ticketField, 10, searchButton);
        searchCard.add(Ui.text("Find a booking", Theme.bold(18f), Theme.TEXT));
        searchCard.add(Box.createVerticalStrut(4));
        searchCard.add(Ui.text("Enter the Ticket ID you received when booking.", Theme.regular(13f),
                Theme.TEXT_SECONDARY));
        searchCard.add(Box.createVerticalStrut(12));
        searchCard.add(Ui.text("Ticket ID", Theme.bold(12.5f), Theme.TEXT_SECONDARY));
        searchCard.add(Box.createVerticalStrut(6));
        searchCard.add(searchRow);
        searchCard.add(errorLabel);

        // ---- Result states
        emptyPanel = buildEmptyPanel();
        notFoundPanel = buildNotFoundPanel();
        ticketHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JPanel panel : new JPanel[]{emptyPanel, notFoundPanel, ticketHolder}) {
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            resultHost.add(panel);
        }
        showState(STATE_EMPTY);

        page.addSection(searchCard, 18);
        page.addSection(resultHost, 0);
        scroll = page.wrap();
    }

    public JComponent component() {
        return scroll;
    }

    /** Called each time the page becomes visible. */
    public void onShow() {
        refresh();
    }

    /** Re-reads the displayed ticket from the backend (e.g. after a cancellation). */
    public void refresh() {
        if (displayedTicketId == null) {
            return;
        }
        ticket t = nav.backend().getTicket(displayedTicketId);
        if (t == null) {
            showNotFound(displayedTicketId);
        } else {
            showTicket(t);
        }
    }

    /** Used by "View Ticket" / history double-click: fills the field and searches. */
    public void searchById(int ticketId) {
        ticketField.setText(String.valueOf(ticketId));
        ticketField.setError(false);
        Ui.setError(errorLabel, null);
        lookup(ticketId);
    }

    private void search() {
        String raw = ticketField.value();
        if (raw.isEmpty()) {
            ticketField.setError(true);
            Ui.setError(errorLabel, "Please enter a Ticket ID.");
            displayedTicketId = null;
            showState(STATE_EMPTY);
            ticketField.requestFocusInWindow();
            return;
        }
        int id;
        try {
            id = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            ticketField.setError(true);
            Ui.setError(errorLabel, "Ticket ID must be a number, e.g. 1.");
            displayedTicketId = null;
            showState(STATE_EMPTY);
            return;
        }
        ticketField.setError(false);
        Ui.setError(errorLabel, null);
        lookup(id);
    }

    private void lookup(int id) {
        ticket t = nav.backend().getTicket(id);
        if (t == null) {
            displayedTicketId = null;
            showNotFound(id);
        } else {
            displayedTicketId = id;
            showTicket(t);
        }
    }

    private void showState(String newState) {
        state = newState;
        emptyPanel.setVisible(STATE_EMPTY.equals(newState));
        notFoundPanel.setVisible(STATE_NOT_FOUND.equals(newState));
        ticketHolder.setVisible(STATE_TICKET.equals(newState));
        resultHost.revalidate();
        resultHost.repaint();
        page.revalidate();
    }

    private void showNotFound(int id) {
        displayedTicketId = null;
        List<ticket> all = nav.backend().allTickets();
        StringBuilder text = new StringBuilder("We couldn't find a booking with Ticket ID #").append(id)
                .append(". Please check the ID and try again.");
        if (!all.isEmpty()) {
            text.append(" Existing Ticket IDs: ");
            int shown = Math.min(all.size(), 6);
            for (int i = 0; i < shown; i++) {
                text.append("#").append(all.get(i).getTicketId());
                if (i < shown - 1) {
                    text.append(", ");
                }
            }
            if (all.size() > shown) {
                text.append("…");
            }
        }
        notFoundText.setText("<html><div style='width: 340px;'>" + text + "</div></html>");
        showState(STATE_NOT_FOUND);
    }

    private void showTicket(ticket t) {
        RoundedPanel card = buildTicketCard(t);
        ticketHolder.removeAll();
        ticketHolder.add(card);
        ticketHolder.revalidate();
        ticketHolder.repaint();
        showState(STATE_TICKET);
    }

    // ------------------------------------------------------------ state cards
    private JPanel buildEmptyPanel() {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        card.setLayout(new BorderLayout());
        JPanel row = Ui.hbox(
                new IconTile("search", 54, Theme.PRIMARY_SOFT, Theme.PRIMARY),
                16,
                Ui.vbox(
                        Ui.text("No ticket selected", Theme.bold(17f), Theme.TEXT),
                        6,
                        Ui.html("Search with a Ticket ID to view passenger details, journey, "
                                + "fare and current status.", 360, 13f, Theme.TEXT_SECONDARY)));
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildNotFoundPanel() {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        card.setLayout(new BorderLayout());
        JPanel row = Ui.hbox(
                new IconTile("alert", 54, Theme.DANGER_BG, Theme.DANGER),
                16,
                Ui.vbox(
                        Ui.text("Ticket not found", Theme.bold(17f), Theme.TEXT),
                        6,
                        notFoundText));
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------- ticket UI
    private RoundedPanel buildTicketCard(ticket t) {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Header
        JPanel headerLeft = Ui.vbox(
                Ui.section("TICKET"),
                3,
                Ui.text("#" + t.getTicketId(), Theme.bold(24f), Theme.TEXT));
        JPanel header = Ui.hbox(headerLeft, null, Badge.status(t.getStatus()));

        // Passenger
        passenger p = t.getPassenger();
        String referenceId = p.getReferenceId();
        if (referenceId == null || referenceId.isBlank()) {
            referenceId = "—";
        }
        JPanel passengerSection = Ui.vbox(
                Ui.section("PASSENGER"),
                7,
                Ui.text(p.getPassengerName(), Theme.bold(17f), Theme.TEXT),
                10,
                Ui.columns(16, new double[]{1, 0.55, 0.8},
                        infoStat("Passenger ID", referenceId, false),
                        infoStat("Age", String.valueOf(p.getAge()), false),
                        infoStat("Passenger No.", String.valueOf(p.getPassengerId()), false)));

        // Journey
        List<Station> route = nav.backend().findRoute(t.getSource(), t.getDestination());
        int stops = route.isEmpty() ? 0 : Math.max(0, route.size() - 1);
        RouteStrip strip = new RouteStrip();
        strip.setRoute(route);

        RoundedPanel summary = new RoundedPanel(14, new Color(0xFAF9FD), Theme.BORDER, 0);
        summary.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.add(Ui.columns(18, new double[]{0.7, 0.7, 1},
                infoStat("Stops", String.valueOf(stops), false),
                infoStat("Stations", String.valueOf(route.size()), false),
                infoStat("Total fare", Theme.money(t.getFare()), true)));

        JPanel journeySection = Ui.vbox(
                Ui.section("JOURNEY"),
                6,
                strip,
                12,
                summary);

        card.add(header);
        card.add(Box.createVerticalStrut(10));
        card.add(Ui.dashedDivider());
        card.add(Box.createVerticalStrut(14));
        card.add(passengerSection);
        card.add(Box.createVerticalStrut(14));
        card.add(Ui.divider());
        card.add(Box.createVerticalStrut(14));
        card.add(journeySection);
        card.add(Box.createVerticalStrut(16));

        if ("BOOKED".equalsIgnoreCase(t.getStatus())) {
            MetroButton cancelButton = new MetroButton("Cancel This Ticket", "closeCircle",
                    MetroButton.Kind.DANGER_SOFT).compact();
            cancelButton.setToolTipText("Open the cancellation page for this ticket");
            cancelButton.addActionListener(e -> nav.openCancel(t.getTicketId()));
            JPanel actions = Ui.hbox(cancelButton, 10,
                    Ui.text("Status: " + t.getStatus(), Theme.regular(12.5f), Theme.TEXT_SECONDARY), null);
            card.add(actions);
        } else {
            JPanel note = Ui.hbox(
                    new JLabel(Icons.icon("info", 16, Theme.TEXT_MUTED)),
                    8,
                    Ui.text("This ticket is cancelled and no longer valid for travel.",
                            Theme.regular(12.5f), Theme.TEXT_SECONDARY),
                    null);
            card.add(note);
        }
        return card;
    }

    private static JPanel infoStat(String caption, String value, boolean emphasize) {
        JLabel cap = Ui.text(caption.toUpperCase(Locale.ROOT), Theme.caps(9.5f), Theme.TEXT_MUTED);
        JLabel val = Ui.text(value, Theme.bold(emphasize ? 19f : 15f),
                emphasize ? Theme.PRIMARY : Theme.TEXT);
        return Ui.vbox(cap, 4, val);
    }
}
