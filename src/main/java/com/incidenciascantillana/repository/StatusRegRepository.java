package com.incidenciascantillana.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.incidenciascantillana.entities.StatusReg;

public interface StatusRegRepository extends JpaRepository<StatusReg, Integer>{

	void deleteByIncidenceId(Integer id);

}
