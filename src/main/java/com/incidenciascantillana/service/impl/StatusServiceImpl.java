package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.Status;
import com.incidenciascantillana.repository.StatusRepository;
import com.incidenciascantillana.service.StatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatusServiceImpl implements StatusService {

    @Autowired
    private StatusRepository statusRepository;

    @Override
    public List<Status> findAll() {
        return statusRepository.findAll();
    }
}
