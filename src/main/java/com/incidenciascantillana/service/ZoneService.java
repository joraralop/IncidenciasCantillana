package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.Zone;
import java.util.List;

public interface ZoneService {
    List<Zone> findAll();
    Zone save(Zone zone);
    Zone update(Integer id, Zone zone);
    void delete(Integer id);
}