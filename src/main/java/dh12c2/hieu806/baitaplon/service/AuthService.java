package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.dto.LoginRequest;
import dh12c2.hieu806.baitaplon.dto.RegisterRequest;
import dh12c2.hieu806.baitaplon.entity.Role;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import dh12c2.hieu806.baitaplon.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepo,
                       PasswordEncoder encoder,
                       AuthenticationManager authManager,
                       JwtService jwtService) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    // Đăng ký user mới (mặc định ROLE_USER)
    public String register(RegisterRequest req) {
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(encoder.encode(req.getPassword())); // mã hóa mật khẩu
        u.setEmail(req.getEmail());
        u.setRole(Role.ROLE_USER);
        userRepo.save(u);
        return "Register success!";
    }

    // Đăng nhập -> trả về JWT token
    public String login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        var user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return jwtService.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole().name().replace("ROLE_", ""))
                        .build()
        );
    }

    // Lấy user từ username (dùng trong AuthController để trả về info)
    public User getUserByUsername(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
