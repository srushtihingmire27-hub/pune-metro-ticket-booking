package model;

public class passenger {

    private static int nextPassengerId = 1;

    private final int passengerId;
    private String passengerName;
    private int age;
    private String referenceId;

    public passenger(String passengerName, int age) {
        this.passengerId = nextPassengerId++;
        this.passengerName = passengerName;
        this.age = age;
    }

    public passenger(String passengerName, int age, String referenceId) {
        this(passengerName, age);
        this.referenceId = referenceId;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public int getAge() {
        return age;
    }

    // Optional ID entered on the booking form (e.g. student / employee / ID card number).
    public String getReferenceId() {
        return referenceId;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public void setAge(int age) {
        this.age = age;
    }
}