package service;



public class farecalc{

    public double calculateFare(int numberOfStops){
        double baseFare = 10.0; // Base fare for the first stop
        double additionalFarePerStop = 5.0; // Additional fare for each subsequent stop

        if (numberOfStops <= 1) {
            return baseFare;
        } else {
            return baseFare + (numberOfStops - 1) * additionalFarePerStop;
        }
    }
}