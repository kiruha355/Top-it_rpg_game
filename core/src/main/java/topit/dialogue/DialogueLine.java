package topit.dialogue;

import java.util.Objects;

public record DialogueLine(String speaker, String text) {
    public DialogueLine {
        Objects.requireNonNull(speaker, "speaker");
        Objects.requireNonNull(text, "text");
    }
}
