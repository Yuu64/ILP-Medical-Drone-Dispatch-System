package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class RestrictedAreas {
    private String name;
    private int id;
    private Limits limits;
    private List<Location> vertices;

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public int getId() {return id;}
    public void setId(int id) {this.id = id;}

    public Limits getLimits() {return limits;}
    public void setLimits(Limits limits) {this.limits = limits;}

    public List<Location> getVertices() {return vertices;}
    public void setVertices(List<Location> vertices) {this.vertices = vertices;}
}
