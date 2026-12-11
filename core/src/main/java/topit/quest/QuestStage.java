package topit.quest;

import java.util.Objects;

public record QuestStage(String id, String description) {
    public QuestStage {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(description, "description");
    }
}
