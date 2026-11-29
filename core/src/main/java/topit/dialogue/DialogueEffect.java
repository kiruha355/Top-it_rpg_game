package topit.dialogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DialogueEffect {
    private final boolean once;
    private final String setFlag;
    private final String giveItemId;
    private final String takeItemId;
    private final String startQuestId;
    private final String advanceQuestId;
    private final String completeQuestId;

    private DialogueEffect(Builder builder) {
        this.once = builder.once;
        this.setFlag = builder.setFlag;
        this.giveItemId = builder.giveItemId;
        this.takeItemId = builder.takeItemId;
        this.startQuestId = builder.startQuestId;
        this.advanceQuestId = builder.advanceQuestId;
        this.completeQuestId = builder.completeQuestId;
    }

    public void apply(DialogueContext context) {
        if (context == null || (once && context.hasFlag(setFlag))) {
            return;
        }
        if (setFlag != null) {
            context.setFlag(setFlag);
        }
        if (giveItemId != null) {
            context.giveItem(giveItemId);
        }
        if (takeItemId != null) {
            context.takeItem(takeItemId);
        }
        if (startQuestId != null) {
            context.startQuest(startQuestId);
        }
        if (advanceQuestId != null) {
            context.advanceQuest(advanceQuestId);
        }
        if (completeQuestId != null) {
            context.completeQuest(completeQuestId);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static List<DialogueEffect> emptyList() {
        return Collections.emptyList();
    }

    public static List<DialogueEffect> singleton(DialogueEffect effect) {
        List<DialogueEffect> list = new ArrayList<>(1);
        list.add(Objects.requireNonNull(effect, "effect"));
        return Collections.unmodifiableList(list);
    }

    public static final class Builder {
        private boolean once;
        private String setFlag;
        private String giveItemId;
        private String takeItemId;
        private String startQuestId;
        private String advanceQuestId;
        private String completeQuestId;

        public Builder setFlagOnce(String flag) {
            this.once = true;
            this.setFlag = Objects.requireNonNull(flag, "flag");
            return this;
        }

        public Builder setFlag(String flag) {
            this.once = false;
            this.setFlag = flag;
            return this;
        }

        public Builder giveItem(String itemId) {
            this.giveItemId = itemId;
            return this;
        }

        public Builder takeItem(String itemId) {
            this.takeItemId = itemId;
            return this;
        }

        public Builder startQuest(String questId) {
            this.startQuestId = questId;
            return this;
        }

        public Builder advanceQuest(String questId) {
            this.advanceQuestId = questId;
            return this;
        }

        public Builder completeQuest(String questId) {
            this.completeQuestId = questId;
            return this;
        }

        public DialogueEffect build() {
            return new DialogueEffect(this);
        }
    }
}
