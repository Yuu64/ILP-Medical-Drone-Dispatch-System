package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class DroneWithAvailability {
    private String id;
    private List<DroneAvailability> availability;
    private Capability capability; // if present

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public List<DroneAvailability> getAvailability() { return availability; }
    public void setAvailability(List<DroneAvailability> availability) { this.availability = availability; }

    public Capability getCapability() { return capability; }
    public void setCapability(Capability capability) { this.capability = capability; }
}

