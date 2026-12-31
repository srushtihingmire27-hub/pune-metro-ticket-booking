package service;
import java.util.*;
import algo.routeFinder;
import model.Station;
import model.passenger;
import model.ticket;

public class ticketmanager {

    private routeFinder routeFinder;
    private farecalc fareCalculator;
    private HashMap<Integer, ticket> ticketHistory;
    int ticketId = 1;

   public ticketmanager(routeFinder routeFinder, farecalc fareCalculator) {
    this.routeFinder = routeFinder;
    this.fareCalculator = fareCalculator;
    this.ticketHistory = new HashMap<>();
}
public ticket getTicketHistory(int ticketId) {
    return ticketHistory.get(ticketId);
}
// Read-only snapshot used by the GUI booking-history table.
public List<ticket> getAllTickets() {
    return new ArrayList<>(ticketHistory.values());
}
public void displayAllTickets() {
    for (ticket t : ticketHistory.values()) {
        System.out.println("Ticket ID: " + t.getTicketId());
        System.out.println("Passenger: " + t.getPassenger().getPassengerName());
        System.out.println("Status: " + t.getStatus());
        System.out.println("-------------------");
    }
}
public boolean cancelTicket(int ticketId) {

        ticket ticket = ticketHistory.get(ticketId);

        if (ticket == null) {
            System.out.println("Ticket not found.");
            return false;
        }

        if (ticket.getStatus().equals("CANCELLED")) {
            System.out.println("Ticket is already cancelled.");
            return false;
        }

        ticket.setStatus("CANCELLED");

        System.out.println("Ticket cancelled successfully.");
        return true;
    }
public ticket bookTicket(passenger passenger, Station source, Station destination) {
    
    List<Station> route = routeFinder.findRoute(source, destination);
    if(route.isEmpty()){
        return null; // No route found, cannot book ticket
    }
    int numberOfStops = route.size() - 1; // Number of stops is one less than the number of stations in the route
    double fare = fareCalculator.calculateFare(numberOfStops);
    
    ticket newTicket = new ticket(ticketId++, passenger, source, destination, fare);
    ticketHistory.put(newTicket.getTicketId(), newTicket);
    return newTicket;
}
    

}