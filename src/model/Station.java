package model;
import java.util.*;

public class Station {

    private int stationId;
    private String stationName;
    private List<Station> connectedStations;

    public Station(int stationId, String stationName) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.connectedStations = new ArrayList<>();
    }

    public void addConnection(Station station) {
        connectedStations.add(station);
    }

    public int getStationId() {
        return stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public List<Station> getConnectedStations() {
        return connectedStations;
    }
}
