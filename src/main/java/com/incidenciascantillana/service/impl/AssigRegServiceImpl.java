package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.AssigReg;
import com.incidenciascantillana.repository.AssigRegRepository;
import com.incidenciascantillana.service.AssigRegService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssigRegServiceImpl implements AssigRegService {

    @Autowired
    private AssigRegRepository repository;

    @Override
    public List<AssigReg> findAll() {
        return repository.findAll();
    }

    @Override
    public List<AssigReg> findByIncidenceId(Integer incidenceId) {
        return repository.findAll().stream()
                .filter(reg -> reg.getIncidence().getId().equals(incidenceId))
                .collect(Collectors.toList());
    }

    @Override
    public AssigReg save(AssigReg assigReg) {
        return repository.save(assigReg);
    }
}
