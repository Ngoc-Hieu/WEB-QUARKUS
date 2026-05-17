package quarkus.haui.dto;

import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;

public class PharmacistMedicineItem {
    private final Medicine medicine;
    private final Inventory inventory;
    private final boolean expired;
    private final boolean expiring;
    private final boolean lowStock;

    public PharmacistMedicineItem(
            Medicine medicine,
            Inventory inventory,
            boolean expired,
            boolean expiring,
            boolean lowStock) {
        this.medicine = medicine;
        this.inventory = inventory;
        this.expired = expired;
        this.expiring = expiring;
        this.lowStock = lowStock;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public boolean isExpired() {
        return expired;
    }

    public boolean getIsExpired() {
        return expired;
    }

    public boolean isExpiring() {
        return expiring;
    }

    public boolean getIsExpiring() {
        return expiring;
    }

    public boolean isLowStock() {
        return lowStock;
    }

    public boolean getIsLowStock() {
        return lowStock;
    }
}