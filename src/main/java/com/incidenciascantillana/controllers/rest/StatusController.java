package com.incidenciascantillana.controllers.rest;

import com.incidenciascantillana.entities.Status;
import com.incidenciascantillana.service.StatusService;
import com.incidenciascantillana.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    @Autowired
    private StatusService statusService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<List<Status>> getAllStatus() {
        return ResponseEntity.ok(statusService.findAll());
    }
}
