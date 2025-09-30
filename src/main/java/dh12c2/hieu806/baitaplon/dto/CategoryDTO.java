package dh12c2.hieu806.baitaplon.dto;

import dh12c2.hieu806.baitaplon.entity.Category;

public class CategoryDTO {
    private Long id;
    private String name;
    private String description;

    public CategoryDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Convert Entity -> DTO
    public static CategoryDTO fromEntity(Category c) {
        return new CategoryDTO(c.getId(), c.getName(), c.getDescription());
    }
}
