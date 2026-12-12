
package model;

public abstract class Appliance {

    private String name;
    private double watt;
    private int quantity;
    private double hoursPerDay;
    private int daysPerMonth;

    public Appliance(String name, double watt, int quantity,
                     double hoursPerDay, int daysPerMonth) {

        this.name = name;
        this.watt = watt;
        this.quantity = quantity;
        this.hoursPerDay = hoursPerDay;
        this.daysPerMonth = daysPerMonth;
    }

    public abstract double calculateUnits();

    public String getName() {
        return name;
    }

    public double getWatt() {
        return watt;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getHoursPerDay() {
        return hoursPerDay;
    }

    public int getDaysPerMonth() {
        return daysPerMonth;
    }
}
