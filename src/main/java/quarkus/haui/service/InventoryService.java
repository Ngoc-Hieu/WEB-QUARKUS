package quarkus.haui.service;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.InventoryDto;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.repository.InventoryRepository;
import quarkus.haui.repository.MedicineRepository;

@ApplicationScoped
public class InventoryService {
    private InventoryRepository irp;
    private MedicineRepository mrp;

    public InventoryService(InventoryRepository irp, MedicineRepository mrp) {
        this.irp = irp;
        this.mrp = mrp;
    }

    public Inventory findById(Integer id) {
        return irp.findById(id);
    }

    public List<Inventory> listAll() {
        return irp.listAll();
    }

    public List<Inventory> search(String keyword) {
        return irp.searchByKeyword(keyword);
    }

    public List<Inventory> searchInventory(String keyword, Integer minQty, Integer maxQty) {
        return irp.searchInventory(keyword, minQty, maxQty);
    }

    public Inventory findByMedicineId(Integer medicineId) {
        if (medicineId == null) {
            return null;
        }
        return irp.findByMedicineId(medicineId);
    }

    @Transactional
    public void addInventory(InventoryDto inventoryDto) {
        Inventory inventory = new Inventory();

        inventory.setMedicine(mrp.findById(inventoryDto.getMedicineId()));
        inventory.setQuantity(inventoryDto.getQuantity());
        inventory.setMinThreshold(inventoryDto.getMinThreshold());
        inventory.setMaxThreshold(inventoryDto.getMaxThreshold());
        inventory.setRemark(inventoryDto.getRemark());

        irp.persistOrUpdate(inventory);
    }

    @Transactional
    public void updateInventory(Integer inventoryId, InventoryDto inventoryDto) {
        Inventory inventory = irp.findById(inventoryId);
        if (inventory == null)
            return;

        inventory.setLastUpdated(LocalDate.now());
        inventory.setMaxThreshold(inventoryDto.getMaxThreshold());
        inventory.setMinThreshold(inventoryDto.getMinThreshold());
        inventory.setQuantity(inventoryDto.getQuantity());
        inventory.setMedicine(mrp.findById(inventoryDto.getMedicineId()));
        inventory.setRemark(inventoryDto.getRemark());

        irp.persistOrUpdate(inventory);

    }

}
