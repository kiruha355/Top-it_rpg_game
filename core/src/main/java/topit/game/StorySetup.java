package topit.game;

import topit.config.GameConfig;
import topit.dialogue.Dialogue;
import topit.dialogue.DialogueChoice;
import topit.dialogue.DialogueEffect;
import topit.dialogue.DialogueNode;
import topit.inventory.Item;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.world.Npc;
import topit.world.World;

import java.util.Arrays;

public final class StorySetup {
    private static final String QUEST_INTRO_ID = "intro_campus";
    private static final String ITEM_PASS_ID = "student_pass";
    private static final String FLAG_INTRO_TALKED = "intro_talked";

    private StorySetup() {
    }

    public static GameSession createCourtyardSession(World world) {
        GameSession session = new GameSession(world);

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
                new QuestStage("talk_guide", "Поговорите со студентом на площади у ГУК."),
                new QuestStage("explore_yard", "Осмотрите двор МАИ и улицу с заведениями.")
            )
        );
        session.questLog().register(introQuest);
        session.questLog().startQuest(QUEST_INTRO_ID);

        Dialogue guideDialogue = Dialogue.builder("courtyard_guide")
            .addNode(DialogueNode.builder("start")
                .addLine("Артём", "Привет! Добро пожаловать во двор МАИ.")
                .addLine("Артём", "Здесь скоро развернётся основная история игры «Топ топ айти».")
                .addChoice(DialogueChoice.builder("Что дальше?")
                    .nextNode("details")
                    .addEffect(DialogueEffect.builder()
                        .setFlag(FLAG_INTRO_TALKED)
                        .advanceQuest(QUEST_INTRO_ID)
                        .build())
                    .build())
                .addChoice(DialogueChoice.builder("Пока осмотрюсь").build())
                .build())
            .addNode(DialogueNode.builder("details")
                .addLine("Артём", "Проверь рюкзак по клавише I — твой студенческий уже с тобой.")
                .addLine("Артём", "А если зайти в главный корпус по клавише E у входа, в холле стоит аркадный автомат с мини-играми!")
                .build())
            .build();
        session.registerDialogue(guideDialogue);

        session.addNpc(new Npc(
            "guide",
            "Артём",
            GameConfig.DEFAULT_NPC_X,
            GameConfig.DEFAULT_NPC_Y,
            "Привет!",
            "courtyard_guide",
            GameConfig.DEFAULT_NPC_COLOR_RGB
        ));

        return session;
    }
}
