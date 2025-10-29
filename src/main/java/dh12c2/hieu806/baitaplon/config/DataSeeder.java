package dh12c2.hieu806.baitaplon.config;

import dh12c2.hieu806.baitaplon.entity.Role;
import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // kiểm tra xem đã có user admin chưa
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456")); // mật khẩu mặc định
                admin.setEmail("admin@example.com");
                admin.setFullName("Administrator");
                admin.setRole(Role.ROLE_ADMIN); // ✅ set enum
                admin.setAvatarUrl(null);

                userRepository.save(admin);
                System.out.println("✅ Tạo tài khoản admin mặc định: admin / 123456");
            }
        };
    }
}
