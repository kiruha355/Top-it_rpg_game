package topit.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {
    private final Item coffee = new Item("coffee", "Кофе", "Бодрящий раф", true);
    private final Item pass = new Item("pass", "Пропуск", "Студенческий билет", false);

    @Test
    void stacksStackableItemsIntoSingleSlot() {
        Inventory inventory = new Inventory(2);

        assertTrue(inventory.addItem(coffee, 2));
        assertTrue(inventory.addItem(coffee, 3));
        assertEquals(1, inventory.slots().size());
        assertEquals(5, inventory.countOf("coffee"));
        assertTrue(inventory.hasItem("coffee", 5));
    }

    @Test
    void splitsNonStackableItemsAndRespectsSlotCapacity() {
        Inventory inventory = new Inventory(2);

        assertTrue(inventory.addItem(pass, 2));
        assertEquals(2, inventory.slots().size());
        assertFalse(inventory.addItem(coffee, 1));
    }

    @Test
    void removesItemsAcrossSlotsAndRejectsMissingQuantity() {
        Inventory inventory = new Inventory();
        inventory.addItem(pass, 2);
        inventory.addItem(coffee, 3);

        assertFalse(inventory.removeItem("pass", 3));
        assertEquals(2, inventory.countOf("pass"));

        assertTrue(inventory.removeItem("pass", 2));
        assertFalse(inventory.hasItem("pass"));

        assertTrue(inventory.removeItem("coffee", 2));
        assertEquals(1, inventory.countOf("coffee"));
    }
}
