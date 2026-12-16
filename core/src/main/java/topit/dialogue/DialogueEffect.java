package topit.dialogue;

import java.util.Objects;

public final class DialogueEffect {
    private boolean once;
    private String setFlag;
    private String giveItemId;
    private String takeItemId;
    private String startQuestId;
    private String advanceQuestId;
    private String completeQuestId;

    public DialogueEffect setFlagOnce(String flag) {
        this.once = true;
        this.setFlag = Objects.requireNonNull(flag, "flag");
        return this;
    }

    public DialogueEffect setFlag(String flag) {
        this.once = false;
        this.setFlag = flag;
        return this;
    }

    public DialogueEffect giveItem(String itemId) {
        this.giveItemId = itemId;
        return this;
    }

    public DialogueEffect takeItem(String itemId) {
        this.takeItemId = itemId;
        return this;
    }

    public DialogueEffect startQuest(String questId) {
        this.startQuestId = questId;
        return this;
    }

    public DialogueEffect advanceQuest(String questId) {
        this.advanceQuestId = questId;
        return this;
    }

    public DialogueEffect completeQuest(String questId) {
        this.completeQuestId = questId;
        return this;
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
}
