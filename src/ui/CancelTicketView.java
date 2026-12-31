package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import model.Station;
import model.passenger;
import model.ticket;

/**
 * Cancel Ticket page. Looks tickets up with ticketmanager.getTicketHistory(id)
 * and cancels them through ticketmanager.cancelTicket(id); the returned boolean
 * and the updated ticket status drive all feedback.
 */
public class CancelTicketView {

    private static final String STATE_PROMPT = "prompt";
    private static final String STATE_NOT_FOUND = "notFound";
    private static final String STATE_FOUND = "found";

    private final AppNavigator nav;
    private final JScrollPane scroll;
    private final Page page = new Page();

    private final MetroTextField idField = new MetroTextField("e.g. 1");
    private final JLabel errorLabel = Ui.errorLabel();
    private final Banner feedbackBanner = new Banner();

    private final RoundedPanel leftCard;
    private final JPanel promptPanel;
    private final JPanel notFoundPanel;
    private final JLabel notFoundText = Ui.html("", 300, 12.8f, Theme.TEXT_SECONDARY);
    private final JPanel foundHolder = Ui.vbox();
    private final JPanel resultHost = Ui.vbox();

    private final RoundedPanel activeCard;
    private final JPanel activeCountHolder = Ui.hbox();
    private final JPanel activeListHolder = Ui.vbox();

    private Integer currentTicketId = null;
    private String state = STATE_PROMPT;

