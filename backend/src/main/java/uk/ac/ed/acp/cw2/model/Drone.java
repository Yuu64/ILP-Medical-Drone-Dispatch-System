package uk.ac.ed.acp.cw2.model;

public class Drone {
    private int id;
    private String name;
    private Capability capability;


    public int getId() {return id;}
    public void setId(int id) {this.id = id;}

    public void setId(String id) {
        this.id = Integer.parseInt(id);
    }

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public Capability getCapability() {return capability;}
    public void setCapability(Capability capability) {this.capability = capability;}
}
