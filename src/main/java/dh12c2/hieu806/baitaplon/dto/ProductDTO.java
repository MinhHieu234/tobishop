package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.Product;

public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private int stock;
    private String imageUrl;
    private String color;
    private String size;
    private String categoryName;
    private Long categoryId;

    // ===== Constructors =====
    public ProductDTO() {}

    public ProductDTO(Long id, String name, String description, Double price,
                      int stock, String imageUrl, String color, String size,
                      String categoryName, Long categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.color = color;
        this.size = size;
        this.categoryName = categoryName;
        this.categoryId = categoryId;
    }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    // ===== Convert Entity -> DTO =====
    public static ProductDTO fromEntity(Product p) {
        if (p == null) return null;

        return new ProductDTO(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getStock(),
                p.getImageUrl(),
                p.getColor(),
                p.getSize(),
                (p.getCategory() != null ? p.getCategory().getName() : null),
                (p.getCategory() != null ? p.getCategory().getId() : null)
        );
    }
}
