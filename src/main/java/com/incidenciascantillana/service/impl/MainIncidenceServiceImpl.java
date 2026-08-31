package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.entities.*;
import com.incidenciascantillana.repository.MainIncidenceRepository;
import com.incidenciascantillana.repository.StatusRepository;
import com.incidenciascantillana.repository.IncidenceRepository;
import com.incidenciascantillana.service.MainIncidenceService;
import com.incidenciascantillana.service.IncidenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class MainIncidenceServiceImpl implements MainIncidenceService {

	@Autowired
	private MainIncidenceRepository mainRepository;

	@Autowired
	private IncidenceRepository incidenceRepository;

	@Autowired
	private IncidenceService incidenceService;
	
	@Autowired
	private StatusRepository statusRepository;

	@Override
	@Transactional
	public MainIncidence create(MainIncidence main) {
	    main.setCreationDate(new Date());
	    
	    // Recuperamos el estado "Finished" para comparar por nombre
	    Status finishedStatus = statusRepository.findByName("Finished").orElse(null);
	    
	    if (main.getGlobalStatus() != null && finishedStatus != null && 
	        main.getGlobalStatus().getId().equals(finishedStatus.getId())) {
	        main.setFinishDate(new Date());
	    }

	    MainIncidence savedMain = mainRepository.save(main);

	    if (main.getLinkedIncidences() != null && !main.getLinkedIncidences().isEmpty()) {
	        for (Incidence linked : main.getLinkedIncidences()) {
	            incidenceRepository.findById(linked.getId()).ifPresent(incidence -> {
	                if (incidence.getMainIncidence() == null) {
	                    incidence.setMainIncidence(savedMain);
	                    incidence.setState(savedMain.getGlobalStatus());
	                    incidence.setUserAssigned(savedMain.getUserAssigned());
	                    
	                    // Si el padre está finalizado, la hija hereda la fecha
	                    if (savedMain.getFinishDate() != null) {
	                        incidence.setFinalDate(savedMain.getFinishDate());
	                    }
	                    
	                    incidenceRepository.save(incidence);
	                }
	            });
	        }
	    }
	    return savedMain;
	}

	@Override
	@Transactional
	public MainIncidence update(Integer id, MainIncidence updated) {
	    try {
	        MainIncidence existing = mainRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException("Error: MainIncidence no encontrada con ID: " + id));

	        existing.setName(updated.getName());
	        existing.setInternalDescription(updated.getInternalDescription());
	        existing.setExternalDescription(updated.getExternalDescription());

	        if (updated.getCategory() != null) {
	            Category cat = new Category();
	            cat.setId(updated.getCategory().getId());
	            existing.setCategory(cat);
	        }

	        // Lógica de Estado y Fecha de Finalización por Nombre
	        Status finishedStatus = statusRepository.findByName("Finished").orElse(null);

	        if (updated.getGlobalStatus() != null) {
	            Status stat = new Status();
	            stat.setId(updated.getGlobalStatus().getId());
	            
	            // Comparamos si el estado que viene del front es el ID de "Finished"
	            if (finishedStatus != null && stat.getId().equals(finishedStatus.getId())) { 
	                if (existing.getFinishDate() == null) {
	                    existing.setFinishDate(new Date());
	                }
	            } else {
	                existing.setFinishDate(null);
	            }
	            
	            existing.setGlobalStatus(stat);
	        }

	        if (updated.getUserAssigned() != null) {
	            User user = new User();
	            user.setId(updated.getUserAssigned().getId());
	            existing.setUserAssigned(user);
	        }

	        // Sincronización de Incidencias vinculadas
	        List<Incidence> oldLinks = existing.getLinkedIncidences();
	        List<Incidence> newLinks = updated.getLinkedIncidences();

	        if (oldLinks != null) {
	            for (Incidence oldInc : oldLinks) {
	                boolean stillPresent = newLinks != null && newLinks.stream()
	                    .anyMatch(n -> n.getId().equals(oldInc.getId()));
	                
	                if (!stillPresent) {
	                    oldInc.setMainIncidence(null);
	                    incidenceRepository.save(oldInc);
	                }
	            }
	        }

	        if (newLinks != null) {
	            for (Incidence item : newLinks) {
	                incidenceRepository.findById(item.getId()).ifPresent(i -> {
	                    i.setMainIncidence(existing);
	                    i.setState(existing.getGlobalStatus());
	                    i.setUserAssigned(existing.getUserAssigned());
	                    
	                    // Sincronizamos la fecha de finalización heredada del padre
	                    i.setFinalDate(existing.getFinishDate());
	                    
	                    incidenceRepository.save(i);
	                });
	            }
	        }

	        return mainRepository.save(existing);

	    } catch (Exception e) {
	        throw e;
	    }
	}


	@Override
	public MainIncidence findById(Integer id) {
		return mainRepository.findById(id).orElseThrow();
	}

	@Override
	public List<MainIncidence> findAll() {
		return mainRepository.findAll();
	}

	@Override
	@Transactional
	public MainIncidence linkIncidence(Integer mainId, Integer incidenceId, Integer managerId) {
		MainIncidence main = mainRepository.findById(mainId).orElseThrow();
		Incidence child = incidenceRepository.findById(incidenceId).orElseThrow();

		child.setMainIncidence(main);

		if (main.getUserAssigned() != null) {
			incidenceService.assignOperator(child.getId(), main.getUserAssigned().getId(), managerId);
		}

		if (main.getGlobalStatus() != null) {
			incidenceService.updateStatus(child.getId(), main.getGlobalStatus().getId(), managerId);
		}

		incidenceRepository.save(child);
		return main;
	}

	@Override
	@Transactional
	public MainIncidence updateStatus(Integer mainId, Integer statusId, Integer editorId) {
		MainIncidence main = mainRepository.findById(mainId).orElseThrow();
		Status newStatus = new Status();
		newStatus.setId(statusId);
		main.setGlobalStatus(newStatus);

		if (statusId == 3) {
			main.setFinishDate(new Date());
		}

		if (main.getLinkedIncidences() != null) {
			for (Incidence child : main.getLinkedIncidences()) {
				incidenceService.updateStatus(child.getId(), statusId, editorId);
			}
		}
		return mainRepository.save(main);
	}

	@Override
	@Transactional
	public MainIncidence assignOperator(Integer mainId, Integer operatorId, Integer managerId) {
		MainIncidence main = mainRepository.findById(mainId).orElseThrow();
		User newOperator = new User();
		newOperator.setId(operatorId);
		main.setUserAssigned(newOperator);

		if (main.getLinkedIncidences() != null) {
			for (Incidence child : main.getLinkedIncidences()) {
				incidenceService.assignOperator(child.getId(), operatorId, managerId);
			}
		}
		return mainRepository.save(main);
	}

	@Override
	@Transactional
	public MainIncidence publish(Integer id) {
		MainIncidence main = mainRepository.findById(id).orElseThrow();

		if (main.getGlobalStatus() == null || !main.getGlobalStatus().getName().equals("Finished")) {
			throw new RuntimeException("Cannot publish: Main incidence is not finished yet");
		}

		if (main.getExternalDescription() == null || main.getExternalDescription().isEmpty()) {
			throw new RuntimeException("Cannot publish: External description is missing");
		}

		main.setPublished(true);
		main.setPublicationDate(new Date());

		return mainRepository.save(main);
	}

	@Override
	@Transactional
	public MainIncidence unlinkIncidence(Integer mainId, Integer incidenceId, Integer managerId) {
		MainIncidence main = mainRepository.findById(mainId)
				.orElseThrow(() -> new RuntimeException("Incidencia principal no encontrada"));

		Incidence incidence = incidenceRepository.findById(incidenceId)
				.orElseThrow(() -> new RuntimeException("Incidencia no encontrada"));

		if (incidence.getMainIncidence() != null && incidence.getMainIncidence().getId().equals(mainId)) {
			incidence.setMainIncidence(null);
			incidenceRepository.save(incidence);

		} else {
			throw new RuntimeException("La incidencia no pertenece a esta agrupación");
		}

		return main;
	}
	
	@Override
	@Transactional
	public void delete(Integer id) {
	    MainIncidence main = mainRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("MainIncidence no encontrada"));

	    if (main.getLinkedIncidences() != null) {
	        for (Incidence linked : main.getLinkedIncidences()) {
	            linked.setMainIncidence(null);
	            incidenceRepository.save(linked);
	        }
	    }

	    mainRepository.delete(main);
	}


}
