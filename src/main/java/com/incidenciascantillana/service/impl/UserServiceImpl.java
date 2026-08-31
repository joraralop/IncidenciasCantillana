package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.Role;
import com.incidenciascantillana.entities.User;
import com.incidenciascantillana.repository.IncidenceRepository;
import com.incidenciascantillana.repository.RoleRepository;
import com.incidenciascantillana.repository.UserRepository;
import com.incidenciascantillana.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
     
    @Autowired
    private IncidenceRepository incidenceRepository;

    @Override
    public User findById(Integer id) {
        return userRepository.findById(id).orElseThrow();
    }

    @Override
    @Transactional
    public User updateProfile(Integer id, User newData) {
        User existing = userRepository.findById(id).orElseThrow();
        existing.setName(newData.getName());
        if (newData.getPassword() != null && !newData.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(newData.getPassword()));
        }
        return userRepository.save(existing);
    }

    @Override
    @Transactional
    public User saveEmployee(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true); 
        user.setBlocked(false);
        return userRepository.save(user);
    }

    @Override
    public List<User> findAllEmployees() {
        return userRepository.findAll().stream()
                .filter(u -> !u.getRole().getName().equals("ROLE_CITIZEN") 
                          && !u.getRole().getName().equals("ROLE_SUPERADMIN"))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User updateRole(Integer id, Integer roleId) {
        User user = userRepository.findById(id).orElseThrow();
        Role newRole = new Role();
        newRole.setId(roleId);
        user.setRole(newRole);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User toggleBlock(Integer id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setBlocked(!user.isBlocked());
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }

        // 1. Limpiamos quien reportó la incidencia
        incidenceRepository.setInformantNullByUserId(id);

        // 2. Limpiamos quien tenía la tarea asignada (si era operario)
        incidenceRepository.setAssignedNullByUserId(id);

        // 3. Borramos el usuario definitivamente
        userRepository.deleteById(id);
    }

    
    @Override
    @Transactional
    public User registerCitizen(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(false);
        user.setBlocked(false);
        user.setActivationToken(java.util.UUID.randomUUID().toString());

        Role citizenRole = roleRepository.findByName("ROLE_CITIZEN")
                .orElseThrow(() -> new RuntimeException("Default role not found"));
        
        user.setRole(citizenRole);

        return userRepository.save(user);
    }
    
    @Override
    @Transactional
    public User fullUpdate(Integer id, User newData) {
        User existing = userRepository.findById(id).orElseThrow();
        
        // El Superadmin puede cambiarlo TODO
        existing.setName(newData.getName());
        existing.setEmail(newData.getEmail());
        existing.setActive(newData.isActive());
        existing.setBlocked(newData.isBlocked());
        
        if (newData.getRole() != null) {
            existing.setRole(newData.getRole());
        }

        if (newData.getPassword() != null && !newData.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(newData.getPassword()));
        }
        
        return userRepository.save(existing);
    }
}
