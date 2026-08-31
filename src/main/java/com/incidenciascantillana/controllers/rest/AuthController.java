package com.incidenciascantillana.controllers.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.incidenciascantillana.dto.AuthenticationRequest;
import com.incidenciascantillana.dto.AuthenticationResponse;
import com.incidenciascantillana.entities.User;
import com.incidenciascantillana.repository.UserRepository;
import com.incidenciascantillana.security.JwtService;
import com.incidenciascantillana.service.EmailService;
import com.incidenciascantillana.service.UserService;
import com.incidenciascantillana.views.Views;
import com.fasterxml.jackson.annotation.JsonView;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@Autowired
	private EmailService emailService;
	
	@Autowired
	private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User registeredUser = userService.registerCitizen(user);
            emailService.sendVerificationEmail(registeredUser.getEmail(), registeredUser.getActivationToken());
            return ResponseEntity.ok("User registered. Please check your email.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Registration failed: " + e.getMessage());
        }
    }

    @GetMapping("/confirm")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> confirmAccount(@RequestParam("token") String token) {
        User user = userRepository.findByActivationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        user.setActive(true);
        user.setActivationToken(null);
        userRepository.save(user);

        return ResponseEntity.ok("Account activated successfully.");
    }

    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    @JsonView(Views.Public.class)
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        
        if (!user.isActive()) {
            return ResponseEntity.status(403).body(null); 
        }

        String jwtToken = jwtService.generateToken(user);
        
        return ResponseEntity.ok(new AuthenticationResponse(jwtToken, user));
    }
}
