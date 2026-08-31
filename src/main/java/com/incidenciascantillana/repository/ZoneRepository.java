package com.incidenciascantillana.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.incidenciascantillana.entities.Zone;

public interface ZoneRepository extends JpaRepository<Zone, Integer> {
    
    // 1. Corregimos el uso del Point para que se envíe como texto (WKT) 
    // y la base de datos lo convierta. Esto evita el error de "g is null".
    @Query(value = "SELECT * FROM zone WHERE ST_Contains(polygon, ST_GeomFromText(:wkt)) LIMIT 1", nativeQuery = true)
    Optional<Zone> findZoneByLocation(@Param("wkt") String wkt);
    
    // 2. Mantenemos tu lógica de intersección pero aseguramos el manejo del ID nulo
    @Query(value = "SELECT COUNT(*) FROM zone " +
            "WHERE ST_Area(ST_Intersection(polygon, ST_GeomFromText(:wkt))) > 0.000001 " +
            "AND (:id IS NULL OR id_zone <> :id)", nativeQuery = true)
    Integer countOverlaps(@Param("wkt") String wkt, @Param("id") Integer id);
}
