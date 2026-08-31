package com.incidenciascantillana.controllers.rest;

import com.incidenciascantillana.entities.User;
import com.incidenciascantillana.security.JwtService;
import com.incidenciascantillana.service.UserService;
import com.incidenciascantillana.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtService jwtService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<User> getMyProfile(@RequestHeader("Authorization") String token) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(userService.findById(userId));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @JsonView(Views.Public.class)
    public ResponseEntity<User> updateMyProfile(@RequestHeader("Authorization") String token, @RequestBody User user) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.ok(userService.updateProfile(userId, user));
    }

    @DeleteMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteMyAccount(@RequestHeader("Authorization") String token) {
        Integer userId = jwtService.extractUserId(token.substring(7));
        userService.delete(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/employees")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<User> createEmployee(@RequestBody User user) {
        return ResponseEntity.ok(userService.saveEmployee(user));
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole( 'ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<User>> getEmployees() {
        return ResponseEntity.ok(userService.findAllEmployees());
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<User> fullUpdateUser(@PathVariable Integer id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateProfile(id, user));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<User> updateRole(@PathVariable Integer id, @RequestBody Map<String, Integer> payload) {
        return ResponseEntity.ok(userService.updateRole(id, payload.get("roleId")));
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    @JsonView(Views.Internal.class)
    public ResponseEntity<User> blockUser(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.toggleBlock(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_SUPERADMIN')")
    public ResponseEntity<?> hardDeleteUser(@PathVariable Integer id) {
        userService.delete(id);
        return ResponseEntity.ok().build();
    }
}
