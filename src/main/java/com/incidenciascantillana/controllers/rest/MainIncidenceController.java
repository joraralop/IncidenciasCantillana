package com.incidenciascantillana.controllers.rest;

import com.incidenciascantillana.entities.MainIncidence;
import com.incidenciascantillana.security.JwtService;
import com.incidenciascantillana.service.MainIncidenceService;
import com.incidenciascantillana.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/main-incidences")
public class MainIncidenceController {

    @Autowired
    private MainIncidenceService mainService;

    @Autowired
    private JwtService jwtService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> create(@RequestBody MainIncidence main) {
        return ResponseEntity.ok(mainService.create(main));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_OPERATOR','ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> update(@PathVariable Integer id, @RequestBody MainIncidence main) {
        return ResponseEntity.ok(mainService.update(id, main));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_OPERATOR', 'ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<MainIncidence>> getAll() {
        return ResponseEntity.ok(mainService.findAll());
    }

    @PatchMapping("/{id}/link")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> link(@PathVariable Integer id, @RequestBody Map<String, Integer> payload, @RequestHeader("Authorization") String token) {
        Integer managerId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(mainService.linkIncidence(id, payload.get("incidenceId"), managerId));
    }
    
    @PatchMapping("/{id}/unlink")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> unlink(
            @PathVariable Integer id, 
            @RequestBody Map<String, Integer> payload, 
            @RequestHeader("Authorization") String token) {
        
        Integer managerId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(mainService.unlinkIncidence(id, payload.get("incidenceId"), managerId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ROLE_OPERATOR', 'ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> updateStatus(
            @PathVariable Integer id, 
            @RequestBody Map<String, Integer> payload, 
            @RequestHeader("Authorization") String token) {
        
        String jwt = token.substring(7);
        Integer editorId = jwtService.extractUserId(jwt);
        String userRole = jwtService.extractRole(jwt);
        
        MainIncidence main = mainService.findById(id);

        boolean isStaff = userRole.equals("ROLE_MANAGER") || userRole.equals("ROLE_ADMIN") || userRole.equals("ROLE_SUPERADMIN");
        boolean isAssignedOperator = userRole.equals("ROLE_OPERATOR") && 
                                     main.getUserAssigned() != null && 
                                     main.getUserAssigned().getId().equals(editorId);

        if (isStaff || isAssignedOperator) {
            return ResponseEntity.ok(mainService.updateStatus(id, payload.get("statusId"), editorId));
        }

        return ResponseEntity.status(403).build();
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> assignOperator(@PathVariable Integer id, @RequestBody Map<String, Integer> payload, @RequestHeader("Authorization") String token) {
        Integer managerId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(mainService.assignOperator(id, payload.get("operatorId"), managerId));
    }
    
    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<MainIncidence> publish(@PathVariable Integer id) {
        return ResponseEntity.ok(mainService.publish(id));
    }
    
    @GetMapping("/public")
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<List<MainIncidence>> getPublicIncidences() {
        List<MainIncidence> publicList = mainService.findAll().stream()
                .filter(MainIncidence::isPublished)
                .collect(Collectors.toList());
        return ResponseEntity.ok(publicList);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        mainService.delete(id);
        return ResponseEntity.ok().build();
    }

}
