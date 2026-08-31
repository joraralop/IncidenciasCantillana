package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.MainIncidence;
import java.util.List;

public interface MainIncidenceService {
    MainIncidence create(MainIncidence mainIncidence);
    MainIncidence update(Integer id, MainIncidence mainincidence);
    MainIncidence findById(Integer id);
    List<MainIncidence> findAll();
    MainIncidence linkIncidence(Integer mainId, Integer incidenceId, Integer managerId);
    MainIncidence updateStatus(Integer mainId, Integer statusId, Integer editorId);
    MainIncidence assignOperator(Integer mainId, Integer operatorId, Integer managerId);
    MainIncidence publish(Integer id);
    MainIncidence unlinkIncidence(Integer mainId, Integer incidenceId, Integer managerId);
	void delete(Integer id);

}
