package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.StatusReg;
import com.incidenciascantillana.repository.StatusRegRepository;
import com.incidenciascantillana.service.StatusRegService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatusRegServiceImpl implements StatusRegService {

    @Autowired
    private StatusRegRepository repository;

    @Override
    public List<StatusReg> findAll() {
        return repository.findAll();
    }

    @Override
    public List<StatusReg> findByIncidenceId(Integer incidenceId) {
        return repository.findAll().stream()
                .filter(reg -> reg.getIncidence().getId().equals(incidenceId))
                .collect(Collectors.toList());
    }

    @Override
    public StatusReg save(StatusReg statusReg) {
        return repository.save(statusReg);
    }
}
