package topit.dialogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DialogueNode {
    private final String id;
    private final List<DialogueLine> lines = new ArrayList<>();
    private final List<DialogueChoice> choices = new ArrayList<>();
    private final List<DialogueEffect> onCompleteEffects = new ArrayList<>();

    public DialogueNode(String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public DialogueNode line(String speaker, String text) {
        lines.add(new DialogueLine(speaker, text));
        return this;
    }

    public DialogueNode choice(DialogueChoice choice) {
        choices.add(Objects.requireNonNull(choice, "choice"));
        return this;
    }

    public DialogueNode effect(DialogueEffect effect) {
        onCompleteEffects.add(Objects.requireNonNull(effect, "effect"));
        return this;
    }

    public String id() {
        return id;
    }

    public List<DialogueLine> lines() {
        return Collections.unmodifiableList(lines);
    }

    public List<DialogueChoice> choices() {
        return Collections.unmodifiableList(choices);
    }

    public void applyOnComplete(DialogueContext context) {
        for (DialogueEffect effect : onCompleteEffects) {
            effect.apply(context);
        }
    }
}
