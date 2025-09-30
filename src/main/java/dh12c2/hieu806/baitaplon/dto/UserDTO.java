package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.User;

public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String role;

    // ===== Constructor =====
    public UserDTO(Long id, String username, String email, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    // ===== Getters =====
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }

    // ===== Convert Entity -> DTO =====
    public static UserDTO fromEntity(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
