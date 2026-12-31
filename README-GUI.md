# Pune Metro Ticket Booking — Swing GUI

A desktop GUI for the existing Pune Metro backend. It is built with **Java Swing**
only (no Maven/Gradle, no external libraries) and is wired directly to the
original `model`, `network`, `algo` and `service` classes.

---

## 1. Quick start

Requirements: JDK 17 or newer (developed and tested on JDK 24).

```bash
cd "/Users/srushtihingmire/Desktop/metro system"

# compile everything (backend + UI)
javac -d out $(find src -name "*.java")

# launch the GUI
java -cp out ui.MetroApp
```

Or simply run `./run.sh` (compiles and starts the app).

The original console demo still works unchanged:

```bash
java -cp out model.Main
```

> Bookings are kept in memory by the existing `ticketmanager`, so they are
> cleared when the app closes — exactly like the console demo.

---

## 2. Why Java Swing?

- The project is plain Java with no build tool or dependencies; Swing ships with
  the JDK, so nothing extra needs to be installed.
- JavaFX is **not** bundled with this JDK, so Swing avoids adding a separate
  JavaFX SDK.
- Swing can be completely custom-painted, which is how the purple/white design
  (rounded cards, pill badges, flat buttons, custom inputs and dropdowns) is
  achieved without any external UI library.
- It runs on macOS, Windows and Linux from the same code.

---

## 3. Screens

| Screen | What it does | Backend calls used |
|---|---|---|
| **Dashboard** | Brand hero, live stats (total / active / cancelled tickets, station count) and quick action cards. | `ticketmanager.getAllTickets()`, `metronetwork.getAllStations()` |
| **Book Ticket** | Station dropdowns (loaded from `metronetwork`), passenger name / ID / age, live shortest-route + stops + fare preview, swap button, inline validation, booking confirmation with Ticket ID, "View Ticket" and "Book Another". | `routeFinder.findRoute()`, `farecalc.calculateFare()`, `ticketmanager.bookTicket()` |
| **Ticket Details** | Search by Ticket ID and show passenger, journey (route strip), stops, fare, status and a cancel shortcut. | `ticketmanager.getTicketHistory(id)` |
| **Booking History** | Table of every ticket with Ticket ID, passenger, passenger ID, from, to, stops, fare and status. Double-click a row to open its details. Refreshes automatically after booking/cancelling. | `ticketmanager.getAllTickets()` |
| **Cancel Ticket** | Look a ticket up, review it, confirm in a modal dialog, then cancel. Active tickets are listed for one-click lookup. Cancelled tickets stay in the history with status `CANCELLED`. | `ticketmanager.getTicketHistory(id)`, `ticketmanager.cancelTicket(id)` |

Every button, dropdown, table row and navigation item is connected to these
methods — there is no mock data and no re-implementation of business logic.

Fare rule shown in the UI comes straight from `farecalc`: base ₹10 for 1 stop
plus ₹5 for each additional stop (e.g. 2 stops → ₹15).

---

## 4. How the GUI is integrated with the backend

```
src/
├── model/        Station, passenger, ticket, Main          (existing backend)
├── network/      metronetwork                               (existing backend)
├── algo/         routeFinder (BFS)                          (existing backend)
├── service/      farecalc, ticketmanager                    (existing backend)
└── ui/           Swing application                          (new)
    ├── MetroApp.java          main() – sets the look & feel, starts the window
    ├── MetroBackend.java      composition root: builds stations, network,
    │                          connections and the three services, then exposes
    │                          thin delegating methods to the views
    ├── MainFrame.java         window: sidebar + header + CardLayout pages;
    │                          implements AppNavigator for navigation & refresh
    ├── AppNavigator.java      navigation / dataChanged callbacks used by views
    ├── DashboardView.java     landing page
    ├── BookTicketView.java    booking form + route/fare preview + confirmation
    ├── TicketDetailsView.java Ticket ID search + ticket card
    ├── HistoryView.java       statistics + booking table
    ├── CancelTicketView.java  lookup + confirmation + cancellation + active list
    └── Theme, Icons, Ui, MetroButton, MetroTextField, MetroDropdown,
        NavButton, RoundedPanel, ClippedRoundedPanel, IconTile, PillLabel,
        Badge, Banner, MetricTile, StatCard, Page, ResponsiveColumns,
        ResponsiveGrid, RouteStepper, RouteStrip, ConfirmDialog,
        SlimScrollBarUI         reusable custom-painted UI kit
```

**`MetroBackend`** replaces the wiring that `model.Main` does on the console:

1. creates the same four stations — Vanaz (101), Anand Nagar (102),
   Ideal Colony (103), Civil Court (104);
2. registers them in `metronetwork.addStation(...)`;
3. adds the same four links through `metronetwork.addConnection(101,102)`,
   `(101,103)`, `(102,104)`, `(103,104)`. `addConnection` adds both directions,
   so BFS can find a route for journeys in either direction (the console demo
   only created one-way links, which left some trips unreachable);
