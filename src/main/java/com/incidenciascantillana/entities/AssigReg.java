package com.incidenciascantillana.entities;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.incidenciascantillana.views.Views;

@Entity
@Table(name = "assig_reg")
public class AssigReg implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_assig_reg")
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
    @JoinColumn(name = "id_previous_assigned")
    @JsonView(Views.Internal.class)
    private User previousAssigned;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_new_assigned")
    @JsonView(Views.Internal.class)
    private User newAssigned;
    
    public AssigReg() {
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

	public User getPreviousAssigned() {
		return previousAssigned;
	}

	public void setPreviousAssigned(User previousAssigned) {
		this.previousAssigned = previousAssigned;
	}

	public User getNewAssigned() {
		return newAssigned;
	}

	public void setNewAssigned(User newAssigned) {
		this.newAssigned = newAssigned;
	}
}
