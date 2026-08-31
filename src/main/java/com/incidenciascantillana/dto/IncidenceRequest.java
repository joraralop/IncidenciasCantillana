package com.incidenciascantillana.dto;


public class IncidenceRequest {
    private String name;
    private String definition;
    private String locationDescription;
    private Integer categoryId;
    private Double latitude;
    private Double longitude;
    private Integer statusId; 
    private Integer assignedUserId;
    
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
	public String getLocationDescription() {
		return locationDescription;
	}
	public void setLocationDescription(String locationDescription) {
		this.locationDescription = locationDescription;
	}
	public Integer getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(Integer categoryId) {
		this.categoryId = categoryId;
	}
	public Double getLatitude() {
		return latitude;
	}
	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}
	public Double getLongitude() {
		return longitude;
	}
	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}
	public Integer getStatusId() {
		return statusId;
	}
	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}
	public Integer getAssignedUserId() {
		return assignedUserId;
	}
	public void setAssignedUserId(Integer assignedUserId) {
		this.assignedUserId = assignedUserId;
	}
}
