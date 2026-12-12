
package model;

public class StandardAppliance extends Appliance {

    public StandardAppliance(String name, double watt, int quantity,
                             double hoursPerDay, int daysPerMonth) {

        super(name, watt, quantity, hoursPerDay, daysPerMonth);
    }

    @Override
    public double calculateUnits() {

        return (getWatt() * getQuantity()
                * getHoursPerDay() * getDaysPerMonth()) / 1000.0;
    }
}
