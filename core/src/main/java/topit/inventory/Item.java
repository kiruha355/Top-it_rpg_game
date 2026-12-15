package topit.inventory;

import java.util.Objects;

public record Item(String id, String name, boolean isStackable) {
    public Item {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
    }
}
