package ui;

import algo.routeFinder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Station;
import model.passenger;
import model.ticket;
import network.metronetwork;
import service.farecalc;
import service.ticketmanager;

/**
 * Composition root for the GUI. It wires the existing backend classes exactly
 * like model.Main does and exposes them to the views. No booking, routing or
 * fare logic is re-implemented here — every call is delegated to the original
 * service classes.
 */
public final class MetroBackend {

    private final metronetwork network;
    private final routeFinder routeFinder;
    private final farecalc fareCalculator;
    private final ticketmanager ticketManager;

    public MetroBackend() {
        // Same four stations as model.Main.
        Station vanaz = new Station(101, "Vanaz");
        Station anandNagar = new Station(102, "Anand Nagar");
        Station idealColony = new Station(103, "Ideal Colony");
        Station civilCourt = new Station(104, "Civil Court");

        network = new metronetwork();
        network.addStation(vanaz);
        network.addStation(anandNagar);
        network.addStation(idealColony);
        network.addStation(civilCourt);

        // Same four links as model.Main, registered through the existing
        // metronetwork.addConnection(id1, id2) helper, which adds both
        // directions so BFS can find a route for journeys in either direction.
        network.addConnection(101, 102); // Vanaz <-> Anand Nagar
        network.addConnection(101, 103); // Vanaz <-> Ideal Colony
        network.addConnection(102, 104); // Anand Nagar <-> Civil Court
        network.addConnection(103, 104); // Ideal Colony <-> Civil Court

        routeFinder = new routeFinder(network);
        fareCalculator = new farecalc();
        ticketManager = new ticketmanager(routeFinder, fareCalculator);
    }

    public metronetwork network() {
        return network;
    }

    public routeFinder routeFinder() {
        return routeFinder;
    }

    public farecalc fareCalculator() {
        return fareCalculator;
    }

    public ticketmanager ticketManager() {
        return ticketManager;
    }

    /** All stations registered in the MetroNetwork, ordered by station ID for stable dropdowns. */
    public List<Station> stations() {
        List<Station> list = new ArrayList<>(network.getAllStations());
        list.sort(Comparator.comparingInt(Station::getStationId));
        return list;
    }

    /** Delegates to the existing BFS implementation in routeFinder. */
    public List<Station> findRoute(Station from, Station to) {
        return routeFinder.findRoute(from, to);
    }

    /** Delegates to the existing farecalc implementation. */
    public double fareForStops(int stops) {
        return fareCalculator.calculateFare(stops);
    }

    /** Delegates to the existing ticketmanager. */
    public ticket bookTicket(passenger p, Station from, Station to) {
        return ticketManager.bookTicket(p, from, to);
    }

    /** Delegates to the existing ticketmanager. */
    public boolean cancelTicket(int ticketId) {
        return ticketManager.cancelTicket(ticketId);
    }

    /** Delegates to the existing ticketmanager.getTicketHistory(id). */
    public ticket getTicket(int ticketId) {
        return ticketManager.getTicketHistory(ticketId);
    }

    /** All tickets, ordered by Ticket ID (uses the read-only snapshot getter added to ticketmanager). */
    public List<ticket> allTickets() {
        List<ticket> list = new ArrayList<>(ticketManager.getAllTickets());
        list.sort(Comparator.comparingInt(ticket::getTicketId));
        return list;
    }
}
