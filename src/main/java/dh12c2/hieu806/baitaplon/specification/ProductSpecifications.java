package dh12c2.hieu806.baitaplon.specification;

import dh12c2.hieu806.baitaplon.entity.Category;
import dh12c2.hieu806.baitaplon.entity.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {

    public static Specification<Product> hasName(String name) {
        return (root, query, cb) ->
                (name == null || name.isBlank()) ? cb.conjunction() :
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Product> hasCategory(Category category) {
        return (root, query, cb) ->
                (category == null) ? cb.conjunction() :
                        cb.equal(root.get("category"), category);
    }

    public static Specification<Product> hasColor(String color) {
        return (root, query, cb) ->
                (color == null || color.isBlank()) ? cb.conjunction() :
                        cb.equal(root.get("color"), color);
    }

    public static Specification<Product> hasSize(String size) {
        return (root, query, cb) ->
                (size == null || size.isBlank()) ? cb.conjunction() :
                        cb.equal(root.get("size"), size);
    }

    public static Specification<Product> priceGreaterThanOrEqual(Double minPrice) {
        return (root, query, cb) ->
                (minPrice == null) ? cb.conjunction() :
                        cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Product> priceLessThanOrEqual(Double maxPrice) {
        return (root, query, cb) ->
                (maxPrice == null) ? cb.conjunction() :
                        cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}
