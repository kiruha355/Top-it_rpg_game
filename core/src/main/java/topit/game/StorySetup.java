package topit.game;

import topit.config.GameConfig;
import topit.dialogue.Dialogue;
import topit.dialogue.DialogueEffect;
import topit.dialogue.DialogueNode;
import topit.arcade.MiniGameKind;
import topit.inventory.Item;
import topit.life.StudyTask;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.world.Npc;
import topit.world.World;

import java.util.Arrays;
import java.util.List;

public final class StorySetup {
    private static final String QUEST_INTRO_ID = "intro_campus";
    private static final String ITEM_PASS_ID = "student_pass";
    private static final String FLAG_INTRO_TALKED = "intro_talked";

    private StorySetup() {
    }

    public static List<StudyTask> createCurriculum() {
        return Arrays.asList(
            new StudyTask("Лабораторная работа №1", MiniGameKind.SNAKE),
            new StudyTask("Контрольная работа №1", MiniGameKind.BLOCKS),
            new StudyTask("Зачёт №1", MiniGameKind.PLATFORM),
            new StudyTask("Лабораторная работа №2", MiniGameKind.RHYTHM),
            new StudyTask("Контрольная работа №2", MiniGameKind.CHAMBER),
            new StudyTask("Зачёт №2", MiniGameKind.SNAKE),
            new StudyTask("Лабораторная работа №3", MiniGameKind.BLOCKS),
            new StudyTask("Контрольная работа №3", MiniGameKind.PLATFORM),
            new StudyTask("Зачёт №3", MiniGameKind.RHYTHM)
        );
    }

    public static GameSession createSession(World courtyard, World hall) {
        GameSession session = new GameSession(courtyard);

        Item studentPass = new Item(
            ITEM_PASS_ID,
            "Студенческий билет",
            "Пропуск в главный учебный корпус МАИ.",
            false
        );
        session.registerItem(studentPass);
        session.inventory().addItem(studentPass, 1);

        Quest introQuest = new Quest(
            QUEST_INTRO_ID,
            "Знакомство с кампусом",
            Arrays.asList(
                new QuestStage("talk_guide", "Поговорите со студенткой у ГУКа."),
                new QuestStage("explore_yard", "Войдите в ГУК и найдите автомат справа.")
            )
        );
        session.questLog().register(introQuest);
        session.questLog().startQuest(QUEST_INTRO_ID);
        addGuide(session, courtyard);

        return session;
    }

    private static void addGuide(GameSession session, World courtyard) {
        String speaker = "Студентка";
        Dialogue directions = Dialogue.builder("courtyard_guide")
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, "Привет! Вход в ГУК прямо за нами. Поднимись к синим дверям и нажми E.")
                .addLine(speaker, "В холле поверни направо. У автомата нажми E и выбери игру с пометкой «задание».")
                .addLine(speaker, "Список заданий на сегодня лежит в рюкзаке. Нажми I, чтобы его открыть.")
                .addEffect(DialogueEffect.builder()
                    .setFlagOnce(FLAG_INTRO_TALKED)
                    .advanceQuest(QUEST_INTRO_ID)
                    .build())
                .build())
            .build();
        session.registerDialogue(directions);
        session.addNpc(courtyard, new Npc("guide", speaker, GameConfig.GUIDE_X, GameConfig.GUIDE_Y,
            "Привет!", directions.id(), GameConfig.GUIDE_SPRITE_PATH));
    }
}
