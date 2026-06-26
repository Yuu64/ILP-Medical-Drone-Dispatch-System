package uk.ac.ed.acp.cw2.model;

public class DistanceTo {//getter and setters for position 1 and 2 for
    private Position position1;
    private Position position2;

    public DistanceTo(Position position1, Position position2) {
        this.position1 = position1;
        this.position2 = position2;
    }

    public Position getPosition1() {return position1;}
    public void setPosition1(Position position1) {this.position1 = position1;}

    public Position getPosition2() {return position2;}
    public void setPosition2(Position position2) {this.position2 = position2;}
}
