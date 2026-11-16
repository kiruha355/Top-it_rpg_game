package topit.dialogue;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import org.junit.jupiter.api.Test;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.StorySetup;
import topit.inventory.Item;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.quest.QuestStatus;
import topit.world.Npc;
import topit.world.WalkMask;
import topit.world.World;

import java.io.File;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialogueAndSessionTest {
    private World createTestWorld() {
        boolean[] grid = new boolean[100 * 100];
        Arrays.fill(grid, true);
        return new World(400, 400, 100f, 100f, new WalkMask(4, 100, 100, grid));
    }

    @Test
    void supportsMultiPageBranchingAndQuestItemEffects() {
        GameSession session = new GameSession(createTestWorld());
        session.registerItem(new Item("coffee", "Кофе", "Латте", true));
        session.questLog().register(new Quest(
            "q1",
            "Кофе-брейк",
            Arrays.asList(
                new QuestStage("get", "Взять кофе"),
                new QuestStage("done_stage", "Выпить кофе")
            )
        ));

        Dialogue dialogue = Dialogue.builder("barista")
            .addNode(DialogueNode.builder("start")
                .addLine("Бариста", "Привет! Что будешь?")
                .addLine("Бариста", "Сегодня есть свежий кофе.")
                .addChoice(DialogueChoice.builder("Взять кофе")
                    .nextNode("taken")
                    .addEffect(DialogueEffect.builder()
                        .giveItem("coffee")
                        .startQuest("q1")
                        .setFlag("met_barista")
                        .build())
                    .build())
                .addChoice(DialogueChoice.builder("Сдать по секретному пропуску")
                    .requireFlag("vip_flag")
                    .build())
                .build())
            .addNode(DialogueNode.builder("taken")
                .addLine("Бариста", "Держи!")
                .addEffect(DialogueEffect.builder().completeQuest("q1").build())
                .build())
            .build();

        session.registerDialogue(dialogue);
        Npc barista = new Npc("b", "Бариста", 120f, 100f, "Кофе?", "barista", 0xAA6633);
        session.addNpc(barista);

        assertTrue(session.startDialogue(barista));
        DialogueSession active = session.activeDialogue();
        assertEquals(1, active.currentPageNumber());
        assertEquals(2, active.totalPagesInNode());
        assertFalse(active.hasChoicesToSelect());

        session.advanceDialogue();
        assertEquals(2, active.currentPageNumber());
        assertTrue(active.hasChoicesToSelect());
        assertEquals(1, active.availableChoices().size());

        session.chooseDialogueOption(0);
        assertTrue(session.hasFlag("met_barista"));
        assertTrue(session.hasItem("coffee"));
        assertEquals(QuestStatus.IN_PROGRESS, session.questLog().statusOf("q1"));
        assertEquals("Держи!", session.activeDialogue().currentLine().text());

        session.advanceDialogue();
        assertFalse(session.isDialogueActive());
        assertEquals(QuestStatus.COMPLETED, session.questLog().statusOf("q1"));
    }

    @Test
    void storySetupStartsValidSessionAndAdvancesQuest() {
        GameSession session = StorySetup.createCourtyardSession(
            new World(3200, 2700, GameConfig.COURTYARD_SPAWN_X, GameConfig.COURTYARD_SPAWN_Y,
                new WalkMask(4, 800, 675, new boolean[800 * 675]))
        );
        session.player().setPosition(GameConfig.DEFAULT_NPC_X, GameConfig.DEFAULT_NPC_Y);

        Npc guide = session.findNearestInteractableNpc();
        assertNotNull(guide);
        assertTrue(session.inventory().hasItem("student_pass"));
        assertTrue(session.startDialogue(guide));

        session.advanceDialogue();
        assertEquals(2, session.activeDialogue().availableChoices().size());
        session.chooseDialogueOption(0);
        assertTrue(session.hasFlag("intro_talked"));
        assertEquals("explore_yard", session.questLog().get("intro_campus").currentStage().id());

        World hall = createTestWorld();
        session.changeWorld(hall, 200f, 200f);
        assertTrue(session.npcs().isEmpty());
        assertTrue(session.inventory().hasItem("student_pass"));
        assertTrue(session.hasFlag("intro_talked"));
        assertEquals(200f, session.player().x());
    }

    @Test
    void generatedBitmapFontContainsCyrillicLatinDigitsAndPunctuation() {
        File fontFile = new File("../assets/" + GameConfig.PIXEL_FONT_PATH);
        if (!fontFile.exists()) {
            fontFile = new File("assets/" + GameConfig.PIXEL_FONT_PATH);
        }
        assertTrue(fontFile.exists(), "Font file not found: " + fontFile.getAbsolutePath());

        BitmapFontData data = new BitmapFontData(new FileHandle(fontFile), false);
        String sample = "Топ топ айти! 0123456789 АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя ABCabc.,:-«»?";
        for (int i = 0; i < sample.length(); i++) {
            char ch = sample.charAt(i);
            assertNotNull(data.getGlyph(ch), "Missing glyph for: " + ch);
        }
    }
}
