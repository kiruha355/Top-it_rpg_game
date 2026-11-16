package topit.quest;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestLogTest {
    @Test
    void tracksQuestLifecycleAcrossStages() {
        QuestLog log = new QuestLog();
        Quest quest = new Quest(
            "delivery",
            "Доставка",
            Arrays.asList(
                new QuestStage("buy", "Купить кофе"),
                new QuestStage("deliver", "Отнести кофе")
            )
        );
        log.register(quest);

        assertEquals(QuestStatus.NOT_STARTED, log.statusOf("delivery"));
        assertTrue(log.startQuest("delivery"));
        assertFalse(log.startQuest("delivery"));
        assertEquals(QuestStatus.IN_PROGRESS, log.statusOf("delivery"));
        assertEquals("buy", quest.currentStage().id());

        assertTrue(log.advanceQuest("delivery"));
        assertEquals("deliver", quest.currentStage().id());

        assertTrue(log.advanceQuest("delivery"));
        assertEquals(QuestStatus.COMPLETED, log.statusOf("delivery"));
        assertNull(quest.currentStage());
        assertEquals(1, log.completedQuests().size());
        assertTrue(log.activeQuests().isEmpty());
    }

    @Test
    void advancesDirectlyToNamedStage() {
        QuestLog log = new QuestLog();
        Quest quest = new Quest(
            "exam",
            "Зачёт",
            Arrays.asList(
                new QuestStage("s1", "Шаг 1"),
                new QuestStage("s2", "Шаг 2"),
                new QuestStage("s3", "Шаг 3")
            )
        );
        log.register(quest);

        assertTrue(log.advanceToStage("exam", "s3"));
        assertEquals(QuestStatus.IN_PROGRESS, quest.status());
        assertEquals("s3", quest.currentStage().id());
        assertFalse(log.advanceToStage("exam", "unknown"));
    }
}
