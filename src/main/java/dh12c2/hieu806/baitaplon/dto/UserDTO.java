package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.Role;
import dh12c2.hieu806.baitaplon.entity.User;

public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String role;
    private String avatarUrl; // link ảnh đại diện

    // ===== Constructors =====
    public UserDTO() {}

    public UserDTO(Long id, String username, String email, String fullName,
                   String phone, String address, String role, String avatarUrl) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.avatarUrl = avatarUrl;
    }

    // ===== Convert từ Entity sang DTO =====
    public static UserDTO fromEntity(User u) {
        return new UserDTO(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                u.getAddress(),
                u.getRole().name(),
                u.getAvatarUrl()
        );
    }

    // ===== Convert ngược từ DTO sang Entity mới =====
    public User toEntity() {
        User user = new User();
        updateEntity(user); // tái sử dụng logic update
        return user;
    }

    // ===== Update dữ liệu từ DTO vào User có sẵn =====
    public void updateEntity(User user) {
        if (this.id != null) user.setId(this.id);
        if (this.username != null) user.setUsername(this.username);
        if (this.email != null) user.setEmail(this.email);
        if (this.fullName != null) user.setFullName(this.fullName);
        if (this.phone != null) user.setPhone(this.phone);
        if (this.address != null) user.setAddress(this.address);
        if (this.avatarUrl != null) user.setAvatarUrl(this.avatarUrl);

        if (this.role != null) {
            try {
                user.setRole(Role.valueOf(this.role));
            } catch (IllegalArgumentException e) {
                user.setRole(Role.ROLE_USER); // fallback mặc định
            }
        }
    }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
