package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "main_incidence")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MainIncidence implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_main_incidence")
    @JsonView(Views.Public.class)
    private Integer id;

    @Column(nullable = false, length = 150)
    @JsonView(Views.Public.class)
    private String name;

    @Column(name = "internal_description", nullable = false)
    @JsonView(Views.Internal.class)
    private String internalDescription;

    @Column(name = "external_description")
    @JsonView(Views.Public.class)
    private String externalDescription;

    @Column(name = "published", nullable = false)
    @JsonView(Views.Internal.class)
    private boolean published = false;

    @Column(name = "creation_date")
    @JsonView(Views.Internal.class)
    private Date creationDate;

    @Column(name = "publication_date")
    @JsonView(Views.Public.class)
    private Date publicationDate;

    @Column(name = "finish_date")
    @JsonView(Views.Public.class)
    private Date finishDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_status")
    @JsonView(Views.Public.class)
    private Status globalStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_category")
    @JsonView(Views.Public.class)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user_assigned")
    @JsonView(Views.Internal.class)
    private User userAssigned;

    @OneToMany(mappedBy = "mainIncidence")
    @JsonView(Views.Internal.class) // Solo los empleados ven la lista completa de objetos Incidence
    private List<Incidence> linkedIncidences;

    /**
     * Devuelve solo las imágenes de las incidencias vinculadas para el ciudadano.
     * Esto evita exponer datos sensibles de las incidencias individuales.
     */
    @JsonView(Views.Public.class)
    @JsonProperty("images")
    public List<String> getPublicImages() {
        if (linkedIncidences == null) return null;
        return linkedIncidences.stream()
                .map(Incidence::getUrlImage)
                .filter(url -> url != null)
                .collect(Collectors.toList());
    }

    public MainIncidence() {
        super();
    }

    // Getters y Setters...
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInternalDescription() { return internalDescription; }
    public void setInternalDescription(String internalDescription) { this.internalDescription = internalDescription; }
    public String getExternalDescription() { return externalDescription; }
    public void setExternalDescription(String externalDescription) { this.externalDescription = externalDescription; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
    public Date getCreationDate() { return creationDate; }
    public void setCreationDate(Date creationDate) { this.creationDate = creationDate; }
    public Date getPublicationDate() { return publicationDate; }
    public void setPublicationDate(Date publicationDate) { this.publicationDate = publicationDate; }
    public Date getFinishDate() { return finishDate; }
    public void setFinishDate(Date finishDate) { this.finishDate = finishDate; }
    public Status getGlobalStatus() { return globalStatus; }
    public void setGlobalStatus(Status globalStatus) { this.globalStatus = globalStatus; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public User getUserAssigned() { return userAssigned; }
    public void setUserAssigned(User userAssigned) { this.userAssigned = userAssigned; }
    public List<Incidence> getLinkedIncidences() { return linkedIncidences; }
    public void setLinkedIncidences(List<Incidence> linkedIncidences) { this.linkedIncidences = linkedIncidences; }
}
