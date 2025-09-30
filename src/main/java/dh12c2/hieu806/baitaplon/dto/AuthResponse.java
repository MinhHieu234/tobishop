package dh12c2.hieu806.baitaplon.dto;

public class AuthResponse {
    private String token;
    private String username;
    private String role;

    // Constructor đầy đủ
    public AuthResponse(String token, String username, String role) {
        this.token = token;
        this.username = username;
        this.role = role;
    }

    // Constructor chỉ có token (nếu muốn giữ nguyên cách cũ)
    public AuthResponse(String token) {
        this.token = token;
    }

    // ===== Getters & Setters =====
    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }
}
