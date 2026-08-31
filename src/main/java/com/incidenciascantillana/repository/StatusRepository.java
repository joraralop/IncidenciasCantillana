package com.incidenciascantillana.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.Status;
import com.incidenciascantillana.entities.User;

public interface StatusRepository extends JpaRepository<Status, Integer> {
	
	Optional<Status> findByName(String name);
 
}
