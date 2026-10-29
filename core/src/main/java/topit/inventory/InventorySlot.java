package topit.inventory;

import java.util.Objects;

public final class InventorySlot {
    private final Item item;
    private int quantity;

    public InventorySlot(Item item, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.item = Objects.requireNonNull(item, "item");
        this.quantity = quantity;
    }

    public Item item() {
        return item;
    }

    public int quantity() {
        return quantity;
    }

    public void add(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        quantity += amount;
    }

    public void remove(int amount) {
        if (amount <= 0 || amount > quantity) {
            throw new IllegalArgumentException("Invalid removal amount");
        }
        quantity -= amount;
    }
}
