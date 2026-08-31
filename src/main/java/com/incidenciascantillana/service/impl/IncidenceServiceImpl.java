package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.*;
import com.incidenciascantillana.repository.*;
import com.incidenciascantillana.service.IncidenceService;
import com.incidenciascantillana.service.StorageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class IncidenceServiceImpl implements IncidenceService {

	@Autowired
	private IncidenceRepository repository;

	@Autowired
	private StatusRegRepository statusRegRepository;

	@Autowired
	private AssigRegRepository assigRegRepository;

	@Autowired
	private ZoneRepository zoneRepository;
	
	@Autowired
	private StatusRepository statusRepository;

	@Autowired
	private StorageService storageService;

	@Override
    @Transactional
    public Incidence save(Incidence incidence, Integer userId) {
        User informant = new User();
        informant.setId(userId);
        incidence.setUserInformant(informant);
        incidence.setStartDate(new Date());

        if (incidence.getState() == null) {
            Status unverifiedStatus = statusRepository.findByName("Unverified")
                .orElseThrow(() -> new RuntimeException("Error: Estado inicial no encontrado en la base de datos"));
            incidence.setState(unverifiedStatus);
        }

        if (incidence.getUbication() != null) {
        	 String wktPoint = incidence.getUbication().toText();
        	 Optional<Zone> detectedZone = zoneRepository.findZoneByLocation(wktPoint);
            if (detectedZone.isPresent()) {
                incidence.setZone(detectedZone.get());
            } else {
                incidence.setZone(null);
            }
        }
        
        return repository.save(incidence);
    }

	@Override
	public List<Incidence> findByUserId(Integer userId) {
	    return repository.findAll().stream()
	            .filter(i -> i.getUserInformant() != null && i.getUserInformant().getId().equals(userId))
	            .collect(Collectors.toList());
	}

	@Override
	@Transactional
	public void deleteIfOwned(Integer id, Integer userId) {
		Incidence incidence = repository.findById(id).orElseThrow();
		if (incidence.getUserInformant().getId().equals(userId)) {
			this.delete(id);
		}
	}

	@Override
	public List<Incidence> findAllFiltered(Integer zoneId, Integer categoryId, Integer statusId) {
	    return repository.findAll().stream()
	            .filter(i -> zoneId == null || (i.getZone() != null && i.getZone().getId().equals(zoneId)))
	            .filter(i -> categoryId == null || (i.getCategory() != null && i.getCategory().getId().equals(categoryId)))
	            .filter(i -> statusId == null || (i.getState() != null && i.getState().getId().equals(statusId)))
	            .collect(Collectors.toList());
	}


	@Override
	public Incidence findById(Integer id) {
		return repository.findById(id).orElseThrow();
	}

    @Override
    public Incidence findByIdAndUserId(Integer id, Integer userId) {
        Incidence incidence = repository.findById(id).orElseThrow();
        if (!incidence.getUserInformant().getId().equals(userId)) {
            throw new RuntimeException("No tienes permiso para ver esta incidencia");
        }
        return incidence;
    }

	@Override
	@Transactional
	public Incidence verify(Integer id) {
		Incidence incidence = repository.findById(id).orElseThrow();
        String currentStatus = incidence.getState().getName();

        if (currentStatus.equals("Unverified") || currentStatus.equals("Cancelled")) {
            Status verifiedStatus = statusRepository.findByName("Verified")
                .orElseThrow(() -> new RuntimeException("Error: Estado Verified no encontrado"));
            incidence.setState(verifiedStatus);
        }
		return repository.save(incidence);
	}

	@Override
	public List<Incidence> findAssignedToOperator(Integer operatorId) {
		return repository.findAll().stream()
				.filter(i -> i.getUserAssigned() != null && i.getUserAssigned().getId().equals(operatorId))
				.collect(Collectors.toList());
	}

	@Override
	@Transactional
	public Incidence updateStatus(Integer id, Integer statusId, Integer editorId) {
		Incidence incidence = repository.findById(id).orElseThrow();
		Status newStatus = statusRepository.findById(statusId).orElseThrow();

		StatusReg reg = new StatusReg();
		reg.setIncidence(incidence);
		reg.setPreviousState(incidence.getState());
		reg.setNewState(newStatus);
		reg.setChangeDate(new Date());

		User editor = new User();
		editor.setId(editorId);
		reg.setEditor(editor);

		statusRegRepository.save(reg);

		incidence.setState(newStatus);

        if (newStatus.getName().equalsIgnoreCase("Finished")) {
            incidence.setFinalDate(new Date());
        } else {
            incidence.setFinalDate(null);
        }

		return repository.save(incidence);
	}

	@Override
	@Transactional
	public Incidence assignOperator(Integer id, Integer operatorId, Integer managerId) {
		Incidence incidence = repository.findById(id).orElseThrow();

		User newOperator = new User();
		newOperator.setId(operatorId);

		AssigReg reg = new AssigReg();
		reg.setIncidence(incidence);
		reg.setPreviousAssigned(incidence.getUserAssigned());
		reg.setNewAssigned(newOperator);
		reg.setChangeDate(new Date());

		User manager = new User();
		manager.setId(managerId);
		reg.setEditor(manager);

		assigRegRepository.save(reg);

		incidence.setUserAssigned(newOperator);
		return repository.save(incidence);
	}

    @Override
    @Transactional
    public Incidence update(Integer id, Incidence updated) {
        Incidence existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incidencia no encontrada"));

        existing.setName(updated.getName());
        existing.setDefinition(updated.getDefinition());
        existing.setLocationDescription(updated.getLocationDescription());
        
        if (updated.getUbication() != null) {
            existing.setUbication(updated.getUbication());
            String wktPoint = updated.getUbication().toText();
            Optional<Zone> detectedZone = zoneRepository.findZoneByLocation(wktPoint);
            existing.setZone(detectedZone.orElse(null));
        }

        if (updated.getCategory() != null) {
            existing.setCategory(updated.getCategory());
        }

        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Incidence incidence = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incidencia no encontrada"));

        if (incidence.getUrlImage() != null && !incidence.getUrlImage().isEmpty()) {
            try {
                String url = incidence.getUrlImage();
                String fileName = url.substring(url.lastIndexOf("/") + 1);
                
                storageService.delete(fileName);
            } catch (Exception e) {
                System.err.println("No se pudo borrar el archivo físico: " + e.getMessage());
            }
        }

        // 2. Limpieza de historiales (importante para evitar errores de FK como vimos antes)
        statusRegRepository.deleteByIncidenceId(id);
        assigRegRepository.deleteByIncidenceId(id);

        // 3. Borrar de la base de datos
        repository.delete(incidence);
        System.out.println("Incidencia borrada de la base de datos.");
    }

	@Override
	public Object getHistory(Integer id) {
		Incidence incidence = repository.findById(id).orElseThrow();
		return Map.of("statusChanges", incidence.getStatusHistory(), "assignmentChanges",
				incidence.getAssignmentHistory());
	}
	
    @Override
    public List<Incidence> findUnlinked() {
        return repository.findAll().stream()
                .filter(i -> i.getMainIncidence() == null)
                .collect(Collectors.toList());
    }

    @Override
    public List<Incidence> findByMainIncidence(Integer mainIncidenceId) {
        return repository.findAll().stream()
                .filter(i -> i.getMainIncidence() != null && i.getMainIncidence().getId().equals(mainIncidenceId))
                .collect(Collectors.toList());
    }

}
