package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.List;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "category")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_category")
    @JsonView(Views.Public.class)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    @JsonView(Views.Public.class)
    private String name;

    @JsonIgnore
    @OneToMany(mappedBy = "category")
    private List<Incidence> incidences;

    public Category() {
    	super();
    }
    
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Incidence> getIncidences() {
		return incidences;
	}

	public void setIncidences(List<Incidence> incidences) {
		this.incidences = incidences;
	}
}
