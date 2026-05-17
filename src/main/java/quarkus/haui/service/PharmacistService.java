package quarkus.haui.service;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.repository.InventoryRepository;
import quarkus.haui.repository.MedicineRepository;


@ApplicationScoped
public class PharmacistService {

    private final InventoryRepository inventoryRepository;
    private final MedicineRepository medicineRepository;

    public PharmacistService(InventoryRepository inventoryRepository, MedicineRepository medicineRepository) {
        this.inventoryRepository = inventoryRepository;
        this.medicineRepository = medicineRepository;
    }

    
    @Transactional
    public void updateInventoryByPharmacist(Integer inventoryId, Integer quantity,
            Integer minThreshold, Integer maxThreshold, String remark) {
        Inventory inventory = inventoryRepository.findById(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("Không tìm thấy bản ghi kho với ID: " + inventoryId);
        }
        inventory.setQuantity(quantity);
        inventory.setMinThreshold(minThreshold);
        inventory.setMaxThreshold(maxThreshold);
        inventory.setRemark(remark);
        inventory.setLastUpdated(LocalDate.now());
        inventoryRepository.persistOrUpdate(inventory);
    }

   
    public List<Medicine> getExpiringMedicines(LocalDate alertDate) {
        LocalDate today = LocalDate.now();
        return medicineRepository.find(
                "expiryDate >= ?1 AND expiryDate < ?2 AND status = true",
                today, alertDate).list();
    }

    
    public List<Medicine> getExpiredMedicines(LocalDate today) {
        return medicineRepository.find(
                "expiryDate < ?1 AND status = true",
                today).list();
    }

   
    public List<Inventory> getLowStockInventory() {
        return inventoryRepository.findLowStock();
    }

    
    public long countTotalAlerts(LocalDate today, LocalDate alertDate) {
        long expired = getExpiredMedicines(today).size();
        long expiring = getExpiringMedicines(alertDate).size();
        long lowStock = getLowStockInventory().size();
        return expired + expiring + lowStock;
    }
}
