package topit.life;

import java.util.Objects;
import topit.arcade.MiniGameKind;

public final class StudyTask {
    private final String title;
    private final MiniGameKind game;

    public StudyTask(String title, MiniGameKind game) {
        this.title = Objects.requireNonNull(title, "title");
        this.game = Objects.requireNonNull(game, "game");
    }

    public String title() {
        return title;
    }

    public MiniGameKind game() {
        return game;
    }
}
