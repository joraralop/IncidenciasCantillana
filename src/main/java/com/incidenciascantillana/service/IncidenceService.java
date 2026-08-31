package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.Incidence;
import java.util.List;

public interface IncidenceService {
    Incidence save(Incidence incidence, Integer userId);
    List<Incidence> findByUserId(Integer userId);
    void deleteIfOwned(Integer id, Integer userId);
    List<Incidence> findAllFiltered(Integer zoneId, Integer categoryId, Integer statusId);
    Incidence findById(Integer id);
    Incidence verify(Integer id);
    List<Incidence> findAssignedToOperator(Integer operatorId);
    Incidence updateStatus(Integer id, Integer statusId, Integer editorId);
    Incidence assignOperator(Integer id, Integer operatorId, Integer managerId);
    Incidence update(Integer id, Incidence incidence);
    void delete(Integer id);
    Object getHistory(Integer id);
	Incidence findByIdAndUserId(Integer id, Integer userId);
	List<Incidence> findUnlinked();
	List<Incidence> findByMainIncidence(Integer mainIncidenceId);

}
