package topit.quest;

import java.util.Objects;

public final class QuestStage {
    private final String id;
    private final String description;

    public QuestStage(String id, String description) {
        this.id = Objects.requireNonNull(id, "id");
        this.description = Objects.requireNonNull(description, "description");
    }

    public String id() {
        return id;
    }

    public String description() {
        return description;
    }
}
