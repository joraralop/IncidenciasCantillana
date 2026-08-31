package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.StatusReg;
import java.util.List;

public interface StatusRegService {
    List<StatusReg> findAll();
    List<StatusReg> findByIncidenceId(Integer incidenceId);
    StatusReg save(StatusReg statusReg);
}
