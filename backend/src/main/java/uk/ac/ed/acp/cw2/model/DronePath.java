package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class DronePath {
    private int droneId;
    private List<DeliveryRecord> deliveries;

    public DronePath(int droneId, List<DeliveryRecord> deliveries) {
        this.droneId = droneId;
        this.deliveries = deliveries;
    }

    public int getDroneId() { return droneId; }
    public void setDroneId(int droneId) { this.droneId = droneId; }

    public List<DeliveryRecord> getDeliveries() { return deliveries; }
    public void setDeliveries(List<DeliveryRecord> deliveries) { this.deliveries = deliveries; }
}
