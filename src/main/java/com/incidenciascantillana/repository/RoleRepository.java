package com.incidenciascantillana.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Integer> {
	
	Optional<Role> findByName(String name);

}
