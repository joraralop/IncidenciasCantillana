package com.incidenciascantillana.service;

import com.incidenciascantillana.entities.Status;
import java.util.List;

public interface StatusService {
    List<Status> findAll();
}