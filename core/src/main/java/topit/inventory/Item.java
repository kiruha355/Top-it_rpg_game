package topit.inventory;

import java.util.Objects;

public record Item(String id, String name, String description, boolean isStackable) {
    public Item {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
    }
}
