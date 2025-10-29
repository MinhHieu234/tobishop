package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.entity.Role;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')") // ✅ Chỉ ADMIN có quyền quản lý khách hàng
public class CustomerController {

    private final UserRepository userRepo;

    public CustomerController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // ============================================================
    // ✅ Lấy danh sách tất cả khách hàng (ROLE_USER)
    // ============================================================
    @GetMapping
    public ResponseEntity<?> getAllCustomers() {
        List<User> customers = userRepo.findByRole(Role.ROLE_USER);

        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", customers.isEmpty()
                        ? "Không có khách hàng nào trong hệ thống."
                        : "Lấy danh sách khách hàng thành công.",
                "data", customers
        ));
    }

    // ============================================================
    // ✅ Lấy thông tin chi tiết khách hàng theo ID
    // ============================================================
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
        return userRepo.findById(id)
                .filter(u -> u.getRole() == Role.ROLE_USER)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(Map.of(
                        "status", 200,
                        "message", "Lấy thông tin khách hàng thành công.",
                        "data", user
                )))
                .orElse(ResponseEntity.status(404).body(Map.of(
                        "status", 404,
                        "error", "Không tìm thấy khách hàng có ID = " + id
                )));
    }

    // ============================================================
    // ✅ Tìm kiếm khách hàng theo tên, email hoặc SĐT
    // ============================================================
    @GetMapping("/search")
    public ResponseEntity<?> searchCustomers(@RequestParam String keyword) {
        List<User> result = userRepo.searchCustomer(keyword);

        return ResponseEntity.ok(Map.of(
                "status", 200,
                "keyword", keyword,
                "resultCount", result.size(),
                "data", result
        ));
    }

    // ============================================================
    // ✅ Cập nhật thông tin khách hàng (PUT /api/customers/{id})
    // ============================================================
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        return userRepo.findById(id)
                .filter(u -> u.getRole() == Role.ROLE_USER)
                .map(user -> {
                    if (updates.containsKey("fullName")) {
                        user.setFullName((String) updates.get("fullName"));
                    }
                    if (updates.containsKey("phone")) {
                        user.setPhone((String) updates.get("phone"));
                    }
                    if (updates.containsKey("address")) {
                        user.setAddress((String) updates.get("address"));
                    }

                    userRepo.save(user);
                    return ResponseEntity.ok(Map.of(
                            "status", 200,
                            "message", "Cập nhật khách hàng thành công.",
                            "data", user
                    ));
                })
                .orElse(ResponseEntity.status(404).body(Map.of(
                        "status", 404,
                        "error", "Không tìm thấy khách hàng để cập nhật."
                )));
    }

    // ============================================================
    // ✅ Xóa khách hàng (DELETE /api/customers/{id})
    // ============================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
        return userRepo.findById(id)
                .filter(u -> u.getRole() == Role.ROLE_USER)
                .map(u -> {
                    userRepo.delete(u);
                    return ResponseEntity.ok(Map.of(
                            "status", 200,
                            "message", "Đã xóa khách hàng thành công."
                    ));
                })
                .orElse(ResponseEntity.status(404).body(Map.of(
                        "status", 404,
                        "error", "Không tìm thấy khách hàng cần xóa."
                )));
    }
}
