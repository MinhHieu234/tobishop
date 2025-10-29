package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.*;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        // Gọi service để xác thực và generate token
        String token = authService.login(req);

        // Lấy thông tin user
        User user = authService.getUserByUsername(req.getUsername());

        // Trả về token + thông tin user
        return ResponseEntity.ok(new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getRole().name()
        ));
    }
}
