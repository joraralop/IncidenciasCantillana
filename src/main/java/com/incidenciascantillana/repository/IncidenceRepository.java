package com.incidenciascantillana.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.incidenciascantillana.entities.Incidence;

public interface IncidenceRepository extends JpaRepository<Incidence, Integer> {
	
	// Buscar incidencias que actualmente no pertenecen a ninguna zona
    List<Incidence> findByZoneIsNull();

    // Buscar incidencias que pertenecen a una zona concreta
    List<Incidence> findByZoneId(Integer zoneId);
    
    @Modifying
    @Query("UPDATE Incidence i SET i.category = null WHERE i.category.id = :categoryId")
    void setCategoryNullByCategoryId(Integer categoryId);
    
    @Modifying
    @Query("UPDATE Incidence i SET i.userInformant = null WHERE i.userInformant.id = :userId")
    void setInformantNullByUserId(Integer userId);
    
    @Modifying
    @Query("UPDATE Incidence i SET i.userAssigned = null WHERE i.userAssigned.id = :userId")
    void setAssignedNullByUserId(Integer userId);


}
