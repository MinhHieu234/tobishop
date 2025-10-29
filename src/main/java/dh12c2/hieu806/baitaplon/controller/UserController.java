package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.dto.UserDTO;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${upload.path:uploads}") // thư mục lưu ảnh mặc định
    private String uploadPath;

    public UserController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ================== 👑 ADMIN: Lấy danh sách tất cả users ==================
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAll() {
        try {
            List<UserDTO> list = userRepo.findAll()
                    .stream()
                    .map(UserDTO::fromEntity)
                    .collect(Collectors.toList());

            if (list.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "Không có người dùng nào trong hệ thống."));
            }

            return ResponseEntity.ok(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Không thể lấy danh sách người dùng: " + e.getMessage()));
        }
    }

    // ================== 👑 ADMIN: Lấy user theo ID ==================
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return userRepo.findById(id)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UserDTO.fromEntity(u)))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy người dùng")));
    }

    // ================== 👑 ADMIN: Xóa user ==================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!userRepo.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Người dùng không tồn tại"));
        }
        userRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa người dùng thành công"));
    }

    // ================== 👤 USER: Lấy thông tin profile ==================
    @GetMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        return userRepo.findById(id)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UserDTO.fromEntity(u)))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy hồ sơ người dùng")));
    }

    // ================== 👤 USER: Cập nhật profile (có thể kèm ảnh) ==================
    @PutMapping("/profile/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) MultipartFile avatar
    ) {
        Optional<User> optionalUser = userRepo.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy người dùng"));
        }

        try {
            User user = optionalUser.get();

            if (fullName != null && !fullName.isBlank()) user.setFullName(fullName);
            if (phone != null && !phone.isBlank()) user.setPhone(phone);
            if (address != null && !address.isBlank()) user.setAddress(address);
            if (email != null && !email.isBlank()) user.setEmail(email);

            // Xử lý ảnh đại diện
            if (avatar != null && !avatar.isEmpty()) {
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                String filename = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                File dest = new File(uploadDir, filename);
                avatar.transferTo(dest);

                user.setAvatarUrl("/uploads/" + filename);
            }

            userRepo.save(user);
            return ResponseEntity.ok(UserDTO.fromEntity(user));
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Lỗi khi tải ảnh lên: " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Không thể cập nhật thông tin người dùng: " + e.getMessage()));
        }
    }

    // ================== 🔒 USER: Đổi mật khẩu ==================
    @PutMapping("/profile/{id}/change-password")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null ||
                oldPassword.isBlank() || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập đầy đủ oldPassword và newPassword"));
        }

        return userRepo.findById(id)
                .<ResponseEntity<?>>map(user -> {
                    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu cũ không đúng"));
                    }

                    if (newPassword.length() < 6) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu mới phải có ít nhất 6 ký tự"));
                    }

                    user.setPassword(passwordEncoder.encode(newPassword));
                    userRepo.save(user);
                    return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
                })
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Không tìm thấy người dùng")));
    }
}
