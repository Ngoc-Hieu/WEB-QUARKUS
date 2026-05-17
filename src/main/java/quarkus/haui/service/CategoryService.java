package quarkus.haui.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.CategoryDto;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.model.master_data.DrugCategory;
import quarkus.haui.repository.CategoryRepository;

@ApplicationScoped
public class CategoryService {
    
    
    private final CategoryRepository crp;

    public CategoryService(CategoryRepository crp) {
        this.crp = crp;
    }

    public List<DrugCategory> listAll() {
        return crp.listAll();
    }
    public List<DrugCategory> findByStatusTrue(){
        return crp.findByStatusTrue();
    }

    public List<DrugCategory> searchCategory(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }
        return crp.findByKeyword(keyword);
    }


    public String generateNewCategoryId() {
      
        DrugCategory lastCategory = crp.find("ORDER BY categoryId DESC").firstResult();

       
        if (lastCategory == null || lastCategory.getCategoryId() == null) {
            return "CAT01";
        }

        String lastId = lastCategory.getCategoryId(); // Ví dụ: "CAT05"
        try {
            
            int number = Integer.parseInt(lastId.substring(3)) + 1;

            
            return String.format("CAT%02d", number);
        } catch (Exception e) {
           
            return "CAT" + (System.currentTimeMillis() % 100);
        }
    }



    @Transactional 
    public void addCategory(CategoryDto dto){
        DrugCategory category = new DrugCategory();
        
        category.setCategoryId(generateNewCategoryId());
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setActive(dto.isActive() ? "1" : "0");

        crp.persistOrUpdate(category);
    }

    @Transactional
    public void updateCategory(String categoryId, CategoryDto dto){
        DrugCategory category = crp.findById(categoryId);
        if(category == null) return ;

        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setActive(dto.isActive() ? "1" : "0");

        crp.persistOrUpdate(category);
    }

    @Transactional
    public void inactive(String categoryId) {
        DrugCategory category = crp.findById(categoryId);
        if(category == null) return;

        category.setActive("0");
        crp.persistOrUpdate(category); 
    }

    public DrugCategory findById(String categoryId) {
        return crp.findById(categoryId);
    }
}
