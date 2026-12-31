package network;
import java.util.*;
import model.Station;

public class metronetwork{
    private static HashMap<Integer, Station> stations;

    public metronetwork(){
        this.stations=new HashMap<>();
    }
    public boolean addStation(Station station){
        if(station==null){
            return false;
        }
        if(stations.containsKey(station)){
            return false;
        }
        stations.put(station.getStationId(), station);
        return true;
    }
    public static Station getStation(int stationId){
        return stations.get(stationId);
    }
    public List<Station> getAllStations(){
        return new ArrayList<>(stations.values());
    }
    public void addConnection(int stationId1,int stationId2){
        Station station1=stations.get(stationId1);
        Station station2=stations.get(stationId2);
        if(station1!=null && station2!=null){
            station1.addConnection(station2);
            station2.addConnection(station1);
        }
    
    }
    
}

