package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.Customer;
import dh12c2.hieu806.baitaplon.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public List<Customer> getAll() {
        return repo.findAll();
    }

    public Customer getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public Customer save(Customer c) {
        if (c.getEmail() == null || c.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (repo.existsByEmailIgnoreCase(c.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        return repo.save(c);
    }

    public Customer update(Long id, Customer c) {
        Customer existing = getById(id);
        if (existing == null) throw new IllegalArgumentException("Customer not found");

        existing.setFullName(c.getFullName());
        existing.setPhone(c.getPhone());
        existing.setAddress(c.getAddress());
        // Email giữ nguyên, tránh trùng

        return repo.save(existing);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<Customer> searchByName(String keyword) {
        return repo.findByFullNameContainingIgnoreCase(keyword);
    }
}
