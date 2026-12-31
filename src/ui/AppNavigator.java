package ui;

import java.util.List;
import model.Station;

/** Navigation and data-refresh callbacks that views use to talk to the main window. */
public interface AppNavigator {

    String PAGE_DASHBOARD = "dashboard";
    String PAGE_BOOK = "book";
    String PAGE_DETAILS = "details";
    String PAGE_HISTORY = "history";
    String PAGE_CANCEL = "cancel";

    /** Switches to a page and refreshes its data. */
    void showPage(String page);

    /** Opens Ticket Details and searches for the given ticket. */
    void openTicketDetails(int ticketId);

    /** Opens Cancel Ticket with the given ticket already looked up. */
    void openCancel(int ticketId);

    /** Called after any booking or cancellation so every view can refresh from the backend. */
    void dataChanged();

    MetroBackend backend();

    /** Stations currently registered in the MetroNetwork. */
    default List<Station> stations() {
        return backend().stations();
    }
}
