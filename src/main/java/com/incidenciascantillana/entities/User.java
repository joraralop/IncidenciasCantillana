package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.List;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "user_account")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    @JsonView(Views.Public.class)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    @JsonView(Views.Public.class)
    private String name;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "email", nullable = false, unique = true)
    @JsonView(Views.Public.class)
    private String email;
    
    @Column(name = "active", nullable = false)
    @JsonView(Views.Internal.class)
    private boolean active = false; 

    @Column(name = "blocked", nullable = false)
    @JsonView(Views.Internal.class)
    private boolean blocked = false;

    @JsonIgnore
    @Column(name = "activation_token")
    private String activationToken;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_role", nullable = false)
    @JsonView(Views.Public.class)
    private Role role;

    @JsonIgnore
    @OneToMany(mappedBy = "userInformant")
    private List<Incidence> reportedIncidences;

    @JsonIgnore
    @OneToMany(mappedBy = "userAssigned")
    private List<Incidence> assignedIncidences;

    @JsonIgnore
    @OneToMany(mappedBy = "editor")
    private List<AssigReg> editedAssignments;

    @JsonIgnore
    @OneToMany(mappedBy = "newAssigned")
    private List<AssigReg> receivedAssignments;

    @JsonIgnore
    @OneToMany(mappedBy = "previousAssigned")
    private List<AssigReg> removedAssignments;

    @JsonIgnore
    @OneToMany(mappedBy = "editor")
    private List<StatusReg> editedStatusChanges;

    public User() {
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public String getActivationToken() {
        return activationToken;
    }

    public void setActivationToken(String activationToken) {
        this.activationToken = activationToken;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<Incidence> getReportedIncidences() {
        return reportedIncidences;
    }

    public void setReportedIncidences(List<Incidence> reportedIncidences) {
        this.reportedIncidences = reportedIncidences;
    }

    public List<Incidence> getAssignedIncidences() {
        return assignedIncidences;
    }

    public void setAssignedIncidences(List<Incidence> assignedIncidences) {
        this.assignedIncidences = assignedIncidences;
    }

    public List<AssigReg> getEditedAssignments() {
        return editedAssignments;
    }

    public void setEditedAssignments(List<AssigReg> editedAssignments) {
        this.editedAssignments = editedAssignments;
    }

    public List<AssigReg> getReceivedAssignments() {
        return receivedAssignments;
    }

    public void setReceivedAssignments(List<AssigReg> receivedAssignments) {
        this.receivedAssignments = receivedAssignments;
    }

    public List<AssigReg> getRemovedAssignments() {
        return removedAssignments;
    }

    public void setRemovedAssignments(List<AssigReg> removedAssignments) {
        this.removedAssignments = removedAssignments;
    }

    public List<StatusReg> getEditedStatusChanges() {
        return editedStatusChanges;
    }

    public void setEditedStatusChanges(List<StatusReg> editedStatusChanges) {
        this.editedStatusChanges = editedStatusChanges;
    }
}
