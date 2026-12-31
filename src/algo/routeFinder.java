package algo;
import java.util.*;
import model.Station;
import network.metronetwork;
import model.Main;


public class routeFinder {
    public List<Station> getConnections(Station station) {
        return station.getConnectedStations();
    }

    private metronetwork metroNetwork;

public routeFinder(metronetwork metroNetwork) {
    this.metroNetwork = metroNetwork;
}

    public List<Station> findRoute(Station start,Station destination){

        Queue<Station> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        Map<Integer, Integer> parent = new HashMap<>();
        queue.add(start);
        visited.add(start.getStationId());

        
        while(!queue.isEmpty()){
            Station currentStation = queue.poll();


            if(currentStation.equals(destination)){
                break;
            }

            for(Station neighbour: getConnections(currentStation)){
                if(!visited.contains(neighbour.getStationId())){
                    visited.add(neighbour.getStationId());
                    queue.add(neighbour);
                    parent.put(neighbour.getStationId(), currentStation.getStationId());
                }
            }
           
        }
         if (!visited.contains(destination.getStationId())) {
                return new ArrayList<>();
              }
        //parent.put(IdealColony.getStationId(), anandNagar.getStationId());

        List<Station>route =new ArrayList<>();

        Station current = destination;

        
        while(current!=null){
            route.add(current);

            if(parent.containsKey(current.getStationId())){
                int ParentId = parent.get(current.getStationId());
                current=metroNetwork.getStation(ParentId);
            }

            else{
                current=null;
            }


        

    }
    Collections.reverse(route);
        return route;
}
}