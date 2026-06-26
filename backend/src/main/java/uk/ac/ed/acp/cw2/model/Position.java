package uk.ac.ed.acp.cw2.model;

public class Position {//getter and setters for lng and lat to use for position
    private Double lng;
    private Double lat;

    public Position (Double lng, Double lat) {
        this.lng = lng;
        this.lat = lat;
    }

    public Double getLng() {return lng;}
    public void setLng(Double lng) {this.lng = lng;}

    public Double getLat() {return lat;}
    public void setLat(Double lat) {this.lat = lat;}
}


