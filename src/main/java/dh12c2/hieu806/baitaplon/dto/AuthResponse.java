package dh12c2.hieu806.baitaplon.dto;

public class AuthResponse {
    private String token;
    private Long userId;     // ✅ thêm userId
    private String username;
    private String role;

    // ===== Constructors =====
    public AuthResponse(String token, Long userId, String username, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    // Nếu chỉ muốn trả token (trường hợp đặc biệt)
    public AuthResponse(String token) {
        this.token = token;
    }

    // ===== Getters & Setters =====
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
