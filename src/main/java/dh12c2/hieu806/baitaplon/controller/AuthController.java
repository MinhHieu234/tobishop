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
        String token = authService.login(req);

        // Lấy user từ service để trả thêm thông tin
        User user = authService.getUserByUsername(req.getUsername());

        return ResponseEntity.ok(new AuthResponse(
                token,
                user.getUsername(),
                user.getRole().name()
        ));
    }
}