4. creates `routeFinder`, `farecalc` and `ticketmanager` exactly like `Main`.

The views never touch the raw classes directly for business operations; they
call `nav.backend().findRoute(...)`, `fareValueForStops(...)`, `bookTicket(...)`,
`cancelTicket(...)`, `getTicket(...)` and `allTickets()`, which delegate to the
original methods. Refreshing after a booking or cancellation goes through
`AppNavigator.dataChanged()`, which updates the dashboard stats, the history
table, the cancel page's active list and any open ticket details.

### Backend changes (additive only)

Only two small additions were made to existing backend files; no existing logic
was rewritten or removed:

| File | Addition | Why |
|---|---|---|
| `src/model/passenger.java` | optional `referenceId` field + `passenger(name, age, referenceId)` constructor overload + `getReferenceId()` | lets the "Passenger ID" typed on the form travel with the `passenger` object. The original constructor and auto-incrementing `passengerId` are untouched. |
| `src/service/ticketmanager.java` | `public List<ticket> getAllTickets()` returning a snapshot of `ticketHistory.values()` | the history table, dashboard counts and active-ticket list need read access to all tickets. Existing methods are untouched. |

`Station`, `ticket`, `metronetwork`, `routeFinder`, `farecalc`, `ticketmanager`'s
existing methods and `model.Main` were not modified.

---

## 5. Step-by-step implementation summary

1. **Look at the backend contracts.** Identified the public entry points:
   `metronetwork` (stations + connections), `routeFinder.findRoute(start, dest)`,
   `farecalc.calculateFare(stops)`, `ticketmanager.bookTicket(passenger, src, dst)`,
   `ticketmanager.getTicketHistory(id)` and `ticketmanager.cancelTicket(id)`.
2. **Add the two missing read capabilities** listed above (`getReferenceId`,
   `getAllTickets`) without changing behaviour.
3. **Create a UI kit** under `src/ui`: a shared `Theme` (colours, fonts, money
   formatting), vector `Icons`, custom-painted `MetroButton`, `MetroTextField`,
   `MetroDropdown`, `NavButton`, `RoundedPanel`, `IconTile`, `PillLabel`,
   `Badge`, `Banner` and a modal `ConfirmDialog`.
4. **Build responsive layout helpers.** `Page` stacks full-width sections inside
   a scroll pane; `ResponsiveColumns` switches between two columns and stacked
   layout; `ResponsiveGrid` reflows stat/action cards. The window is resizable
   down to 1040×700 without clipping.
5. **Create `MetroBackend`** to construct the network and services once and
   expose them to the views.
6. **Create the views**, each a self-contained class with an `onShow()` /
   `refresh()` method:
   - `DashboardView` — hero, stats, quick actions;
   - `BookTicketView` — form + validation, live BFS preview, booking and
     confirmation panel, "Book Another"/"View Ticket";
   - `TicketDetailsView` — search, not-found feedback, ticket card with route
     strip and status badge;
   - `HistoryView` — KPI cards + a custom-rendered `JTable` with status pills
     and a double-click shortcut;
   - `CancelTicketView` — lookup, review card, active ticket list, confirm
     dialog, success/error banner and state refresh.
7. **Create `MainFrame`** (sidebar navigation, page header, `CardLayout`,
   `AppNavigator` implementation) and `MetroApp.main()`.
8. **Compile and test.** `javac` builds the whole source tree unchanged;
   automatic checks drove the real Swing components (button clicks, dropdown
   popup selection, keyboard commit, table double-click, confirm-dialog
   confirm/keep, invalid input) and verified tickets in `ticketmanager` plus
   the refreshed dashboard/history/cancel/detail views.

---

## 6. Validation & behaviour notes

- **Book Ticket**: name is required (2+ letters, may include spaces, `.`, `'`,
  `-`); passenger ID is required (3–24 characters, letters/digits/space `/` `-`);
  age must be a whole number from 1 to 120; source and destination must both be
  chosen and different. Errors appear under each field and in a banner.
- **Ticket IDs** are generated by `ticketmanager` starting at 1. If a booking
  fails (no route), no ticket is created and an error is shown.
- **Cancelling**: only `BOOKED` tickets can be cancelled. The confirm dialog
  defaults focus to "Keep Ticket". After cancelling, the status badge becomes
  `CANCELLED`, the ticket stays in history, and it disappears from the active
  list. Attempting to cancel an already-cancelled ticket shows a warning.
- **Ticket Details** accepts numeric IDs only and lists existing IDs when a
  lookup misses.
- **Data** lives in the existing in-memory `ticketmanager` / `metronetwork`
  structures.

### Adding more stations

Edit `MetroBackend` (one place): create `Station` objects, call
`network.addStation(...)` for each, then connect them with
`network.addConnection(id1, id2)`. The dropdowns, route preview and all pages
pick the new stations up automatically.
