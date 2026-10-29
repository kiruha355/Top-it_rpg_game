package topit.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Inventory {
    private final int maxSlots;
    private final List<InventorySlot> slots = new ArrayList<>();

    public Inventory() {
        this(Integer.MAX_VALUE);
    }

    public Inventory(int maxSlots) {
        if (maxSlots <= 0) {
            throw new IllegalArgumentException("maxSlots must be positive");
        }
        this.maxSlots = maxSlots;
    }

    public boolean addItem(Item item, int quantity) {
        Objects.requireNonNull(item, "item");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (item.isStackable()) {
            for (InventorySlot slot : slots) {
                if (slot.item().id().equals(item.id())) {
                    slot.add(quantity);
                    return true;
                }
            }
            if (slots.size() >= maxSlots) {
                return false;
            }
            slots.add(new InventorySlot(item, quantity));
            return true;
        }
        if (slots.size() + quantity > maxSlots) {
            return false;
        }
        for (int i = 0; i < quantity; i++) {
            slots.add(new InventorySlot(item, 1));
        }
        return true;
    }

    public boolean removeItem(String itemId, int quantity) {
        Objects.requireNonNull(itemId, "itemId");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (countOf(itemId) < quantity) {
            return false;
        }
        int remaining = quantity;
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            InventorySlot slot = slots.get(i);
            if (!slot.item().id().equals(itemId)) {
                continue;
            }
            int take = Math.min(remaining, slot.quantity());
            if (take == slot.quantity()) {
                slots.remove(i);
                i--;
            } else {
                slot.remove(take);
            }
            remaining -= take;
        }
        return true;
    }

    public boolean hasItem(String itemId) {
        return countOf(itemId) > 0;
    }

    public boolean hasItem(String itemId, int minimumQuantity) {
        return minimumQuantity >= 0 && countOf(itemId) >= minimumQuantity;
    }

    public int countOf(String itemId) {
        Objects.requireNonNull(itemId, "itemId");
        int total = 0;
        for (InventorySlot slot : slots) {
            if (slot.item().id().equals(itemId)) {
                total += slot.quantity();
            }
        }
        return total;
    }

    public List<InventorySlot> slots() {
        return Collections.unmodifiableList(slots);
    }

    public boolean isEmpty() {
        return slots.isEmpty();
    }

    public void clear() {
        slots.clear();
    }
}
