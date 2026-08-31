package com.incidenciascantillana.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.MainIncidence;

public interface MainIncidenceRepository extends JpaRepository<MainIncidence, Integer> {

}
