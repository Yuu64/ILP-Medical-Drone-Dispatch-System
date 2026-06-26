package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class Region {//getter and setters for name and vertices for Region

    private String name;
    private List<Position> vertices;

    public Region(String name, List<Position> vertices) {
        this.name = name;
        this.vertices = vertices;
    }

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public List<Position> getVertices() {return vertices;}
    public void setVertices(List<Position> vertices) {this.vertices = vertices;}
}
