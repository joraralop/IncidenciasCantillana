package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.Incidence;
import com.incidenciascantillana.entities.Zone;
import com.incidenciascantillana.repository.IncidenceRepository;
import com.incidenciascantillana.repository.ZoneRepository;
import com.incidenciascantillana.service.ZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ZoneServiceImpl implements ZoneService {

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private IncidenceRepository incidenceRepository;

    @Override
    public List<Zone> findAll() {
        return zoneRepository.findAll();
    }

    @Override
    @Transactional
    public Zone save(Zone zone) {
        String wkt = zone.getPolygon().toText();
        Integer overlapsCount = zoneRepository.countOverlaps(wkt, null);
        
        if (overlapsCount != null && overlapsCount > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La zona invade el área de otra zona existente.");
        }
        
        Zone saved = zoneRepository.save(zone);
        recalculateOrphans(); 
        return saved;
    }

    @Override
    @Transactional
    public Zone update(Integer id, Zone zone) {
        Zone existing = zoneRepository.findById(id).orElseThrow();
       
        
        // 1. Validar superposición ignorando la zona actual (pasando su ID)
        String wkt = zone.getPolygon().toText();
        Integer overlapsCount = zoneRepository.countOverlaps(wkt, id); // Pasamos el 'id' para excluirla
        
        if (overlapsCount != null && overlapsCount > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La actualización haría que esta zona invada el área de otra.");
        }
        
        
        // 2. Actualizar datos
        existing.setName(zone.getName());
        existing.setPolygon(zone.getPolygon());
        Zone saved = zoneRepository.save(existing);
       
        // 3. Recalcular incidencias
        // Primero liberamos las que se salieron y luego capturamos las huérfanas que entraron
        recalculateZoneIncidences(id); 
      
        recalculateOrphans();          
      
        return saved;
    }


    @Override
    @Transactional
    public void delete(Integer id) {
        // 1. Buscamos todas las incidencias que pertenecen a esta zona
        List<Incidence> members = incidenceRepository.findByZoneId(id);
        
        // 2. Las ponemos a null directamente
        for (Incidence incidence : members) {
            incidence.setZone(null);
            incidenceRepository.save(incidence);
        }
        
        // 3. Ahora que no hay incidencias apuntando a la zona, la borramos
        zoneRepository.deleteById(id);
    }

    private void recalculateOrphans() {
        List<Incidence> orphans = incidenceRepository.findByZoneIsNull();
        List<Zone> allZones = zoneRepository.findAll();

        for (Incidence incidence : orphans) {
            // Verificamos que la incidencia tenga ubicación para evitar NullPointerException
            if (incidence.getUbication() == null) continue;

            for (Zone zone : allZones) {
                if (zone.getPolygon() != null && zone.getPolygon().contains(incidence.getUbication())) {
                    incidence.setZone(zone);
                    incidenceRepository.save(incidence);
                    break; 
                }
            }
        }
    }

    private void recalculateZoneIncidences(Integer zoneId) {
        List<Incidence> members = incidenceRepository.findByZoneId(zoneId);
        // Buscamos la zona actualizada para comparar con la nueva geometría
        Optional<Zone> zoneOpt = zoneRepository.findById(zoneId);

        for (Incidence incidence : members) {
            if (incidence.getUbication() == null) {
                incidence.setZone(null);
                incidenceRepository.save(incidence);
                continue;
            }

            // Si la zona ha sido borrada (isEmpty) o el punto ya no está dentro de la nueva forma
            if (zoneOpt.isEmpty() || !zoneOpt.get().getPolygon().contains(incidence.getUbication())) {
                incidence.setZone(null);
                incidenceRepository.save(incidence);
            }
        }
    }

}
