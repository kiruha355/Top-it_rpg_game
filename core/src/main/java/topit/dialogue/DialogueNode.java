package topit.dialogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DialogueNode {
    private final String id;
    private final List<DialogueLine> lines;
    private final List<DialogueChoice> choices;
    private final String nextNodeId;
    private final List<DialogueEffect> onCompleteEffects;

    private DialogueNode(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id");
        if (builder.lines.isEmpty()) {
            throw new IllegalArgumentException("DialogueNode must have at least one line");
        }
        this.lines = Collections.unmodifiableList(new ArrayList<>(builder.lines));
        this.choices = Collections.unmodifiableList(new ArrayList<>(builder.choices));
        this.nextNodeId = builder.nextNodeId;
        this.onCompleteEffects = Collections.unmodifiableList(new ArrayList<>(builder.onCompleteEffects));
    }

    public String id() {
        return id;
    }

    public List<DialogueLine> lines() {
        return lines;
    }

    public List<DialogueChoice> choices() {
        return choices;
    }

    public String nextNodeId() {
        return nextNodeId;
    }

    public void applyOnComplete(DialogueContext context) {
        for (DialogueEffect effect : onCompleteEffects) {
            effect.apply(context);
        }
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private final List<DialogueLine> lines = new ArrayList<>();
        private final List<DialogueChoice> choices = new ArrayList<>();
        private String nextNodeId;
        private final List<DialogueEffect> onCompleteEffects = new ArrayList<>();

        private Builder(String id) {
            this.id = id;
        }

        public Builder addLine(String speaker, String text) {
            lines.add(new DialogueLine(speaker, text));
            return this;
        }

        public Builder addChoice(DialogueChoice choice) {
            choices.add(Objects.requireNonNull(choice, "choice"));
            return this;
        }

        public Builder nextNode(String nextNodeId) {
            this.nextNodeId = nextNodeId;
            return this;
        }

        public Builder addEffect(DialogueEffect effect) {
            onCompleteEffects.add(Objects.requireNonNull(effect, "effect"));
            return this;
        }

        public DialogueNode build() {
            return new DialogueNode(this);
        }
    }
}
