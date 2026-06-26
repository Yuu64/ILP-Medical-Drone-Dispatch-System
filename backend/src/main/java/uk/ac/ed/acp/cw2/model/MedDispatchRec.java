package uk.ac.ed.acp.cw2.model;

import java.time.LocalTime;
import java.time.LocalDate;

public class MedDispatchRec {

    private int id;
    private LocalDate date;
    private LocalTime time;
    private Requirements requirements;
    private Position delivery;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public Requirements getRequirements() { return requirements; }
    public void setRequirements(Requirements requirements) { this.requirements = requirements; }

    public Position getDelivery() { return delivery; }
    public void setDelivery(Position delivery) { this.delivery = delivery; }


}
