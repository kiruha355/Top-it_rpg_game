package topit.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class QuestLog {
    private final Map<String, Quest> quests = new LinkedHashMap<>();

    public void register(Quest quest) {
        Objects.requireNonNull(quest, "quest");
        if (quests.containsKey(quest.id())) {
            throw new IllegalArgumentException("Duplicate quest id: " + quest.id());
        }
        quests.put(quest.id(), quest);
    }

    public Quest get(String questId) {
        return quests.get(questId);
    }

    public QuestStatus statusOf(String questId) {
        Quest quest = quests.get(questId);
        return quest == null ? QuestStatus.NOT_STARTED : quest.status();
    }

    public boolean startQuest(String questId) {
        Quest quest = quests.get(questId);
        if (quest == null || quest.status() != QuestStatus.NOT_STARTED) {
            return false;
        }
        quest.start();
        return true;
    }

    public boolean advanceQuest(String questId) {
        Quest quest = quests.get(questId);
        return quest != null && quest.advance();
    }

    public boolean advanceToStage(String questId, String stageId) {
        Quest quest = quests.get(questId);
        return quest != null && quest.advanceToStage(stageId);
    }

    public boolean completeQuest(String questId) {
        Quest quest = quests.get(questId);
        if (quest == null || quest.status() == QuestStatus.COMPLETED) {
            return false;
        }
        quest.complete();
        return true;
    }

    public List<Quest> activeQuests() {
        List<Quest> result = new ArrayList<>();
        for (Quest quest : quests.values()) {
            if (quest.status() == QuestStatus.IN_PROGRESS) {
                result.add(quest);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Quest> completedQuests() {
        List<Quest> result = new ArrayList<>();
        for (Quest quest : quests.values()) {
            if (quest.status() == QuestStatus.COMPLETED) {
                result.add(quest);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Quest> allQuests() {
        return Collections.unmodifiableList(new ArrayList<>(quests.values()));
    }
}
