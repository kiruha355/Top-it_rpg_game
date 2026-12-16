package topit.dialogue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DialogueChoice {
    private final String label;
    private final String nextNodeId;
    private String requiredFlag;
    private String requiredItemId;
    private final List<DialogueEffect> effects = new ArrayList<>();

    public DialogueChoice(String label) {
        this(label, null);
    }

    public DialogueChoice(String label, String nextNodeId) {
        this.label = Objects.requireNonNull(label, "label");
        this.nextNodeId = nextNodeId;
    }

    public DialogueChoice requireFlag(String flag) {
        this.requiredFlag = flag;
        return this;
    }

    public DialogueChoice requireItem(String itemId) {
        this.requiredItemId = itemId;
        return this;
    }

    public DialogueChoice effect(DialogueEffect effect) {
        this.effects.add(Objects.requireNonNull(effect, "effect"));
        return this;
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
}
