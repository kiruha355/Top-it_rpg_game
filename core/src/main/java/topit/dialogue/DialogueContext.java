package topit.dialogue;

public interface DialogueContext {
    boolean hasFlag(String flag);

    void setFlag(String flag);

    boolean hasItem(String itemId);

    void giveItem(String itemId);

    void takeItem(String itemId);

    void startQuest(String questId);

    void advanceQuest(String questId);

    void completeQuest(String questId);
}
