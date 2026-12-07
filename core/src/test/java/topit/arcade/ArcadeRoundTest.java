package topit.arcade;

import java.util.List;
import org.junit.jupiter.api.Test;
import topit.life.StudentLife;
import topit.life.StudyTask;
import topit.ui.Painter;

import static org.junit.jupiter.api.Assertions.*;

class ArcadeRoundTest {
    private static class Game implements MiniGame {
        boolean passed;
        boolean finished;
        int updates;
        public void draw(Painter painter) {}
        public void update(float seconds) { updates++; }
        public boolean passed() { return passed; }
        public boolean finished() { return finished; }
    }

    @Test
    void ongoingGamesPayImmediatelyAndOnlyOnce() {
        for (MiniGameKind kind : List.of(MiniGameKind.SNAKE, MiniGameKind.BLOCKS)) {
            StudentLife life = new StudentLife(List.of(new StudyTask("Работа", kind)));
            Game game = new Game();
            ArcadeRound round = new ArcadeRound(game, kind, life, null, false);
            round.togglePause();
            round.update(1);
            assertEquals(0, game.updates);
            round.togglePause();
            game.passed = true;
            round.update(1);
            round.update(1);
            assertEquals(1, game.updates);
            assertEquals(ArcadeRound.State.WON, round.state());
            assertTrue(life.plan().allDone());
            assertEquals(150, life.stats().money());
        }
    }

    @Test
    void practiceNeverReportsSuccessOrFailure() {
        var kind = MiniGameKind.SNAKE;
        var life = new StudentLife(List.of(new StudyTask("Работа", kind)));
        for (int i = 0; i < 5; i++) {
            Game game = new Game();
            var round = new ArcadeRound(game, kind, life, null, true);
            game.passed = i == 0;
            game.finished = true;
            round.update(1);
            assertEquals(ArcadeRound.State.FINISHED, round.state());
        }
        assertTrue(life.isTask(kind));
        assertEquals(5, life.stats().energy());
        assertEquals(0, life.failedAttempts(kind));
    }
}
