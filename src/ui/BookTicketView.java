package ui;

import java.awt.*;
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
 * Book Ticket page. Station lists come from the MetroNetwork, the route preview
 * calls routeFinder.findRoute (BFS), fares come from farecalc.calculateFare and
 * booking itself is done by ticketmanager.bookTicket.
 */
public class BookTicketView {

    private static final String STATE_EMPTY = "empty";
    private static final String STATE_NO_ROUTE = "noRoute";
    private static final String STATE_ROUTE = "route";
    private static final String STATE_CONFIRMED = "confirmed";

    private static final int HTML_WIDTH = 300;

    private final AppNavigator nav;
    private final JScrollPane scroll;

    private final MetroDropdown<Station> sourceDropdown = new MetroDropdown<>();
    private final MetroDropdown<Station> destinationDropdown = new MetroDropdown<>();
    private final MetroTextField nameField = new MetroTextField("e.g. Aarav Sharma");
    private final MetroTextField idField = new MetroTextField("e.g. AAD-4821");
    private final MetroTextField ageField = new MetroTextField("e.g. 24");

    private final JLabel nameError = Ui.errorLabel();
    private final JLabel idError = Ui.errorLabel();
    private final JLabel ageError = Ui.errorLabel();
    private final JLabel journeyError = Ui.errorLabel();
    private final Banner formBanner = new Banner();

