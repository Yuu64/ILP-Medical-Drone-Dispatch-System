package uk.ac.ed.acp.cw2.model;

public class Requirements {
    private boolean cooling;
    private boolean heating;
    private double capacity;
    private double maxCost;

    public boolean getCooling() { return cooling; }
    public void setCooling(boolean cooling) { this.cooling = cooling; }

    public boolean getHeating() { return heating; }
    public void setHeating(boolean heating) { this.heating = heating; }

    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) { this.capacity = capacity; }

    public double getMaxCost() { return maxCost; }
    public void setMaxCost(double maxCost) { this.maxCost = maxCost; }
}
