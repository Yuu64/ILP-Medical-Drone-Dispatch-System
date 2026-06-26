package uk.ac.ed.acp.cw2.model;

public class IsInRegion { //getter and setters for position and region in isInRegion

    private Position position;
    private Region region;

    public IsInRegion(Position position, Region region) {
        this.position = position;
        this.region = region;
    }

    public Position getPosition() {return position;}
    public void setPosition(Position position) {this.position = position;}

    public Region getRegion() {return region;}
    public void setRegion(Region region) {this.region = region;}
}
