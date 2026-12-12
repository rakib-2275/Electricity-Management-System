
package service;

import java.util.ArrayList;
import model.Appliance;

public class ApplianceManager {

    private ArrayList<Appliance> appliances;

    public ApplianceManager() {
        appliances = new ArrayList<>();
    }

    public void addAppliance(Appliance appliance) {
        appliances.add(appliance);
    }

    public void removeAppliance(int index) {

        if (index >= 0 && index < appliances.size()) {
            appliances.remove(index);
        }
    }

    public void clearAll() {
        appliances.clear();
    }

    public ArrayList<Appliance> getAppliances() {
        return appliances;
    }

    public double getTotalUnits() {

        double total = 0;

        for (Appliance appliance : appliances) {
            total += appliance.calculateUnits();
        }

        return total;
    }

    public double getEstimatedCost(double unitRate) {
        return getTotalUnits() * unitRate;
    }

    public Appliance getHighestConsumer() {

        if (appliances.isEmpty()) {
            return null;
        }

        Appliance highest = appliances.get(0);

        for (Appliance appliance : appliances) {

            if (appliance.calculateUnits() > highest.calculateUnits()) {
                highest = appliance;
            }
        }

        return highest;
    }
}
