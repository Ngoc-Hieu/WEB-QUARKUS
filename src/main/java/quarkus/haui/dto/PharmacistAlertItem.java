package quarkus.haui.dto;

import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;


public class PharmacistAlertItem {
    private final Medicine medicine;
    private final Inventory inventory;
    private final long daysLeft;
    private final long daysExpired;

    public PharmacistAlertItem(
            Medicine medicine,
            Inventory inventory,
            long daysLeft,
            long daysExpired) {
        this.medicine = medicine;
        this.inventory = inventory;
        this.daysLeft = daysLeft;
        this.daysExpired = daysExpired;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public long getDaysLeft() {
        return daysLeft;
    }

    public long getDaysExpired() {
        return daysExpired;
    }
}