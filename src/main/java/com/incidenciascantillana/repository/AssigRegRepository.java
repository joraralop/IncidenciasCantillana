package com.incidenciascantillana.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.AssigReg;

public interface AssigRegRepository extends JpaRepository<AssigReg, Integer> {

	void deleteByIncidenceId(Integer id);

}
