package com.incidenciascantillana.controllers.rest;

import com.incidenciascantillana.dto.IncidenceRequest;
import com.incidenciascantillana.entities.Category;
import com.incidenciascantillana.entities.Incidence;
import com.incidenciascantillana.entities.Status;
import com.incidenciascantillana.entities.User;
import com.incidenciascantillana.security.JwtService;
import com.incidenciascantillana.service.IncidenceService;
import com.incidenciascantillana.service.StorageService;
import com.incidenciascantillana.views.Views;

import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidences")
public class IncidenceController {

    @Autowired
    private IncidenceService incidenceService;

    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private StorageService storageService;

    @Value("${app.upload.url}")
    private String uploadUrl;

    @PostMapping(consumes = {"multipart/form-data"})
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<?> createIncidence(
            @RequestHeader("Authorization") String token,
            @RequestPart("incidence") String incidenceJson,
            @RequestPart("file") MultipartFile file) {

        ObjectMapper objectMapper = new ObjectMapper();
        IncidenceRequest request;
        try {
            request = objectMapper.readValue(incidenceJson, IncidenceRequest.class);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error en formato JSON: " + e.getMessage());
        }
        
        
        
        if (request.getLongitude() == null || request.getLatitude() == null) {
            return ResponseEntity.badRequest().body("Error: Coordenadas nulas");
        }

        String jwt = token.substring(7);
        Integer userId = jwtService.extractUserId(jwt);
        String userRole = jwtService.extractRole(jwt);

        Incidence incidence = new Incidence();
        incidence.setName(request.getName());
        incidence.setDefinition(request.getDefinition());
        incidence.setLocationDescription(request.getLocationDescription());
        
        if (request.getCategoryId() != null) {
            Category cat = new Category();
            cat.setId(request.getCategoryId());
            incidence.setCategory(cat);
        }

        boolean isStaff = userRole.equals("ROLE_OPERATOR") || userRole.equals("ROLE_MANAGER") || 
                          userRole.equals("ROLE_ADMIN") || userRole.equals("ROLE_SUPERADMIN");

        boolean isManagerUp = userRole.equals("ROLE_MANAGER") || userRole.equals("ROLE_ADMIN") || 
                              userRole.equals("ROLE_SUPERADMIN");

        if (isStaff && request.getStatusId() != null) {
            Status s = new Status();
            s.setId(request.getStatusId());
            incidence.setState(s);
        }

        if (isManagerUp && request.getAssignedUserId() != null) {
            User worker = new User();
            worker.setId(request.getAssignedUserId());
            incidence.setUserAssigned(worker);
        }

        GeometryFactory geometryFactory = new GeometryFactory();
        Point point = geometryFactory.createPoint(new Coordinate(request.getLongitude(), request.getLatitude()));
        incidence.setUbication(point);
        
        String fileName = storageService.store(file);
        incidence.setUrlImage(uploadUrl + fileName);
        
        return ResponseEntity.ok(incidenceService.save(incidence, userId));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<List<Incidence>> getMyIncidences(@RequestHeader("Authorization") String token) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(incidenceService.findByUserId(userId));
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<Incidence> getMyIncidenceById(
            @RequestHeader("Authorization") String token, 
            @PathVariable Integer id) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(incidenceService.findByIdAndUserId(id, userId));
    }

    @DeleteMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteMyIncidence(@RequestHeader("Authorization") String token, @PathVariable Integer id) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        incidenceService.deleteIfOwned(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<Incidence>> getAllIncidences(
            @RequestParam(required = false) Integer zoneId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer statusId) {
        return ResponseEntity.ok(incidenceService.findAllFiltered(zoneId, categoryId, statusId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<Incidence> getIncidenceById(@PathVariable Integer id) {
        return ResponseEntity.ok(incidenceService.findById(id));
    }


    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<Incidence> verifyIncidence(@PathVariable Integer id) {
        return ResponseEntity.ok(incidenceService.verify(id));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<Incidence>> getAssignedIncidences(@RequestHeader("Authorization") String token) {
        Integer operatorId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(incidenceService.findAssignedToOperator(operatorId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<Incidence> updateStatus(
            @PathVariable Integer id, 
            @RequestBody Map<String, Integer> payload, 
            @RequestHeader("Authorization") String token) {
        Integer editorId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(incidenceService.updateStatus(id, payload.get("statusId"), editorId));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<Incidence> assignOperator(
            @PathVariable Integer id, 
            @RequestBody Map<String, Integer> payload, 
            @RequestHeader("Authorization") String token) {
        Integer managerId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(incidenceService.assignOperator(id, payload.get("operatorId"), managerId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<Incidence> fullUpdate(
            @PathVariable Integer id, 
            @RequestBody IncidenceRequest request) {
        
        Incidence incidenceData = new Incidence();
        incidenceData.setName(request.getName());
        incidenceData.setDefinition(request.getDefinition());
        incidenceData.setLocationDescription(request.getLocationDescription());
        
        if (request.getLongitude() != null && request.getLatitude() != null) {
            GeometryFactory geometryFactory = new GeometryFactory();
            Point point = geometryFactory.createPoint(new Coordinate(request.getLongitude(), request.getLatitude()));
            incidenceData.setUbication(point);
        }

        if (request.getCategoryId() != null) {
            Category cat = new Category();
            cat.setId(request.getCategoryId());
            incidenceData.setCategory(cat);
        }

        return ResponseEntity.ok(incidenceService.update(id, incidenceData));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    public ResponseEntity<?> hardDelete(@PathVariable Integer id) {
        incidenceService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<?> getHistory(@PathVariable Integer id) {
        return ResponseEntity.ok(incidenceService.getHistory(id));
    }
    
    @GetMapping("/unlinked")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<Incidence>> getUnlinkedIncidences() {
        return ResponseEntity.ok(incidenceService.findUnlinked());
    }

    @GetMapping("/main/{mainIncidenceId}")
    @PreAuthorize("hasAnyRole('OPERATOR', 'MANAGER', 'ADMIN', 'SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<Incidence>> getByMainIncidence(@PathVariable Integer mainIncidenceId) {
        return ResponseEntity.ok(incidenceService.findByMainIncidence(mainIncidenceId));
    }

}
