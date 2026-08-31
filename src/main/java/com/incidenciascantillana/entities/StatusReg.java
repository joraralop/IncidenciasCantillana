package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "status_reg")
public class StatusReg implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_status_reg")
    @JsonView(Views.Internal.class)
    private Integer id;

    @Column(name = "change_date", nullable = false)
    @JsonView(Views.Internal.class)
    private Date changeDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_editor", nullable = false)
    @JsonView(Views.Internal.class)
    private User editor;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_incidence", nullable = false)
    private Incidence incidence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_previous_state")
    @JsonView(Views.Internal.class)
    private Status previousState;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_new_state", nullable = false)
    @JsonView(Views.Internal.class)
    private Status newState;

    public StatusReg() {
        super();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(Date changeDate) {
        this.changeDate = changeDate;
    }

    public User getEditor() {
        return editor;
    }

    public void setEditor(User editor) {
        this.editor = editor;
    }

    public Incidence getIncidence() {
        return incidence;
    }

    public void setIncidence(Incidence incidence) {
        this.incidence = incidence;
    }

    public Status getPreviousState() {
        return previousState;
    }

    public void setPreviousState(Status previousState) {
        this.previousState = previousState;
    }

    public Status getNewState() {
        return newState;
    }

    public void setNewState(Status newState) {
        this.newState = newState;
    }
}
