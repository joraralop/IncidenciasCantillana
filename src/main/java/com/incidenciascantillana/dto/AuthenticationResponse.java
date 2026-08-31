package com.incidenciascantillana.dto;

import com.incidenciascantillana.entities.Role;
import com.incidenciascantillana.entities.User;

public class AuthenticationResponse {
    private String token;
    private UserDTO user;

    public AuthenticationResponse(String token, User userEntity) {
        this.token = token;
        
        this.user = new UserDTO(userEntity);
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }

    public static class UserDTO {
        private Integer id;
        private String name;
        private String email;
        private RoleDTO role;
        private boolean isActive;
        private boolean isBlocked;

        public UserDTO(User user) {
            this.id = user.getId();
            this.name = user.getName();
            this.email = user.getEmail();
            this.role = new RoleDTO(user.getRole().getName());
            this.isActive = user.isActive();
            this.isBlocked = user.isBlocked();
        }

        public Integer getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public RoleDTO getRole() { return role; }
        public boolean isIsActive() { return isActive; }
        public boolean isIsBlocked() { return isBlocked; }
    }
    
    public static class RoleDTO {
        private Integer id;
        private String name;

        public RoleDTO(String name) {
            this.id = null;
            this.name = name;
        }

        public Integer getId() { return id; }
        public String getName() { return name; }
    }
}
