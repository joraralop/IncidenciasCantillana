package com.incidenciascantillana.controllers.rest;

import com.incidenciascantillana.dto.ZoneRequest;
import com.incidenciascantillana.entities.Zone;
import com.incidenciascantillana.service.ZoneService;
import com.incidenciascantillana.views.Views;
import com.fasterxml.jackson.annotation.JsonView;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Polygon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

	@Autowired
	private ZoneService zoneService;

	@GetMapping
	@PreAuthorize("isAuthenticated()")
	@JsonView(Views.Public.class)
	public ResponseEntity<List<Zone>> getAllZones() {
		return ResponseEntity.ok(zoneService.findAll());
	}

	@PostMapping
	@PreAuthorize("hasRole('ROLE_SUPERADMIN')")
	public ResponseEntity<?> createZone(@RequestBody ZoneRequest request) {
		try {
			GeometryFactory gf = new GeometryFactory();
			Coordinate[] coords = request.getCoordinates().stream()
					.map(c -> new Coordinate(c[1], c[0]))
					.toArray(Coordinate[]::new);
			Polygon polygon = gf.createPolygon(coords);

			Zone zone = new Zone();
			zone.setName(request.getName());
			zone.setPolygon(polygon);

			return ResponseEntity.ok(zoneService.save(zone));
		} catch (ResponseStatusException e) {
			return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("Error al crear la zona: " + e.getMessage());
		}
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ROLE_SUPERADMIN')")
	public ResponseEntity<?> updateZone(@PathVariable Integer id, @RequestBody ZoneRequest request) {
	    try {
	        GeometryFactory gf = new GeometryFactory();
	        Coordinate[] coords = request.getCoordinates().stream()
	                .map(c -> new Coordinate(c[1], c[0])) // Asegura [Long, Lat]
	                .toArray(Coordinate[]::new);
	        
	        Polygon polygon = gf.createPolygon(coords);

	        if (polygon == null || polygon.isEmpty()) {
	            return ResponseEntity.badRequest().body("El polígono enviado no es válido.");
	        }

	        Zone zoneData = new Zone();
	        zoneData.setName(request.getName());
	        zoneData.setPolygon(polygon);

	        return ResponseEntity.ok(zoneService.update(id, zoneData));
	    } catch (ResponseStatusException e) {
	        return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
	    } catch (Exception e) {
	        return ResponseEntity.badRequest().body("Error al actualizar la zona: " + e.getMessage());
	    }
	}


	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ROLE_SUPERADMIN')")
	public ResponseEntity<?> deleteZone(@PathVariable Integer id) {
		zoneService.delete(id);
		return ResponseEntity.ok().build();
	}
}
