package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository   // ✅ RẤT QUAN TRỌNG
public interface UserRepository extends JpaRepository<User, Long> {

    // 🔹 Tìm user theo username
    Optional<User> findByUsername(String username);

    // 🔹 Không phân biệt hoa thường
    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)")
    Optional<User> findByUsernameIgnoreCase(@Param("username") String username);

    // 🔹 Kiểm tra tồn tại
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    // 🔹 Lấy danh sách theo role
    List<User> findByRole(Role role);

    // 🔹 Tìm kiếm khách hàng
    @Query("""
        SELECT u FROM User u
        WHERE u.role = 'ROLE_USER' AND (
              LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
    """)
    List<User> searchCustomer(@Param("keyword") String keyword);
}
