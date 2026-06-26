package uk.ac.ed.acp.cw2.model;

public class NextPosition {
    private Position start;
    private Double angle;

    public NextPosition(Position start, Double angle) {
        this.start = start;
        this.angle = angle;
    }

    public Position getStart() {return start;}
    public void setStart(Position start) {this.start = start;}

    public Double getAngle() {return angle;}
    public void setAngle(Double angle) {this.angle = angle;}
}