    public CancelTicketView(AppNavigator nav) {
        this.nav = nav;

        // ------------------------------------------------------------ left card
        leftCard = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        leftCard.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));

        MetroButton findButton = MetroButton.primary("Find Ticket", "search");
        findButton.addActionListener(e -> findTicket());
        idField.addActionListener(e -> findTicket());
        Ui.onChange(idField, () -> {
            idField.setError(false);
            Ui.setError(errorLabel, null);
        });
        JPanel searchRow = Ui.hbox(idField, 10, findButton);

        promptPanel = buildPromptPanel();
        notFoundPanel = buildNotFoundPanel();
        foundHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JPanel panel : new JPanel[]{promptPanel, notFoundPanel, foundHolder}) {
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            resultHost.add(panel);
        }

        leftCard.add(Ui.text("Cancel a booking", Theme.bold(19f), Theme.TEXT));
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(Ui.text("Enter the Ticket ID to review the booking before cancelling.",
                Theme.regular(13f), Theme.TEXT_SECONDARY));
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(Ui.text("Ticket ID", Theme.bold(12.5f), Theme.TEXT_SECONDARY));
        leftCard.add(Box.createVerticalStrut(6));
        leftCard.add(searchRow);
        leftCard.add(errorLabel);
        leftCard.add(Box.createVerticalStrut(2));
        leftCard.add(Ui.divider());
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(feedbackBanner);
        leftCard.add(Box.createVerticalStrut(10));
        leftCard.add(resultHost);

        // ----------------------------------------------------------- right column
        activeCard = buildActiveCard();
        JPanel rightColumn = Ui.vbox(buildInfoCard(), 18, activeCard);

        page.addSection(new ResponsiveColumns(leftCard, rightColumn, 880, 0.56, 18), 0);
        scroll = page.wrap();

        showState(STATE_PROMPT);
        refreshActiveList();
    }

    public JComponent component() {
        return scroll;
    }

    /** Called whenever the page is shown or data changes elsewhere. */
    public void onShow() {
        refresh();
    }

    /** Reloads the active list and the currently displayed ticket (if any). */
    public void refresh() {
        refreshActiveList();
        refreshCurrentTicket();
    }

    /** Opens this page with a ticket already looked up. */
    public void prefill(int ticketId) {
        idField.setText(String.valueOf(ticketId));
        idField.setError(false);
        Ui.setError(errorLabel, null);
        findTicket();
    }

    // ------------------------------------------------------------- static UI
    private JPanel buildPromptPanel() {
        JPanel content = Ui.hbox(
                new IconTile("search", 44, Theme.PRIMARY_SOFT, Theme.PRIMARY),
                12,
                Ui.vbox(
                        Ui.text("Review before you cancel", Theme.bold(14.5f), Theme.TEXT),
                        4,
                        Ui.html("Look up a ticket to see its passenger, journey, fare and current status.",
                                300, 12.5f, Theme.TEXT_SECONDARY)));
        JPanel panel = Ui.vbox(content);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        return panel;
    }

    private JPanel buildNotFoundPanel() {
        JPanel content = Ui.hbox(
                new IconTile("alert", 44, Theme.DANGER_BG, Theme.DANGER),
                12,
                Ui.vbox(
                        Ui.text("Ticket not found", Theme.bold(14.5f), Theme.TEXT),
                        4,
                        notFoundText));
        JPanel panel = Ui.vbox(content);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        return panel;
    }

    private RoundedPanel buildInfoCard() {
        RoundedPanel card = new RoundedPanel(18, new Color(0xF3EEFA), new Color(0xE3D7F2), 0);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel head = Ui.hbox(
                new IconTile("info", 38, Color.WHITE, Theme.PRIMARY),
                10,
                Ui.text("How cancellation works", Theme.bold(15.5f), Theme.TEXT));
        card.add(head);
        card.add(Box.createVerticalStrut(14));
        card.add(stepRow("1", "Enter the Ticket ID and select Find Ticket."));
        card.add(Box.createVerticalStrut(9));
        card.add(stepRow("2", "Review the passenger, journey and fare details shown."));
        card.add(Box.createVerticalStrut(9));
        card.add(stepRow("3", "Confirm cancellation. The ticket status changes to CANCELLED and it stays in your booking history."));
        return card;
    }

    private JPanel stepRow(String number, String text) {
        RoundedPanel numberTile = new RoundedPanel(11, Color.WHITE, null, 0);
        numberTile.setLayout(new GridBagLayout());
        JLabel numberLabel = Ui.text(number, Theme.bold(11.5f), Theme.PRIMARY);
        numberTile.add(numberLabel);
        Dimension d = new Dimension(22, 22);
        numberTile.setPreferredSize(d);
        numberTile.setMinimumSize(d);
        numberTile.setMaximumSize(d);
        return Ui.hbox(numberTile, 10, Ui.html(text, 262, 12.5f, new Color(0x4F4067)));
    }

    private RoundedPanel buildActiveCard() {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 0);
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel titleRow = Ui.hbox(Ui.text("Active tickets", Theme.bold(16f), Theme.TEXT), null, activeCountHolder);
        card.add(titleRow);
        card.add(Box.createVerticalStrut(3));
        card.add(Ui.text("Select a ticket to look it up instantly.", Theme.regular(12.3f), Theme.TEXT_SECONDARY));
        card.add(Box.createVerticalStrut(12));
        card.add(activeListHolder);
        return card;
    }

    // ----------------------------------------------------------- active list
    private void refreshActiveList() {
        List<ticket> active = new ArrayList<>();
        for (ticket t : nav.backend().allTickets()) {
            if ("BOOKED".equalsIgnoreCase(t.getStatus())) {
                active.add(t);
            }
        }
        activeListHolder.removeAll();
        activeCountHolder.removeAll();
        activeCountHolder.add(new PillLabel(active.size() + " ACTIVE", null, Theme.PRIMARY_SOFT, Theme.PRIMARY));

        if (active.isEmpty()) {
            activeListHolder.add(Ui.hbox(
                    new IconTile("info", 34, Theme.BG, Theme.TEXT_MUTED),
                    10,
                    Ui.vbox(
                            Ui.text("Nothing to cancel", Theme.bold(13.5f), Theme.TEXT),
                            3,
                            Ui.text("There are no active bookings right now.", Theme.regular(12f),
                                    Theme.TEXT_SECONDARY))));
        } else {
            for (int i = 0; i < active.size(); i++) {
                if (i > 0) {
                    activeListHolder.add(Box.createVerticalStrut(8));
                }
                activeListHolder.add(buildActiveRow(active.get(i)));
            }
        }
        activeListHolder.revalidate();
        activeListHolder.repaint();
        activeCountHolder.revalidate();
        activeCountHolder.repaint();
        activeCard.revalidate();
        activeCard.repaint();
        page.revalidate();
    }

    private RoundedPanel buildActiveRow(ticket t) {
        JPanel info = Ui.vbox(
                Ui.text("#" + t.getTicketId() + "  •  " + t.getPassenger().getPassengerName(),
                        Theme.bold(13.5f), Theme.TEXT),
                3,
                Ui.text(t.getSource().getStationName() + "  →  " + t.getDestination().getStationName()
                                + "  •  " + Theme.money(t.getFare()),
                        Theme.regular(12f), Theme.TEXT_SECONDARY));
        MetroButton select = MetroButton.soft("Select", null).compact();
        select.setToolTipText("Look up ticket #" + t.getTicketId());
        select.addActionListener(e -> selectActive(t.getTicketId()));

        RoundedPanel row = new RoundedPanel(12, new Color(0xFAF9FD), Theme.BORDER, 0);
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(info);
        row.add(Box.createHorizontalStrut(8));
        row.add(select);
        return row;
    }

    private void selectActive(int ticketId) {
        idField.setText(String.valueOf(ticketId));
        idField.setError(false);
        Ui.setError(errorLabel, null);
        findTicket();
        SwingUtilities.invokeLater(() -> leftCard.scrollRectToVisible(new Rectangle(0, 0, leftCard.getWidth(), 140)));
    }

    // --------------------------------------------------------------- lookups
    private void findTicket() {
        feedbackBanner.dismiss();
        idField.setError(false);
        Ui.setError(errorLabel, null);

        String raw = idField.value();
        if (raw.isEmpty()) {
            idField.setError(true);
            Ui.setError(errorLabel, "Please enter a Ticket ID.");
            currentTicketId = null;
            showState(STATE_PROMPT);
            idField.requestFocusInWindow();
            return;
        }
        int id;
        try {
            id = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            idField.setError(true);
            Ui.setError(errorLabel, "Ticket ID must be a number, e.g. 1.");
            currentTicketId = null;
            showState(STATE_PROMPT);
            return;
        }
        ticket t = nav.backend().getTicket(id);
        if (t == null) {
            currentTicketId = null;
            showNotFound("We couldn't find a booking with Ticket ID #" + id + ". Check the ID and try again.");
            return;
        }
        currentTicketId = id;
        showFound(t);
    }

    private void showNotFound(String message) {
        notFoundText.setText("<html><div style='width: 300px;'>" + message + "</div></html>");
        showState(STATE_NOT_FOUND);
    }

    private void refreshCurrentTicket() {
        if (currentTicketId == null) {
            return;
        }
        ticket t = nav.backend().getTicket(currentTicketId);
        if (t == null) {
            currentTicketId = null;
            showNotFound("We couldn't find a booking with Ticket ID #" + currentTicketId + ".");
            return;
        }
        showFound(t);
    }

    private void showState(String newState) {
        state = newState;
        promptPanel.setVisible(STATE_PROMPT.equals(newState));
        notFoundPanel.setVisible(STATE_NOT_FOUND.equals(newState));
        foundHolder.setVisible(STATE_FOUND.equals(newState));
        resultHost.revalidate();
        resultHost.repaint();
        page.revalidate();
    }

    private void showFound(ticket t) {
        RoundedPanel panel = buildFoundPanel(t);
        foundHolder.removeAll();
        foundHolder.add(panel);
        foundHolder.revalidate();
        foundHolder.repaint();
        showState(STATE_FOUND);
    }

    // ----------------------------------------------------------- ticket panel
    private RoundedPanel buildFoundPanel(ticket t) {
        List<Station> route = nav.backend().findRoute(t.getSource(), t.getDestination());
        int stops = route.isEmpty() ? 0 : Math.max(0, route.size() - 1);

        RoundedPanel box = new RoundedPanel(14, new Color(0xFAF9FD), Theme.BORDER, 0);
        box.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JPanel header = Ui.hbox(
                Ui.vbox(Ui.section("TICKET"), 3, Ui.text("#" + t.getTicketId(), Theme.bold(22f), Theme.TEXT)),
                null,
                Badge.status(t.getStatus()));

        passenger p = t.getPassenger();
        String referenceId = p.getReferenceId();
        if (referenceId == null || referenceId.isBlank()) {
            referenceId = "—";
        }
        JPanel pax = Ui.vbox(
                Ui.text(p.getPassengerName(), Theme.bold(15.5f), Theme.TEXT),
                3,
                Ui.text("Passenger ID: " + referenceId + "   •   Age: " + p.getAge()
                        + "   •   Passenger No. " + p.getPassengerId(),
                        Theme.regular(12.3f), Theme.TEXT_SECONDARY));

        RouteStepper stepper = new RouteStepper();
        stepper.setRoute(route);

        JLabel stopsLabel = new JLabel(String.valueOf(stops));
        JLabel fareLabel = new JLabel(Theme.money(t.getFare()));
        JPanel metrics = Ui.columns(10, new double[]{1, 1},
                new MetricTile("Stops", stopsLabel, Theme.CARD, Theme.BORDER, Theme.TEXT),
                new MetricTile("Fare", fareLabel, Theme.PRIMARY_SOFT, null, Theme.PRIMARY));

        box.add(header);
        box.add(Box.createVerticalStrut(10));
        box.add(pax);
        box.add(Box.createVerticalStrut(12));
        box.add(stepper);
        box.add(Box.createVerticalStrut(8));
        box.add(metrics);
        box.add(Box.createVerticalStrut(12));

        if ("BOOKED".equalsIgnoreCase(t.getStatus())) {
            MetroButton cancelButton = MetroButton.danger("Cancel Ticket", "closeCircle").stretch();
            cancelButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            cancelButton.setToolTipText("Cancel ticket #" + t.getTicketId());
            cancelButton.addActionListener(e -> cancelCurrent());
            box.add(cancelButton);
            box.add(Box.createVerticalStrut(8));
            box.add(Ui.text("You'll be asked to confirm before the ticket is cancelled.",
                    Theme.regular(11.8f), Theme.TEXT_MUTED));
        } else {
            Banner done = new Banner();
            done.show(Banner.Type.WARNING, "This ticket has already been cancelled.");
            box.add(done);
        }
        return box;
    }

    private void cancelCurrent() {
        if (currentTicketId == null) {
            return;
        }
        ticket t = nav.backend().getTicket(currentTicketId);
        if (t == null) {
            showNotFound("This ticket could not be found.");
            currentTicketId = null;
            return;
        }
        int id = t.getTicketId();
        if ("CANCELLED".equalsIgnoreCase(t.getStatus())) {
            feedbackBanner.show(Banner.Type.WARNING, "Ticket #" + id + " is already cancelled.");
            showFound(t);
            return;
        }

        String message = "Ticket #" + id + " for " + t.getPassenger().getPassengerName() + " from "
                + t.getSource().getStationName() + " to " + t.getDestination().getStationName()
                + " (" + Theme.money(t.getFare()) + ") will be marked as CANCELLED. This cannot be undone.";
        boolean confirmed = ConfirmDialog.confirm(leftCard, "Cancel Ticket", "Cancel this ticket?", message,
                "Yes, Cancel Ticket", "Keep Ticket", true);
        if (!confirmed) {
            return;
        }

        boolean cancelled = nav.backend().cancelTicket(id);
        ticket updated = nav.backend().getTicket(id);
        currentTicketId = id;
        if (updated != null) {
            showFound(updated);
        }
        if (cancelled) {
            feedbackBanner.show(Banner.Type.SUCCESS, "Ticket #" + id + " cancelled successfully.");
        } else {
            feedbackBanner.show(Banner.Type.ERROR,
                    "Ticket #" + id + " could not be cancelled. It may already be cancelled.");
        }
        nav.dataChanged();
    }
}
