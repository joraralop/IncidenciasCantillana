package com.incidenciascantillana.dto;

import java.util.List;

public class ZoneRequest {
    private String name;
    private List<double[]> coordinates;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<double[]> getCoordinates() { return coordinates; }
    public void setCoordinates(List<double[]> coordinates) { this.coordinates = coordinates; }
}
