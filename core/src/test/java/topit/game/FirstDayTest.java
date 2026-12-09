package topit.game;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import topit.arcade.MiniGameKind;
import topit.life.StudentLife;
import topit.world.Npc;
import topit.world.WalkMask;
import topit.world.World;

import static org.junit.jupiter.api.Assertions.*;

class FirstDayTest {
    private final World yard = world();
    private final World hall = world();
    private final World cafe = world();
    private final StudentLife life = StudentLife.firstDay();
    private final GameSession session = StorySetup.createSession(yard, hall, cafe, life);
    private final FirstDay day = session.firstDay();

    private static World world() {
        return new World(3200, 2700, 100, 100, new WalkMask(4, 800, 675, new boolean[800 * 675]));
    }

    private void talk(World location, String id) {
        session.changeWorld(location, 0, 0);
        Npc npc = session.npcs().stream().filter(n -> n.id().equals(id)).findFirst().orElseThrow();
        session.player().setPosition(npc.x(), npc.y());
        assertTrue(session.startDialogue(npc));
        read();
    }

    private void read() {
        while (session.isDialogueActive() && !session.activeDialogue().hasChoicesToSelect()) {
            session.advanceDialogue();
        }
    }

    private GameSession reload(StudentLife restored) {
        String data = CampusSave.capture(session, life, yard, hall).encode();
        GameSession next = StorySetup.createSession(yard, hall, cafe, restored);
        CampusSave.decode(data).restore(next, restored, yard, hall, cafe);
        return next;
    }

    @Test
    void restoresStoneCurrentTrialAndHealth() {
        session.player().setPosition(LostStone.X, LostStone.Y);
        assertTrue(session.stone().collect(session));
        talk(yard, "guide");
        session.chooseDialogueOption(1);
        session.chooseDialogueOption(0);
        read();
        talk(hall, "guard");
        session.chooseDialogueOption(0);
        day.takeLaunch();
        for (int i = 0; i < 4; i++) day.fail(MiniGameKind.SNAKE);
        StudentLife restored = StudentLife.firstDay();
        GameSession next = reload(restored);
        assertTrue(next.hasItem("stone"));
        assertFalse(next.stone().visible(yard));
        assertEquals(MiniGameKind.SNAKE, next.firstDay().activeGame());
        assertEquals(4.5f, restored.stats().energy());
        assertEquals(1, restored.failedAttempts(MiniGameKind.SNAKE));
    }

    private void enroll() {
        talk(yard, "guide");
        session.chooseDialogueOption(0);
        read();
        assertEquals("guard", day.targetId());
    }

    private void play(World location, String id, MiniGameKind game) {
        assertEquals(id, day.targetId());
        assertFalse(day.unlocked(game));
        talk(location, id);
        session.chooseDialogueOption(0);
        assertEquals(game, day.takeLaunch());
        assertNull(day.takeLaunch());
        assertTrue(day.unlocked(game));
        assertEquals(game, day.activeGame());
        assertTrue(day.pass(game));
        assertFalse(day.pass(game));
    }

    @Test
    void allTrialsLeadBackToTheGuideForOneBadge() {
        enroll();
        play(hall, "guard", MiniGameKind.SNAKE);
        play(hall, "professor", MiniGameKind.BLOCKS);
        assertTrue(day.towardsCafe());
        assertTrue(day.lunchBreak());
        talk(cafe, "scarf_lecturer");
        assertNull(day.takeLaunch());
        assertFalse(day.unlocked(MiniGameKind.RHYTHM));
        assertTrue(topit.life.CofixFood.CROISSANT.buy(life.stats()));
        assertFalse(day.lunchBreak());
        play(cafe, "scarf_lecturer", MiniGameKind.RHYTHM);
        play(cafe, "lecturer", MiniGameKind.PLATFORM);
        assertFalse(day.towardsCafe());
        play(hall, "professor", MiniGameKind.CHAMBER);
        assertTrue(EnumSet.allOf(MiniGameKind.class).stream().allMatch(day::unlocked));
        assertFalse(day.finished());
        assertFalse(session.hasItem("flight_badge"));
        talk(yard, "guide");
        assertTrue(day.finished());
        talk(yard, "guide");
        assertEquals(1, session.inventory().countOf("flight_badge"));
        assertTrue(session.questLog().activeQuests().isEmpty());
        GameSession next = reload(StudentLife.firstDay());
        assertTrue(next.firstDay().finished());
        assertEquals(1, next.inventory().countOf("flight_badge"));
        assertEquals(525, life.stats().money());
        assertEquals(1, life.clock().day());
        assertEquals("16:30", life.clock().timeText());
    }

    @Test
    void storyCountsOnlyFailedRoundsOfAcceptedTrial() {
        enroll();
        talk(hall, "guard");
        session.chooseDialogueOption(0);
        assertEquals(MiniGameKind.SNAKE, day.takeLaunch());
        day.fail(MiniGameKind.BLOCKS);
        day.fail(MiniGameKind.SNAKE);
        day.fail(MiniGameKind.SNAKE);
        assertEquals(5f, life.stats().energy());
        day.fail(MiniGameKind.SNAKE);
        assertEquals(4.5f, life.stats().energy());
        day.fail(MiniGameKind.SNAKE);
        assertTrue(day.pass(MiniGameKind.SNAKE));
        assertEquals(0, life.failedAttempts(MiniGameKind.SNAKE));
        assertEquals(4.5f, life.stats().energy());
    }

    @Test
    void stoneCanBeKeptOrGivenOnceWithoutSkippingTheStory() {
        assertFalse(session.stone().collect(session));
        session.changeWorld(hall, LostStone.X, LostStone.Y);
        assertFalse(session.stone().collect(session));
        session.changeWorld(yard, LostStone.X, LostStone.Y);
        assertTrue(session.stone().collect(session));
        assertFalse(session.stone().collect(session));
        talk(yard, "guide");
        session.chooseDialogueOption(1);
        assertTrue(session.hasItem("stone"));
        assertEquals("Как пройти отбор?", session.activeDialogue().availableChoices().get(0).label());
        session.closeDialogue();
        talk(yard, "guide");
        session.chooseDialogueOption(0);
        assertEquals("Большое тебе спасибо! Я его искала.", session.activeDialogue().currentLine().text());
        read();
        assertFalse(session.hasItem("stone"));
        session.player().setPosition(LostStone.X, LostStone.Y);
        assertFalse(session.stone().collect(session));
        enroll();
    }

    @Test
    void wrongNpcDecliningOrLeavingCannotSkipAnAssignment() {
        talk(hall, "guard");
        assertFalse(session.isDialogueActive());
        assertFalse(day.pass(MiniGameKind.SNAKE));
        talk(yard, "guide");
        session.chooseDialogueOption(1);
        assertEquals("guide", day.targetId());
        enroll();
        talk(hall, "guard");
        session.chooseDialogueOption(1);
        assertNull(day.takeLaunch());
        assertFalse(day.unlocked(MiniGameKind.SNAKE));
        talk(hall, "guard");
        session.chooseDialogueOption(0);
        assertEquals(MiniGameKind.SNAKE, day.takeLaunch());
        talk(cafe, "lecturer");
        assertFalse(day.pass(MiniGameKind.PLATFORM));
        assertEquals("guard", day.targetId());
        talk(hall, "guard");
        session.chooseDialogueOption(0);
        assertEquals(MiniGameKind.SNAKE, day.takeLaunch());
        life.update(7200);
        assertEquals(1, life.clock().day());
        assertEquals(50, life.stats().money());
        assertTrue(day.pass(MiniGameKind.SNAKE));
    }
}
