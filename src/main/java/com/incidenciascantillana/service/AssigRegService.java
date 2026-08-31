package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.AssigReg;
import java.util.List;

public interface AssigRegService {
    List<AssigReg> findAll();
    List<AssigReg> findByIncidenceId(Integer incidenceId);
    AssigReg save(AssigReg assigReg);
}
