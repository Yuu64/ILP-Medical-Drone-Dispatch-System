package uk.ac.ed.acp.cw2.model;

import java.util.List;

public class CalcResult {
    private double totalCost;
    private int totalMoves;
    private List<DronePath> dronePaths;

    public CalcResult(double totalCost, int totalMoves, List<DronePath> dronePaths) {
        this.totalCost = totalCost;
        this.totalMoves = totalMoves;
        this.dronePaths = dronePaths;
    }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public int getTotalMoves() { return totalMoves; }
    public void setTotalMoves(int totalMoves) { this.totalMoves = totalMoves; }

    public List<DronePath> getDronePaths() { return dronePaths; }
    public void setDronePaths(List<DronePath> dronePaths) { this.dronePaths = dronePaths; }
}


