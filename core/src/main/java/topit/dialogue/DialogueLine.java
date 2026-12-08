package topit.dialogue;

import java.util.Objects;

public final class DialogueLine {
    private final String speaker;
    private final String text;

    public DialogueLine(String speaker, String text) {
        this.speaker = Objects.requireNonNull(speaker, "speaker");
        this.text = Objects.requireNonNull(text, "text");
    }

    public String speaker() {
        return speaker;
    }

    public String text() {
        return text;
    }
}