    private final RoundedPanel previewCard = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 22);
    private final JPanel emptyPanel;
    private final JPanel noRoutePanel;
    private final JPanel routePanel;
    private final JPanel confirmedPanel = Ui.vbox();

    private final JLabel noRouteTitle = Ui.text("No route available", Theme.bold(18f), Theme.TEXT);
    private final JLabel noRouteText = Ui.html("", HTML_WIDTH, 13f, Theme.TEXT_SECONDARY);

    private final RouteStepper routeStepper = new RouteStepper();
    private final JLabel stopsValue = new JLabel("0");
    private final JLabel stationsValue = new JLabel("0");
    private final JLabel fareValue = new JLabel("₹0");

    private boolean suppressEvents = false;
    private String state = STATE_EMPTY;

    public BookTicketView(AppNavigator nav) {
        this.nav = nav;

        sourceDropdown.setPlaceholder("From station");
        destinationDropdown.setPlaceholder("To station");
        sourceDropdown.setLabeler(Station::getStationName);
        destinationDropdown.setLabeler(Station::getStationName);
        sourceDropdown.addActionListener(e -> onStationChanged());
        destinationDropdown.addActionListener(e -> onStationChanged());

        // Clear a field's error as soon as the user starts fixing it.
        Ui.onChange(nameField, () -> onFieldEdited(nameField, nameError));
        Ui.onChange(idField, () -> onFieldEdited(idField, idError));
        Ui.onChange(ageField, () -> onFieldEdited(ageField, ageError));

        JPanel formCard = buildFormCard();

        // ---- Preview / confirmation card (right column)
        previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));

        emptyPanel = buildEmptyPanel();
        noRoutePanel = buildNoRoutePanel();
        routePanel = buildRoutePanel();
        confirmedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JPanel panel : new JPanel[]{emptyPanel, noRoutePanel, routePanel, confirmedPanel}) {
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        previewCard.add(emptyPanel);
        previewCard.add(noRoutePanel);
        previewCard.add(routePanel);
        previewCard.add(confirmedPanel);
        showState(STATE_EMPTY);

        Page page = new Page();
        page.addSection(new ResponsiveColumns(formCard, previewCard, 860, 0.5, 18), 0);
        scroll = page.wrap();
    }

    public JComponent component() {
        return scroll;
    }

    /** Called every time the page is opened from the sidebar. */
    public void onShow() {
        if (STATE_CONFIRMED.equals(state)) {
            resetAll();
        } else {
            reloadStations();
        }
    }

    // ------------------------------------------------------------- form card
    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD, Theme.BORDER, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = Ui.text("Book your ticket", Theme.bold(19f), Theme.TEXT);
        JLabel subtitle = Ui.text("Enter passenger details and choose your stations.", Theme.regular(13f),
                Theme.TEXT_SECONDARY);

        MetroButton swapButton = new MetroButton("", "swap", MetroButton.Kind.SECONDARY).iconOnly(46);
        swapButton.setToolTipText("Swap source and destination");
        swapButton.addActionListener(e -> swapStations());

        JLabel sourceLabel = Ui.text("Source station", Theme.bold(12.5f), Theme.TEXT_SECONDARY);
        JLabel destinationLabel = Ui.text("Destination station", Theme.bold(12.5f), Theme.TEXT_SECONDARY);

        JPanel journey = Ui.vbox(
                Ui.section("JOURNEY DETAILS"),
                10,
                Ui.columns(16, new double[]{1, 0, 1}, sourceLabel, Box.createHorizontalStrut(46), destinationLabel),
                6,
                Ui.columns(16, new double[]{1, 0, 1}, sourceDropdown, swapButton, destinationDropdown),
                journeyError);

        JLabel nameLabel = Ui.text("Passenger name", Theme.bold(12.5f), Theme.TEXT_SECONDARY);
        JPanel nameGroup = Ui.vbox(nameLabel, 6, nameField, nameError);
        JPanel idGroup = Ui.field("Passenger ID", idField, idError);
        JPanel ageGroup = Ui.field("Age", ageField, ageError);
        JPanel passenger = Ui.vbox(
                Ui.section("PASSENGER DETAILS"),
                10,
                nameGroup,
                2,
                Ui.columns(12, new double[]{0.58, 0.42}, idGroup, ageGroup));

        MetroButton bookButton = MetroButton.primary("Book Ticket", "ticket").stretch();
        bookButton.setToolTipText("Book this journey");
        bookButton.addActionListener(e -> bookTicket());
        MetroButton clearButton = MetroButton.secondary("Clear", null).compact();
        clearButton.addActionListener(e -> resetAll());
        JPanel buttons = Ui.hbox(bookButton, 10, clearButton);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(16));
        card.add(journey);
        card.add(Box.createVerticalStrut(6));
        card.add(Ui.divider());
        card.add(Box.createVerticalStrut(14));
        card.add(passenger);
        card.add(Box.createVerticalStrut(8));
        card.add(formBanner);
        card.add(Box.createVerticalStrut(12));
        card.add(buttons);
        return card;
    }

    // ---------------------------------------------------------- right column
    private JPanel buildEmptyPanel() {
        JPanel content = Ui.vbox(
                new IconTile("train", 54, Theme.PRIMARY_SOFT, Theme.PRIMARY),
                16,
                Ui.text("Plan your journey", Theme.bold(18f), Theme.TEXT),
                6,
                Ui.html("Choose a source station and a destination to preview the shortest route, "
                        + "number of stops and fare before you book.", HTML_WIDTH, 13f, Theme.TEXT_SECONDARY));
        JPanel panel = Ui.vbox(content);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 10, 0));
        return panel;
    }

    private JPanel buildNoRoutePanel() {
        JPanel content = Ui.vbox(
                new IconTile("alert", 54, Theme.DANGER_BG, Theme.DANGER),
                16,
                noRouteTitle,
                6,
                noRouteText);
        JPanel panel = Ui.vbox(content);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 10, 0));
        return panel;
    }

    private JPanel buildRoutePanel() {
        JPanel header = Ui.hbox(
                Ui.text("Journey preview", Theme.bold(18f), Theme.TEXT),
                null,
                new PillLabel("SHORTEST ROUTE", null, Theme.PRIMARY_SOFT, Theme.PRIMARY));

        JPanel metrics = Ui.columns(10, new double[]{1, 1, 1},
                metricTile("Stops", stopsValue, Theme.CARD, Theme.BORDER, Theme.TEXT),
                metricTile("Stations", stationsValue, Theme.CARD, Theme.BORDER, Theme.TEXT),
                metricTile("Fare", fareValue, Theme.PRIMARY_SOFT, null, Theme.PRIMARY));

        return Ui.vbox(
                header,
                4,
                Ui.text("Fewest stops between your stations, found by BFS route search.",
                        Theme.regular(12.5f), Theme.TEXT_SECONDARY),
                14,
                routeStepper,
                14,
                Ui.divider(),
                14,
                metrics,
                12,
                Ui.text("Fare rule: ₹10 base fare + ₹5 for every additional stop.",
                        Theme.regular(11.5f), Theme.TEXT_MUTED));
    }

    private static RoundedPanel metricTile(String caption, JLabel value, Color fill, Color border, Color valueColor) {
        RoundedPanel tile = new RoundedPanel(12, fill, border, 0);
        tile.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        JLabel cap = Ui.text(caption.toUpperCase(java.util.Locale.ROOT), Theme.caps(9.5f), Theme.TEXT_MUTED);
        value.setFont(Theme.bold(19f));
        value.setForeground(valueColor);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        tile.add(cap);
        tile.add(Box.createVerticalStrut(4));
        tile.add(value);
        return tile;
    }

    // -------------------------------------------------------------- behaviour
    private void reloadStations() {
        List<Station> stations = nav.stations();
        Station from = sourceDropdown.getSelectedItem();
        Station to = destinationDropdown.getSelectedItem();
        sourceDropdown.setItems(stations);
        destinationDropdown.setItems(stations);
        sourceDropdown.setSelectedItem(from);
        destinationDropdown.setSelectedItem(to);
        updatePreview();
    }

    private void onStationChanged() {
        if (suppressEvents) {
            return;
        }
        sourceDropdown.setError(false);
        destinationDropdown.setError(false);
        Ui.setError(journeyError, null);
        formBanner.dismiss();
        updatePreview();
    }

    private void onFieldEdited(MetroTextField field, JLabel error) {
        if (suppressEvents) {
            return;
        }
        field.setError(false);
        Ui.setError(error, null);
        formBanner.dismiss();
    }

    private void swapStations() {
        Station from = sourceDropdown.getSelectedItem();
        Station to = destinationDropdown.getSelectedItem();
        sourceDropdown.setSelectedItem(to);
        destinationDropdown.setSelectedItem(from);
        sourceDropdown.setError(false);
        destinationDropdown.setError(false);
        Ui.setError(journeyError, null);
        updatePreview();
    }

    /** Refreshes the right-hand panel using the backend's BFS route and fare calculator. */
    private void updatePreview() {
        Station from = sourceDropdown.getSelectedItem();
        Station to = destinationDropdown.getSelectedItem();
        if (from == null || to == null) {
            showState(STATE_EMPTY);
            return;
        }
        if (from == to) {
            noRouteTitle.setText("Same station selected");
            noRouteText.setText(wrapHtml("Your source and destination are the same. "
                    + "Pick two different stations to preview a route."));
            showState(STATE_NO_ROUTE);
            return;
        }
        List<Station> route = nav.backend().findRoute(from, to);
        if (route.isEmpty()) {
            noRouteTitle.setText("No route available");
            noRouteText.setText(wrapHtml("No metro route connects these two stations, "
                    + "so a ticket can't be booked for this journey."));
            showState(STATE_NO_ROUTE);
            return;
        }
        int stops = Math.max(0, route.size() - 1);
        double fare = nav.backend().fareForStops(stops);
        routeStepper.setRoute(route);
        stopsValue.setText(String.valueOf(stops));
        stationsValue.setText(String.valueOf(route.size()));
        fareValue.setText(Theme.money(fare));
        showState(STATE_ROUTE);
    }

    private void showState(String newState) {
        state = newState;
        emptyPanel.setVisible(STATE_EMPTY.equals(newState));
        noRoutePanel.setVisible(STATE_NO_ROUTE.equals(newState));
        routePanel.setVisible(STATE_ROUTE.equals(newState));
        confirmedPanel.setVisible(STATE_CONFIRMED.equals(newState));
        previewCard.revalidate();
        previewCard.repaint();
    }

    private void bookTicket() {
        formBanner.dismiss();
        if (!validateForm()) {
            formBanner.show(Banner.Type.ERROR, "Please fix the highlighted fields and try again.");
            return;
        }
        Station from = sourceDropdown.getSelectedItem();
        Station to = destinationDropdown.getSelectedItem();
        String name = nameField.value();
        String referenceId = idField.value();
        int age = Integer.parseInt(ageField.value());

        passenger p = new passenger(name, age, referenceId);
        ticket booked = nav.backend().bookTicket(p, from, to);
        if (booked == null) {
            formBanner.show(Banner.Type.ERROR, "No route found between these stations, so no ticket was booked.");
            updatePreview();
            return;
        }

        clearForm();
        showConfirmation(booked);
        showState(STATE_CONFIRMED);
        nav.dataChanged();
    }

    private boolean validateForm() {
        boolean ok = true;

        String name = nameField.value();
        if (name.isEmpty()) {
            setError(nameField, nameError, "Please enter the passenger name.");
            ok = false;
        } else if (name.length() < 2) {
            setError(nameField, nameError, "Name must be at least 2 characters long.");
            ok = false;
        } else if (!name.matches("\\p{L}[\\p{L} .'\\-]*")) {
            setError(nameField, nameError, "Name can only contain letters, spaces, . ' and -.");
            ok = false;
        } else {
            clearError(nameField, nameError);
        }

        String referenceId = idField.value();
        if (referenceId.isEmpty()) {
            setError(idField, idError, "Please enter the passenger ID.");
            ok = false;
        } else if (referenceId.length() < 3 || referenceId.length() > 24) {
            setError(idField, idError, "Passenger ID must be 3 to 24 characters long.");
            ok = false;
        } else if (!referenceId.matches("[A-Za-z0-9][A-Za-z0-9/\\- ]*")) {
            setError(idField, idError, "Use letters, numbers, spaces, / or - only.");
            ok = false;
        } else {
            clearError(idField, idError);
        }

        String ageText = ageField.value();
        if (ageText.isEmpty()) {
            setError(ageField, ageError, "Please enter the passenger's age.");
            ok = false;
        } else {
            try {
                int age = Integer.parseInt(ageText);
                if (age < 1 || age > 120) {
                    setError(ageField, ageError, "Age must be between 1 and 120.");
                    ok = false;
                } else {
                    clearError(ageField, ageError);
                }
            } catch (NumberFormatException ex) {
                setError(ageField, ageError, "Age must be a whole number.");
                ok = false;
            }
        }

        Station from = sourceDropdown.getSelectedItem();
        Station to = destinationDropdown.getSelectedItem();
        sourceDropdown.setError(false);
        destinationDropdown.setError(false);
        String journeyMessage = null;
        if (from == null && to == null) {
            journeyMessage = "Select a source station and a destination station.";
            sourceDropdown.setError(true);
            destinationDropdown.setError(true);
        } else if (from == null) {
            journeyMessage = "Select a source station.";
            sourceDropdown.setError(true);
        } else if (to == null) {
            journeyMessage = "Select a destination station.";
            destinationDropdown.setError(true);
        } else if (from == to) {
            journeyMessage = "Source and destination must be different.";
            sourceDropdown.setError(true);
            destinationDropdown.setError(true);
        }
        Ui.setError(journeyError, journeyMessage);
        if (journeyMessage != null) {
            ok = false;
        }
        return ok;
    }

    private static void setError(MetroTextField field, JLabel error, String message) {
        field.setError(true);
        Ui.setError(error, message);
    }

    private static void clearError(MetroTextField field, JLabel error) {
        field.setError(false);
        Ui.setError(error, null);
    }

    /** Clears the form inputs without touching the preview state. */
    private void clearForm() {
        suppressEvents = true;
        try {
            nameField.clear();
            idField.clear();
            ageField.clear();
            sourceDropdown.setSelectedItem(null);
            destinationDropdown.setSelectedItem(null);
        } finally {
            suppressEvents = false;
        }
    }

    /** Clears inputs, errors and returns the preview card to its initial state. */
    private void resetAll() {
        clearForm();
        clearAllErrors();
        formBanner.dismiss();
        showState(STATE_EMPTY);
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
    }

    private void clearAllErrors() {
        nameField.setError(false);
        idField.setError(false);
        ageField.setError(false);
        sourceDropdown.setError(false);
        destinationDropdown.setError(false);
        Ui.setError(nameError, null);
        Ui.setError(idError, null);
        Ui.setError(ageError, null);
        Ui.setError(journeyError, null);
    }

    // ----------------------------------------------------------- confirmation
    private void showConfirmation(ticket booked) {
        confirmedPanel.removeAll();

        List<Station> route = nav.backend().findRoute(booked.getSource(), booked.getDestination());
        int stops = Math.max(0, route.size() - 1);
        passenger p = booked.getPassenger();

        RouteStepper stepper = new RouteStepper();
        stepper.setRoute(route);

        JPanel heading = Ui.hbox(
                new IconTile("checkCircle", 46, Theme.SUCCESS_BG, Theme.SUCCESS),
                12,
                Ui.vbox(
                        Ui.text("Booking confirmed!", Theme.bold(19f), Theme.TEXT),
                        3,
                        Ui.text("Your ticket is ready. Have a safe journey!", Theme.regular(13f), Theme.TEXT_SECONDARY)));

        RoundedPanel ticketBox = new RoundedPanel(14, new Color(0xFAF9FD), Theme.BORDER, 0);
        ticketBox.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        ticketBox.setLayout(new BoxLayout(ticketBox, BoxLayout.Y_AXIS));

        JPanel idRow = Ui.hbox(Ui.section("TICKET ID"), null, Badge.status(booked.getStatus()));
        JLabel idValue = Ui.text("#" + booked.getTicketId(), Theme.bold(30f), Theme.PRIMARY);

        JPanel passengerBlock = Ui.vbox(
                Ui.section("PASSENGER"),
                5,
                Ui.text(p.getPassengerName(), Theme.bold(15.5f), Theme.TEXT),
                3,
                Ui.text(passengerSummary(p), Theme.regular(12.5f), Theme.TEXT_SECONDARY));

        JPanel journeyBlock = Ui.vbox(Ui.section("ROUTE"), 6, stepper);

        JLabel stopsLabel = new JLabel(String.valueOf(stops));
        JLabel fareLabel = new JLabel(Theme.money(booked.getFare()));
        JPanel metrics = Ui.columns(10, new double[]{1, 1},
                metricTile("Stops", stopsLabel, Theme.CARD, Theme.BORDER, Theme.TEXT),
                metricTile("Fare", fareLabel, Theme.PRIMARY_SOFT, null, Theme.PRIMARY));

        ticketBox.add(idRow);
        ticketBox.add(Box.createVerticalStrut(4));
        ticketBox.add(idValue);
        ticketBox.add(Box.createVerticalStrut(10));
        ticketBox.add(Ui.dashedDivider());
        ticketBox.add(Box.createVerticalStrut(12));
        ticketBox.add(passengerBlock);
        ticketBox.add(Box.createVerticalStrut(12));
        ticketBox.add(journeyBlock);
        ticketBox.add(Box.createVerticalStrut(12));
        ticketBox.add(metrics);

        MetroButton viewButton = MetroButton.primary("View Ticket", "search").compact();
        viewButton.addActionListener(e -> nav.openTicketDetails(booked.getTicketId()));
        MetroButton anotherButton = MetroButton.secondary("Book Another", "refresh").compact();
        anotherButton.addActionListener(e -> resetAll());
        JPanel actions = Ui.hbox(viewButton, 8, anotherButton, null);

        confirmedPanel.add(heading);
        confirmedPanel.add(Box.createVerticalStrut(14));
        confirmedPanel.add(ticketBox);
        confirmedPanel.add(Box.createVerticalStrut(12));
        confirmedPanel.add(actions);
        confirmedPanel.revalidate();
        confirmedPanel.repaint();
    }

    private static String passengerSummary(passenger p) {
        String ref = p.getReferenceId();
        if (ref == null || ref.isBlank()) {
            ref = "—";
        }
        return "Passenger ID: " + ref + "   •   Age: " + p.getAge()
                + "   •   Passenger No. " + p.getPassengerId();
    }

    private static String wrapHtml(String text) {
        return "<html><div style='width: " + HTML_WIDTH + "px;'>" + text + "</div></html>";
    }
}
