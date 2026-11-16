package topit.inventory;

import java.util.Objects;

public final class Item {
    private final String id;
    private final String name;
    private final String description;
    private final boolean stackable;

    public Item(String id, String name, String description, boolean stackable) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.stackable = stackable;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public boolean isStackable() {
        return stackable;
    }
}
