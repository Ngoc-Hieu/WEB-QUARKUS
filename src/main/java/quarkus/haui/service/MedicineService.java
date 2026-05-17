package quarkus.haui.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

import org.jboss.resteasy.reactive.multipart.FileUpload;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.Constant;
import quarkus.haui.dto.MedicineDto;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.repository.CategoryRepository;
import quarkus.haui.repository.InventoryRepository;
import quarkus.haui.repository.MedicineRepository;

@ApplicationScoped
public class MedicineService implements Constant {
    private MedicineRepository mrp;
    private CategoryRepository crp;
    private InventoryRepository irp;

    public MedicineService(MedicineRepository mrp, CategoryRepository crp, InventoryRepository irp) {
        this.mrp = mrp;
        this.crp = crp;
        this.irp = irp;
    }

    // 1. Kiểm tra file hợp lệ
    public static boolean isValidFile(FileUpload file) {

        return file != null && file.fileName() != null && !file.fileName().trim().isEmpty();
    }

    // 2. Lưu file
    public static void saveFile(FileUpload file, String relativePath) throws IOException {
        Path dest = Paths.get(FOLDER_PATH + relativePath);

        if (dest.getParent() != null) {
            Files.createDirectories(dest.getParent());
        }
        Files.copy(file.filePath(), dest, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void deleteFile(String relativePath) {
        if (relativePath != null) {
            try {
                Path path = Paths.get(FOLDER_PATH + relativePath);
                Files.deleteIfExists(path);
            } catch (IOException e) {

                e.printStackTrace();
            }
        }
    }

    public Medicine findById(Integer id) {
        return mrp.findById(id);
    }

    public List<Medicine> listAll() {
        return mrp.listAll();
    }

    public List<Medicine> listAllWithCategory() {
        return mrp.listAllWithCategory();
    }

    public List<Medicine> searchMedicine(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAllWithCategory();
        }
        return mrp.findByKeyword(keyword);
    }

    @Transactional
    public void inactive(Integer medicineId) {
        Medicine medicine = mrp.findById(medicineId);
        if (medicine == null)
            return;
        medicine.setStatus(Boolean.FALSE);
        mrp.persistOrUpdate(medicine);
    }

    @Transactional
    public void addMedicine(MedicineDto dto, FileUpload file) throws IOException{

        Medicine medicine = new Medicine();
        medicine.setName(dto.getName());
        medicine.setCode(dto.getCode());
        medicine.setCategory(crp.findById(dto.getCategoryId()));
        medicine.setSellPrice(dto.getSellPrice());
        medicine.setExpiryDate(dto.getExpiryDate());
        medicine.setStatus(dto.getStatus() != null ? dto.getStatus() : true);
        medicine.setCreatedAt(LocalDate.now());
        medicine.setProducer(dto.getProducer());
        medicine.setForm(dto.getForm());
        // if (file != null && file.fileName() != null && !file.fileName().isEmpty()) {
        // // medicine.setImage(saveFile(file));
        // medicine.setImage(file.fileName());
        // }

        if (isValidFile(file)) {
            String fileName = java.util.UUID.randomUUID().toString() + "_" +
                    file.fileName();
            String relativePath = "medicine/" + fileName;

            saveFile(file, relativePath);

            medicine.setImage(fileName);
        }

        mrp.persistOrUpdate(medicine);

        Inventory inventory = new Inventory();
        inventory.setMedicine(medicine); // Thiết lập mối quan hệ 1-1[cite: 1]
        inventory.setQuantity(dto.getQuantity() != null ? dto.getQuantity() : 0);
        inventory.setMinThreshold(dto.getMinThreshold() != null ? dto.getMinThreshold() : 10);
        inventory.setMaxThreshold(dto.getMaxThreshold() != null ? dto.getMaxThreshold() : 1000);
        inventory.setRemark(dto.getRemark());
        inventory.setLastUpdated(LocalDate.now());

        irp.persistOrUpdate(inventory);
    }

    // @Transactional
    // public void addMedicine(MedicineDto dto, FileUpload file) throws IOException
    // {
    // Medicine entity = new Medicine();
    // entity.setCode(dto.getCode());
    // entity.setName(dto.getName());

    // entity.setCategory(crp.findById(dto.getCategoryId()));

    // entity.setForm(dto.getForm());
    // entity.setProducer(dto.getProducer());
    // entity.setSellPrice(dto.getSellPrice());
    // entity.setExpiryDate(dto.getExpiryDate());
    // entity.setStatus(dto.getStatus());
    // entity.setCreatedAt(LocalDate.now());
    // if (isValidFile(file)) {
    // String fileName = java.util.UUID.randomUUID().toString() + "_" +
    // file.fileName();
    // String relativePath = "medicine/" + fileName;

    // saveFile(file, relativePath);

    // entity.setImage(fileName);
    // }
    // mrp.persistOrUpdate(entity);
    // }

    // @Transactional
    // public void addMedicine(MedicineDto dto, FileUpload file) throws IOException
    // {

    // Medicine medicine = new Medicine();
    // medicine.setName(dto.getName());
    // medicine.setCode(dto.getCode());
    // medicine.setCategory(crp.findById(dto.getCategoryId()));
    // medicine.setSellPrice(dto.getSellPrice());
    // medicine.setExpiryDate(dto.getExpiryDate());
    // medicine.setProducer(dto.getProducer());
    // medicine.setStatus(dto.getStatus() != null ? dto.getStatus() : true);
    // medicine.setCreatedAt(LocalDate.now());

    // if (isValidFile(file)) {
    // String fileName = java.util.UUID.randomUUID().toString() + "_" +
    // file.fileName();
    // String relativePath = "medicine/" + fileName;

    // saveFile(file, relativePath);

    // medicine.setImage(fileName);
    // }

    // mrp.persistOrUpdate(medicine);

    // }

    @Transactional
    public void updateMedicine(Integer medicineId, MedicineDto dto, FileUpload file) throws IOException {
        Medicine entity = mrp.findById(medicineId);
        if (entity == null)
            return;

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setCategory(crp.findById(dto.getCategoryId()));
        entity.setForm(dto.getForm());
        entity.setProducer(dto.getProducer());
        entity.setSellPrice(dto.getSellPrice());
        entity.setExpiryDate(dto.getExpiryDate());
        entity.setStatus(dto.getStatus());

        if (isValidFile(file)) {

            if (entity.getImage() != null) {
                deleteFile("medicine/" + entity.getImage());
            }

            String fileName = java.util.UUID.randomUUID().toString() + "_" + file.fileName();
            String relativePath = "medicine/" + fileName;
            saveFile(file, relativePath);
            entity.setImage(fileName);
        }

        mrp.persistOrUpdate(entity);
    }

}
