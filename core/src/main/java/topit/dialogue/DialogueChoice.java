package topit.dialogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DialogueChoice {
    private final String label;
    private final String nextNodeId;
    private final String requiredFlag;
    private final String requiredItemId;
    private final List<DialogueEffect> effects;

    private DialogueChoice(Builder builder) {
        this.label = Objects.requireNonNull(builder.label, "label");
        this.nextNodeId = builder.nextNodeId;
        this.requiredFlag = builder.requiredFlag;
        this.requiredItemId = builder.requiredItemId;
        this.effects = Collections.unmodifiableList(new ArrayList<>(builder.effects));
    }

    public String label() {
        return label;
    }

    public String nextNodeId() {
        return nextNodeId;
    }

    public boolean isAvailable(DialogueContext context) {
        if (requiredFlag != null && (context == null || !context.hasFlag(requiredFlag))) {
            return false;
        }
        if (requiredItemId != null && (context == null || !context.hasItem(requiredItemId))) {
            return false;
        }
        return true;
    }

    public void applyEffects(DialogueContext context) {
        for (DialogueEffect effect : effects) {
            effect.apply(context);
        }
    }

    public static Builder builder(String label) {
        return new Builder(label);
    }

    public static final class Builder {
        private final String label;
        private String nextNodeId;
        private String requiredFlag;
        private String requiredItemId;
        private final List<DialogueEffect> effects = new ArrayList<>();

        private Builder(String label) {
            this.label = label;
        }

        public Builder nextNode(String nextNodeId) {
            this.nextNodeId = nextNodeId;
            return this;
        }

        public Builder requireFlag(String flag) {
            this.requiredFlag = flag;
            return this;
        }

        public Builder requireItem(String itemId) {
            this.requiredItemId = itemId;
            return this;
        }

        public Builder addEffect(DialogueEffect effect) {
            this.effects.add(Objects.requireNonNull(effect, "effect"));
            return this;
        }

        public DialogueChoice build() {
            return new DialogueChoice(this);
        }
    }
}
