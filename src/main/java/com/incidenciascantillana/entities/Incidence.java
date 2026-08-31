package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import org.locationtech.jts.geom.Point;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

import jakarta.persistence.*;

@Entity
@Table(name = "incidence")
public class Incidence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incidence")
    @JsonView(Views.Public.class)
    private Integer id;

    @Column(nullable = false)
    @JsonView(Views.Public.class)
    private String name;

    @Column(name = "definition")
    @JsonView(Views.Public.class)
    private String definition;

    @Column(name = "url_image")
    @JsonView(Views.Public.class)
    private String urlImage;

    @Column(name = "start_date")
    @JsonView(Views.Public.class)
    private Date startDate;

    @Column(name = "final_date")
    @JsonView(Views.Public.class)
    private Date finalDate;

    @JsonIgnore
    @Column(name = "ubication", columnDefinition = "GEOMETRY")
    private Point ubication;
    
    @Column(name = "location_description")
    @JsonView(Views.Public.class)
    private String locationDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_category", nullable = true)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_status")
    private Status state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user_assigned", nullable = true)
    @JsonView(Views.Internal.class)
    private User userAssigned;

    @ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name = "id_user_informant", nullable = true)
    @JsonView(Views.Public.class)
    private User userInformant;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_zone", nullable = true)
    @JsonView(Views.Internal.class)
    private Zone zone;

    @JsonIgnore
    @OneToMany(mappedBy = "incidence", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssigReg> assignmentHistory;

    @JsonIgnore
    @OneToMany(mappedBy = "incidence", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StatusReg> statusHistory;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_main_incidence")
    @JsonIgnore
    private MainIncidence mainIncidence;
    
    @JsonProperty("mainIncidenceId")
    @JsonView(Views.Internal.class)
    public Integer getMainIncidenceId() {
        return (mainIncidence != null) ? mainIncidence.getId() : null;
    }

    @JsonProperty("mainIncidenceName")
    @JsonView(Views.Internal.class)
    public String getMainIncidenceName() {
        return (mainIncidence != null) ? mainIncidence.getName() : null;
    }
    
    public Incidence() {
		super();
	}

    @JsonView(Views.Public.class)
    @JsonProperty("latitude")
    public Double getLatitude() {
        return (ubication != null) ? ubication.getY() : null;
    }

    @JsonView(Views.Public.class)
    @JsonProperty("longitude")
    public Double getLongitude() {
        return (ubication != null) ? ubication.getX() : null;
    }

    @JsonView(Views.Public.class)
    @JsonProperty("categoryName")
    public String getCategoryName() {
        return (category != null) ? category.getName() : null;
    }

    @JsonView(Views.Public.class)
    @JsonProperty("statusName")
    public String getStatusName() {
        return (state != null) ? state.getName() : null;
    }

    @JsonView(Views.Internal.class)
    @JsonProperty("zone")
    public Zone getZoneForInternal() {
        return zone;
    }

    @JsonView(Views.Internal.class)
    @JsonProperty("zoneName")
    public String getZoneName() {
        return (zone != null) ? zone.getName() : "Sin zona asignada";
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

	public String getDefinition() {
		return definition;
	}

	public void setDefinition(String definition) {
		this.definition = definition;
	}

	public String getUrlImage() {
		return urlImage;
	}

	public void setUrlImage(String urlImage) {
		this.urlImage = urlImage;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getFinalDate() {
		return finalDate;
	}

	public void setFinalDate(Date finalDate) {
		this.finalDate = finalDate;
	}

	public Point getUbication() {
		return ubication;
	}

	public void setUbication(Point ubication) {
		this.ubication = ubication;
	}

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public Status getState() {
		return state;
	}

	public void setState(Status state) {
		this.state = state;
	}

	public User getUserAssigned() {
		return userAssigned;
	}

	public void setUserAssigned(User userAssigned) {
		this.userAssigned = userAssigned;
	}

	public User getUserInformant() {
		return userInformant;
	}

	public void setUserInformant(User userInformant) {
		this.userInformant = userInformant;
	}

	public Zone getZone() {
		return zone;
	}

	public void setZone(Zone zone) {
		this.zone = zone;
	}

	public List<AssigReg> getAssignmentHistory() {
		return assignmentHistory;
	}

	public void setAssignmentHistory(List<AssigReg> assignmentHistory) {
		this.assignmentHistory = assignmentHistory;
	}

	public List<StatusReg> getStatusHistory() {
		return statusHistory;
	}

	public void setStatusHistory(List<StatusReg> statusHistory) {
		this.statusHistory = statusHistory;
	}
	
	public MainIncidence getMainIncidence() {
        return mainIncidence;
    }

    public void setMainIncidence(MainIncidence mainIncidence) {
        this.mainIncidence = mainIncidence;
    }
}
