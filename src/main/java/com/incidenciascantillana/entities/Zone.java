package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Polygon;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "zone")
public class Zone implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_zone")
    @JsonView(Views.Public.class)
    private Integer id;

    @Column(nullable = false)
    @JsonView(Views.Public.class)
    private String name;

    @JsonIgnore
    @Column(columnDefinition = "GEOMETRY")
    private Polygon polygon;

    @JsonIgnore
    @OneToMany(mappedBy = "zone")
    private List<Incidence> incidences;
    
    @JsonView(Views.Public.class)
    @JsonProperty("coordinates")
    public List<double[]> getCoordinatesForFront() {
        List<double[]> coords = new ArrayList<>();
        if (polygon != null) {
            for (Coordinate c : polygon.getCoordinates()) {
                coords.add(new double[]{c.y, c.x}); // [Latitud, Longitud] para Leaflet/Google Maps
            }
        }
        return coords;
    }

    public Zone() {
        super();
    }
    
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Polygon getPolygon() { return polygon; }
    public void setPolygon(Polygon polygon) { this.polygon = polygon; }
    public List<Incidence> getIncidences() { return incidences; }
    public void setIncidences(List<Incidence> incidences) { this.incidences = incidences; }
}
