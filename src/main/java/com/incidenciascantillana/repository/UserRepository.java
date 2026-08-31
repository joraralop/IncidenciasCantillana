package com.incidenciascantillana.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.User;

public interface UserRepository extends JpaRepository<User, Integer> {
	
	Optional<User> findByEmail(String email);
	
	Optional<User> findByActivationToken(String token);

}
