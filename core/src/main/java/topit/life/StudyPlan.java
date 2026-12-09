package topit.life;

import static topit.config.GameConfig.TASKS_PER_DAY;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import topit.arcade.MiniGameKind;

public final class StudyPlan {
    private final List<StudyTask> curriculum;
    private final List<StudyTask> active = new ArrayList<>();
    private final List<Integer> completed = new ArrayList<>();
    private int released;

    public StudyPlan(List<StudyTask> curriculum) {
        this.curriculum = List.copyOf(curriculum);
    }

    public void releaseNextDay() {
        int limit = Math.min(curriculum.size(), released + TASKS_PER_DAY);
        active.addAll(curriculum.subList(released, limit));
        released = limit;
    }

    int[] completedIds() {
        return completed.stream().mapToInt(Integer::intValue).toArray();
    }

    void restore(int day, int[] ids) {
        while (upcomingCount() > 0 && released < (long) day * TASKS_PER_DAY) releaseNextDay();
        for (int id : ids) {
            if (id >= 0 && id < released) complete(curriculum.get(id));
        }
    }

    public List<StudyTask> activeTasks() {
        return Collections.unmodifiableList(active);
    }

    public StudyTask activeTaskFor(MiniGameKind game) {
        for (StudyTask task : active) {
            if (task.game() == game) {
                return task;
            }
        }
        return null;
    }

    public void complete(StudyTask task) {
        if (active.remove(task)) {
            completed.add(curriculum.indexOf(task));
        }
    }

    public int completedCount() {
        return completed.size();
    }

    public int upcomingCount() {
        return curriculum.size() - released;
    }

    public boolean allDone() {
        return active.isEmpty() && upcomingCount() == 0;
    }
}
