package quarkus.haui.model.master_data;

import java.time.LocalDate;

import org.hibernate.annotations.GenericGenerator;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "DRUG_CATEGORIES")
public class DrugCategory extends PanacheEntityBase {
    @Id
    // @GeneratedValue(generator = "uuid2")
    // @GenericGenerator(name = "uuid2", strategy = "uuid2") 
    @Column(name = "category_id")
    private String categoryId;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description" , nullable = false)
    private String description;

    @Column(name = "active", nullable = true)
    private String active = "1";

    public DrugCategory() {
    }

    public DrugCategory(String categoryId, String name, String description, String active) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.active = active;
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

    public String getActive() {
        return active;
    }

    public void setActive(String active) {
        this.active = active;
    }
}
