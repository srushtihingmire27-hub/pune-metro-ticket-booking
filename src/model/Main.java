
package model;

import java.util.*;
import algo.routeFinder;
import network.metronetwork;
import service.ticketmanager;
import service.farecalc;

public class Main {

    public static void main(String[] args) {

        // 1. Create stations
        Station Vanaz = new Station(101, "Vanaz");
        Station AnandNagar = new Station(102, "Anand Nagar");
        Station IdealColony = new Station(103, "Ideal Colony");
        Station CivilCourt = new Station(104, "Civil Court");

        // 2. Create connections
        Vanaz.addConnection(AnandNagar);
        Vanaz.addConnection(IdealColony);
        AnandNagar.addConnection(CivilCourt);
        IdealColony.addConnection(CivilCourt);

        // 3. Create metro network
        metronetwork network = new metronetwork();

        network.addStation(Vanaz);
        network.addStation(AnandNagar);
        network.addStation(IdealColony);
        network.addStation(CivilCourt);

        // 4. Initialize services
        routeFinder finder = new routeFinder(network);
        farecalc fareCalculator = new farecalc();

        ticketmanager manager = new ticketmanager(finder, fareCalculator);

        // 5. Create passengers
        passenger passenger1 = new passenger("John Doe", 1);
        passenger passenger2 = new passenger("Rahul", 2);

        // 6. Book first ticket
        ticket ticket1 = manager.bookTicket(
            passenger1, Vanaz, CivilCourt
        );

        // 7. Book second ticket
        ticket ticket2 = manager.bookTicket(
            passenger2, AnandNagar, Vanaz
        );

        // 8. Display first ticket
        System.out.println("\n--- FIRST TICKET ---");

        if (ticket1 != null) {
            System.out.println("Ticket ID: " + ticket1.getTicketId());
            System.out.println("Passenger: " + ticket1.getPassenger().getPassengerName());
            System.out.println("Source: " + ticket1.getSource().getStationName());
            System.out.println("Destination: " + ticket1.getDestination().getStationName());
            System.out.println("Fare: " + ticket1.getFare());
            System.out.println("Status: " + ticket1.getStatus());
        }

        // 9. Display second ticket
        System.out.println("\n--- SECOND TICKET ---");

        if (ticket2 != null) {
            System.out.println("Ticket ID: " + ticket2.getTicketId());
            System.out.println("Passenger: " + ticket2.getPassenger().getPassengerName());
            System.out.println("Status: " + ticket2.getStatus());
        }

        // 10. Display booking history
        System.out.println("\n--- BOOKING HISTORY ---");
        manager.displayAllTickets();

        // 11. Cancel first ticket
        System.out.println("\n--- CANCELLATION ---");
        manager.cancelTicket(ticket1.getTicketId());

        // 12. Display history after cancellation
        System.out.println("\n--- UPDATED BOOKING HISTORY ---");
        manager.displayAllTickets();

        // 13. Try cancelling same ticket again
        System.out.println("\n--- REPEATED CANCELLATION ---");
        manager.cancelTicket(ticket1.getTicketId());
    }
}
