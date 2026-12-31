package model;

public class ticket {

    private int ticketId;
    private passenger passenger;
    private Station source;
    private Station destination;
    private double fare;
    private String status;

    public ticket(int ticketId, passenger passenger,
                  Station source, Station destination, double fare) {

        this.ticketId = ticketId;
        this.passenger = passenger;
        this.source = source;
        this.destination = destination;
        this.fare = fare;
        this.status = "BOOKED";
    }

    public int getTicketId() {
        return ticketId;
    }

    public passenger getPassenger() {
        return passenger;
    }

    public Station getSource() {
        return source;
    }

    public Station getDestination() {
        return destination;
    }

    public double getFare() {
        return fare;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}