package quarkus.haui.dto;

import org.jboss.resteasy.reactive.RestForm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryDto {
    
    private String categoryId;

    @RestForm("name")
    @NotBlank(message = "Tên danh mục không được để trống!")
    @Size(min = 3, max = 100, message = "Tên danh mục phải từ 3 đến 100 ký tự!")
    private String name;

    @RestForm("description")
    private String description;

    @RestForm("active")
    private boolean active;

    public CategoryDto(
            @NotBlank(message = "Mã danh mục không được để trống!") @Size(max = 20, message = "Mã danh mục không được dài quá 20 ký tự!") String categoryId,
            @NotBlank(message = "Tên danh mục không được để trống!") @Size(min = 3, max = 100, message = "Tên danh mục phải từ 3 đến 100 ký tự!") String name,
            String description, boolean active) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public CategoryDto() {
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

}
