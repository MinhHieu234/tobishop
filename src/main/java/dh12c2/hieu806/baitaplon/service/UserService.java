package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.User;
import dh12c2.hieu806.baitaplon.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public List<User> getAll() {
        return repo.findAll();
    }

    public User getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User create(User u) {
        if (repo.existsByUsername(u.getUsername()))
            throw new IllegalArgumentException("Username already exists");
        if (repo.existsByEmail(u.getEmail()))
            throw new IllegalArgumentException("Email already exists");
        return repo.save(u);
    }

    public User update(Long id, User u) {
        User existing = getById(id);
        existing.setFullName(u.getFullName());
        existing.setEmail(u.getEmail());
        existing.setPhone(u.getPhone());
        existing.setAddress(u.getAddress());
        return repo.save(existing);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
