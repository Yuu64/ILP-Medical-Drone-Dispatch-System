package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class DeliveryRecord {
    private int deliveryId;
    private List<Position> flightPath;

    public DeliveryRecord(int deliveryId, List<Position> flightPath) {
        this.deliveryId = deliveryId;
        this.flightPath = flightPath;
    }

    public int getDeliveryId() { return deliveryId; }
    public void setDeliveryId(int deliveryId) { this.deliveryId = deliveryId; }

    public List<Position> getFlightPath() { return flightPath; }
    public void setFlightPath(List<Position> flightPath) { this.flightPath = flightPath; }
}
