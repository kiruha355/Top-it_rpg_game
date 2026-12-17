package topit.arcade.rhythm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RhythmRoundTest {
    @Test public void acceptsBothEdgesOfTheWindowButIgnoresEarlierInput() {
        RhythmRound round = new RhythmRound();
        round.advance(round.noteTime(0) - RhythmRound.WINDOW - 0.015625);
        round.press(round.laneAt(0));
        assertEquals(0, round.next());

        round.advance(0.015625);
        round.press(round.laneAt(0));
        assertEquals(RhythmRound.Judgment.GOOD, round.lastJudgment());
        round.advance(round.noteTime(1) + RhythmRound.WINDOW - round.elapsed());
        round.press(round.laneAt(1));
        assertEquals(RhythmRound.Judgment.GOOD, round.lastJudgment());
        assertEquals(200, round.score());
        assertEquals(100, round.accuracyPercent());
    }

    @Test public void wrongLaneConsumesTheNoteAndCannotBeCorrectedByMashing() {
        RhythmRound round = new RhythmRound();
        round.advance(round.noteTime(0));
        round.press((round.laneAt(0) + 1) % 4);
        round.press(round.laneAt(0));
        assertEquals(1, round.next());
        assertEquals(0, round.score());
    }

    @Test public void tempoRisesGraduallyAndMetronomeStaysOnTheNotes() {
        RhythmRound round = new RhythmRound();
        double previous = 0.6;
        for (int i = 1; i < round.size(); i++) {
            double time = round.noteTime(i);
            double gap = time - round.noteTime(i - 1);
            assertTrue(gap <= previous + 1e-9 && previous - gap < 0.01);
            round.advance(time - round.elapsed());
            assertEquals(4 + i, round.beat());
            previous = gap;
        }
        assertEquals(60.0 / 128, previous, 1e-9);
    }

    @Test public void streakBonusResetsOnEitherKindOfMiss() {
        RhythmRound round = new RhythmRound();
        for (int i = 0; i < 6; i++) {
            round.advance(round.noteTime(i) - round.elapsed());
            round.press(round.laneAt(i));
        }
        assertEquals(625, round.score());
        assertEquals(6, round.streak());
        assertEquals(6, round.bestStreak());
        assertEquals(6, round.perfectHits());
        assertEquals(RhythmRound.Judgment.PERFECT, round.lastJudgment());
        round.advance(round.noteTime(6) - round.elapsed());
        round.press(-1);
        assertEquals(0, round.streak());
        assertEquals(6, round.bestStreak());
        assertFalse(round.lastHit());
        assertEquals(RhythmRound.Judgment.MISS, round.lastJudgment());
        assertEquals(round.laneAt(6), round.judgedLane());
        round.advance(round.noteTime(7) - round.elapsed());
        round.press(round.laneAt(7));
        assertEquals(725, round.score());
        assertTrue(round.lastHit());
        round.advance(round.noteTime(8) + RhythmRound.WINDOW + 0.01 - round.elapsed());
        assertEquals(0, round.streak());
        assertFalse(round.lastHit());
        assertEquals(round.laneAt(8), round.judgedLane());
    }

    @Test public void overdueNotesExpireAndTheRoundEndsEvenWithoutInput() {
        RhythmRound round = new RhythmRound();
        round.advance(round.noteTime(2) + RhythmRound.WINDOW + 0.01);
        assertEquals(3, round.next());
        round.advance(20);
        round.press(0);
        assertTrue(round.finished());
        assertEquals(0, round.score());
    }

    @Test public void higherLevelsIncreaseTempoAndChangeLanePatterns() {
        RhythmRound level1 = new RhythmRound(1);
        RhythmRound level2 = new RhythmRound(2);
        RhythmRound level3 = new RhythmRound(3);

        assertEquals(1, level1.levelNumber());
        assertEquals(2, level2.levelNumber());
        assertEquals(3, level3.levelNumber());

        double gap1 = level1.noteTime(1) - level1.noteTime(0);
        double gap2 = level2.noteTime(1) - level2.noteTime(0);
        double gap3 = level3.noteTime(1) - level3.noteTime(0);
        assertTrue(gap2 < gap1);
        assertTrue(gap3 < gap2);

        boolean differs12 = false;
        boolean differs23 = false;
        for (int i = 0; i < 16; i++) {
            if (level1.laneAt(i) != level2.laneAt(i)) differs12 = true;
            if (level2.laneAt(i) != level3.laneAt(i)) differs23 = true;
        }
        assertTrue(differs12);
        assertTrue(differs23);
    }
}
