package dh12c2.hieu806.baitaplon.repository;

import dh12c2.hieu806.baitaplon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
