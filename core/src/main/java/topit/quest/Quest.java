package topit.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Quest {
    private final String id;
    private final String title;
    private final List<QuestStage> stages;
    private QuestStatus status = QuestStatus.NOT_STARTED;
    private int currentStageIndex;

    public Quest(String id, String title, List<QuestStage> stages) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        Objects.requireNonNull(stages, "stages");
        if (stages.isEmpty()) {
            throw new IllegalArgumentException("Quest must have at least one stage");
        }
        this.stages = Collections.unmodifiableList(new ArrayList<>(stages));
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public List<QuestStage> stages() {
        return stages;
    }

    public QuestStatus status() {
        return status;
    }

    public int currentStageIndex() {
        return currentStageIndex;
    }

    public QuestStage currentStage() {
        if (status != QuestStatus.IN_PROGRESS) {
            return null;
        }
        return stages.get(currentStageIndex);
    }

    public void start() {
        if (status == QuestStatus.NOT_STARTED) {
            status = QuestStatus.IN_PROGRESS;
            currentStageIndex = 0;
        }
    }

    public boolean advance() {
        if (status != QuestStatus.IN_PROGRESS) {
            return false;
        }
        if (currentStageIndex + 1 < stages.size()) {
            currentStageIndex++;
            return true;
        }
        status = QuestStatus.COMPLETED;
        return true;
    }

    public boolean advanceToStage(String stageId) {
        Objects.requireNonNull(stageId, "stageId");
        if (status == QuestStatus.COMPLETED) {
            return false;
        }
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i).id().equals(stageId)) {
                status = QuestStatus.IN_PROGRESS;
                currentStageIndex = i;
                return true;
            }
        }
        return false;
    }

    public void complete() {
        status = QuestStatus.COMPLETED;
        currentStageIndex = stages.size() - 1;
    }
}
