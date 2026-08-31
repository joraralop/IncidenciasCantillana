package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.Role;
import com.incidenciascantillana.repository.RoleRepository;
import com.incidenciascantillana.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }
}
