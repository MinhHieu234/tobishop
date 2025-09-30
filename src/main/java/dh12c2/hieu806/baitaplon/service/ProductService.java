package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.entity.Product;
import dh12c2.hieu806.baitaplon.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    // Lấy tất cả sản phẩm
    public List<Product> getAll() {
        return repo.findAll();
    }

    // Lấy chi tiết 1 sản phẩm
    public Product getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    // Thêm hoặc cập nhật sản phẩm (chung)
    public Product save(Product p) {
        return repo.save(p);
    }

    // Thêm mới (riêng)
    public Product add(Product p) {
        if (p.getId() != null) {
            throw new RuntimeException("Không được truyền ID khi thêm mới sản phẩm");
        }
        return repo.save(p);
    }

    // Cập nhật (riêng)
    public Product update(Long id, Product p) {
        Product existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        existing.setName(p.getName());
        existing.setDescription(p.getDescription());
        existing.setPrice(p.getPrice());
        existing.setImageUrl(p.getImageUrl());
        existing.setColor(p.getColor());
        existing.setSize(p.getSize());
        existing.setStock(p.getStock());

        return repo.save(existing);
    }

    // Xóa sản phẩm
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Product not found with id " + id);
        }
        repo.deleteById(id);
    }
}
