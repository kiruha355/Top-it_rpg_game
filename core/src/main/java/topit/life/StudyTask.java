package topit.life;

import java.util.Objects;
import topit.arcade.MiniGameKind;

public record StudyTask(String title, MiniGameKind game) {
    public StudyTask {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(game, "game");
    }
}
