package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class ServicePointDrone {
    private int servicePointId;
    private List<DroneWithAvailability> drones;

    public int getServicePointId() {return servicePointId;}
    public void setServicePointId(int servicePointId) {this.servicePointId = servicePointId;}

    public List<DroneWithAvailability> getDrones() {return drones;}
    public void setDrones(List<DroneWithAvailability> drones) {this.drones = drones;}

}
