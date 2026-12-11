package topit.game;

import topit.config.GameConfig;
import topit.dialogue.Dialogue;
import topit.dialogue.DialogueChoice;
import topit.dialogue.DialogueEffect;
import topit.dialogue.DialogueNode;
import topit.arcade.MiniGameKind;
import topit.inventory.Item;
import topit.life.StudyTask;
import topit.life.StudentLife;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.world.Npc;
import topit.world.World;

import java.util.List;

public final class StorySetup {
    private static final String QUEST_INTRO_ID = "intro_campus";
    private static final String ITEM_PASS_ID = "student_pass";
    private static final String FLAG_INTRO_TALKED = "intro_talked";

    private StorySetup() {
    }

    public static List<StudyTask> createCurriculum() {
        return List.of(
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

    public static GameSession createSession(World courtyard, World hall, World cofix) {
        return createSession(courtyard, hall, cofix, null);
    }

    public static GameSession createSession(World courtyard, World hall, World cofix, StudentLife firstDayLife) {
        GameSession session = new GameSession(courtyard);

        Item studentPass = new Item(
            ITEM_PASS_ID,
            "Студенческий билет",
            "Пропуск в главный учебный корпус МАИ.",
            false
        );
        session.registerItem(studentPass);
        session.inventory().addItem(studentPass, 1);

        if (firstDayLife == null) registerStudy(session);
        else session.startFirstDay(firstDayLife, hall);

        session.addNpc(courtyard, new Npc("guide", "Студентка", GameConfig.GUIDE_X, GameConfig.GUIDE_Y,
            "Привет!", "courtyard_guide", GameConfig.GUIDE_SPRITE_PATH));
        session.addNpc(hall, new Npc("guard", "Охранник", GameConfig.HALL_GUARD_X, GameConfig.HALL_GUARD_Y,
            "Студенческий?", "hall_guard", GameConfig.GUARD_SPRITE_PATH));
        addLecturers(session, hall, cofix);
        return session;
    }

    private static void registerStudy(GameSession session) {
        Quest intro = new Quest(QUEST_INTRO_ID, "Знакомство с кампусом", List.of(
            new QuestStage("talk_guide", "Поговорите со студенткой у ГУКа."),
            new QuestStage("explore_yard", "Найдите автомат у синего сердца в ГУКе.")
        ));
        session.questLog().register(intro);
        session.startQuest(QUEST_INTRO_ID);
        session.registerDialogue(guideDialogue());
        session.registerDialogue(guardDialogue());
    }

    private static Dialogue guardDialogue() {
        return Dialogue.builder("hall_guard")
            .addNode(DialogueNode.builder("start")
                .addLine("Охранник", "Здравствуй! Студенческий с собой?")
                .addLine("Охранник", "Вижу, всё в порядке. Проходи!")
                .addChoice(DialogueChoice.builder("Где сдавать задания?")
                    .nextNode("details")
                    .addEffect(DialogueEffect.builder()
                        .setFlagOnce(FLAG_INTRO_TALKED)
                        .advanceQuest(QUEST_INTRO_ID)
                        .build())
                    .build())
                .addChoice(DialogueChoice.builder("Пока осмотрюсь").build())
                .build())
            .addNode(DialogueNode.builder("details")
                .addLine("Охранник", "Открой рюкзак клавишей I. Там список заданий на сегодня.")
                .addLine("Охранник", "Поднимись по красным ступеням и поверни направо. У автомата нажми E и выбери игру с пометкой «задание».")
                .build())
            .build();
    }

    private static void addLecturers(GameSession session, World hall, World cofix) {
        addLecturer(session, hall, "professor", "Профессор", 776, 816, GameConfig.PROFESSOR_SPRITE_PATH,
            "На консультацию?",
            "Коллеги сейчас в Cofix. Пройди через парковку к зебре. За переходом обойди дом № 7 справа, там вход.",
            "А если пришёл сдавать работу, автомат у синего сердца. Выбирай игру с пометкой «задание».");
        addLecturer(session, cofix, "scarf_lecturer", "Преподавательница", 244, 268, GameConfig.SCARF_LECTURER_SPRITE_PATH,
            "Присаживайся!",
            "Место у окна свободно. Только чашку подвинь, я уже дважды чуть не залила конспект.",
            "Переживаешь за контрольную? Если сегодня не успеешь, она останется в рюкзаке на завтра.");
        addLecturer(session, cofix, "lecturer", "Преподаватель", 554, 252, GameConfig.LECTURER_SPRITE_PATH,
            "Как успехи?",
            "Пока жду кофе, могу подсказать по лабораторной. Ты уже открыл рюкзак? Нажми I и посмотри, что задали.",
            "За сданную работу получишь 100 рублей. За три неудачные попытки в одном задании потеряешь полсердца.");
    }

    private static void addLecturer(GameSession session, World world, String id, String speaker,
                                    int x, int y, String sprite, String greeting, String first, String second) {
        session.addNpc(world, new Npc(id, speaker, x, y, greeting, id, sprite));
        if (session.firstDay() != null) return;
        Dialogue dialogue = Dialogue.builder(id)
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, first)
                .addLine(speaker, second)
                .build())
            .build();
        session.registerDialogue(dialogue);
    }

    private static Dialogue guideDialogue() {
        String speaker = "Студентка";
        return Dialogue.builder("courtyard_guide")
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, "Привет! Вход в ГУК прямо за нами. Поднимись к синим дверям и нажми E.")
                .addLine(speaker, "За турникетами поднимись по красным ступеням. Справа увидишь синее сердце. У автомата рядом с ним нажми E.")
                .addLine(speaker, "Список заданий на сегодня лежит в рюкзаке. Нажми I, чтобы его открыть.")
                .addEffect(DialogueEffect.builder()
                    .setFlagOnce(FLAG_INTRO_TALKED)
                    .advanceQuest(QUEST_INTRO_ID)
                    .build())
                .build())
            .build();
    }
}
