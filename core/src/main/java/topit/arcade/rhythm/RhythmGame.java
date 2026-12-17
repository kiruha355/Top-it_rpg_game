package topit.arcade.rhythm;

import com.badlogic.gdx.graphics.Color;
import topit.DirectionKey;
import topit.arcade.LevelPrompt;
import topit.arcade.MiniGame;
import topit.assets.GameAudio;
import topit.config.GameConfig;
import topit.ui.Painter;

public final class RhythmGame implements MiniGame {
    private static final DirectionKey[] LANES = {DirectionKey.LEFT, DirectionKey.DOWN, DirectionKey.UP, DirectionKey.RIGHT};
    private static final int[] DX = {-1, 0, 0, 1};
    private static final int[] DY = {0, -1, 1, 0};
    private static final int TRIAL_PASS_ACCURACY_PERCENT = 50;
    private static final int PASS_ACCURACY_PERCENT = 70;
    private static final int PERCENT_SCALE = 100;
    private static final float FLASH_SECONDS = 0.30f;
    private static final float METRONOME_VOLUME = 0.55f;
    private static final float DOWNBEAT_PITCH = 1.4f;
    private static final float REGULAR_BEAT_PITCH = 1f;
    private static final int BEATS_PER_MEASURE = 4;

    private static final int TARGET_Y = 135;
    private static final float NOTE_SCROLL_SPEED = 210f;
    private static final int FIRST_LANE_X = 244;
    private static final int LANE_SPACING = 104;
    private static final int LANE_WIDTH = 96;
    private static final int LANE_HALF_WIDTH = LANE_WIDTH / 2;
    private static final int TRACK_BOTTOM = 72;
    private static final int TRACK_HEIGHT = 392;
    private static final int NOTE_VISIBLE_TOP_Y = 449;
    private static final int TARGET_LINE_WIDTH = LANE_SPACING * (LANES.length - 1) + LANE_WIDTH;
    private static final int HUD_Y = 496;
    private static final int SCORE_HUD_X = 342;
    private static final int STREAK_HUD_X = 500;
    private static final float HUD_TEXT_SCALE = 1.8f;
    private static final float FEEDBACK_TEXT_SCALE = 1.5f;
    private static final int FEEDBACK_BASE_RADIUS = 16;
    private static final int FEEDBACK_EXPAND_RADIUS = 14;
    private static final int ARROW_PIXEL_SIZE = 6;
    private static final int SUMMARY_BOX_WIDTH = 420;
    private static final int SUMMARY_BOX_HEIGHT = 152;
    private static final int NEXT_BUTTON_WIDTH = 280;
    private static final int NEXT_BUTTON_HEIGHT = 38;

    private static final Color TRACK = Painter.rgb(35, 44, 58);
    private static final Color TARGET = Painter.rgb(118, 135, 156);
    private static final Color NOTE = Painter.rgb(121, 231, 207);
    private static final Color SUMMARY_BG = Painter.rgb(24, 34, 48);
    private static final Color BUTTON = Painter.rgb(62, 92, 114);

    private RhythmRound round = new RhythmRound(1);
    private final GameAudio audio;
    private int lastBeat = -1;
    private int accumulatedScore;
    private int accumulatedHits;
    private int accumulatedPerfectHits;
    private int accumulatedNotes;
    private int overallBestStreak;

    public RhythmGame(GameAudio audio) {
        this.audio = audio;
    }

    private boolean currentTrackDone() {
        return round.finished() && round.sinceJudgment() >= FLASH_SECONDS;
    }

    private boolean canAdvanceLevel() {
        return currentTrackDone()
                && round.levelNumber() < RhythmRound.TOTAL_LEVELS
                && round.accuracyPercent() >= TRIAL_PASS_ACCURACY_PERCENT;
    }

    private void advanceLevel() {
        accumulatedScore += round.score();
        accumulatedHits += round.hits();
        accumulatedPerfectHits += round.perfectHits();
        accumulatedNotes += round.size();
        overallBestStreak = Math.max(overallBestStreak, round.bestStreak());
        round = new RhythmRound(round.levelNumber() + 1);
        lastBeat = -1;
    }

    private int totalAccuracyPercent() {
        int notes = accumulatedNotes + round.next();
        if (notes == 0) return 0;
        return Math.round(PERCENT_SCALE * (accumulatedHits + round.hits()) / (float) notes);
    }

    @Override public void update(float seconds) {
        if (canAdvanceLevel()) {
            if (LevelPrompt.confirmed()) advanceLevel();
            return;
        }
        round.advance(seconds);
        int beat = round.beat();
        if (!round.finished() && beat != lastBeat) {
            float pitch = beat % BEATS_PER_MEASURE == 0 ? DOWNBEAT_PITCH : REGULAR_BEAT_PITCH;
            audio.effect(GameConfig.ARCADE_RHYTHM_SOUND_PATH, METRONOME_VOLUME, pitch);
            lastBeat = beat;
        }
        int pressed = -1;
        for (int lane = 0; lane < LANES.length; lane++) {
            if (LANES[lane].pressed()) {
                if (pressed >= 0) {
                    round.press(-1);
                    return;
                }
                pressed = lane;
            }
        }
        if (pressed >= 0) round.press(pressed);
    }

    @Override public void draw(Painter p) {
        p.text("Уровень " + round.levelNumber() + "/" + RhythmRound.TOTAL_LEVELS, laneX(0) - LANE_HALF_WIDTH, HUD_Y, HUD_TEXT_SCALE);
        p.text("Очки: " + score(), SCORE_HUD_X, HUD_Y, HUD_TEXT_SCALE);
        if (round.streak() > 1) p.text("Серия: " + round.streak(), STREAK_HUD_X, HUD_Y, HUD_TEXT_SCALE);
        for (int lane = 0; lane < LANES.length; lane++) {
            p.fillRect(laneX(lane) - LANE_HALF_WIDTH, TRACK_BOTTOM, LANE_WIDTH, TRACK_HEIGHT, TRACK);
            drawArrow(p, lane, TARGET_Y, TARGET);
        }
        p.fillRect(laneX(0) - LANE_HALF_WIDTH, TARGET_Y - 1, TARGET_LINE_WIDTH, 2, TARGET);
        for (int i = round.next(); i < round.size(); i++) {
            float y = TARGET_Y + (float) (round.noteTime(i) - round.elapsed()) * NOTE_SCROLL_SPEED;
            if (y > NOTE_VISIBLE_TOP_Y) break;
            drawArrow(p, round.laneAt(i), y, NOTE);
        }
        drawFeedback(p);
        if (currentTrackDone()) drawSummary(p);
    }

    private void drawFeedback(Painter p) {
        float phase = (float) round.sinceJudgment() / FLASH_SECONDS;
        if (phase >= 1) return;
        int x = laneX(round.judgedLane());
        int radius = FEEDBACK_BASE_RADIUS + Math.round(FEEDBACK_EXPAND_RADIUS * phase);
        int y = TARGET_Y;
        RhythmRound.Judgment judgment = round.lastJudgment();
        Color color = judgment == RhythmRound.Judgment.PERFECT ? Color.GOLD
                : judgment == RhythmRound.Judgment.GOOD ? Color.LIME : Color.SALMON;
        if (round.lastHit()) {
            drawArrow(p, round.judgedLane(), y, color);
            for (int side = -1; side <= 1; side += 2) {
                p.fillRect(x + side * radius - 3, y - 2, 6, 4, color);
                p.fillRect(x - 2, y + side * radius - 3, 4, 6, color);
            }
        } else {
            for (int i = -3; i <= 3; i++) {
                p.fillRect(x + i * 4 - 2, y + i * 4 - 2, 4, 4, color);
                p.fillRect(x + i * 4 - 2, y - i * 4 - 2, 4, 4, color);
            }
        }
        String label = judgment == RhythmRound.Judgment.PERFECT ? "Идеально!"
                : judgment == RhythmRound.Judgment.GOOD ? "Хорошо!" : "Мимо";
        int labelOffsetX = judgment == RhythmRound.Judgment.PERFECT ? 38
                : judgment == RhythmRound.Judgment.GOOD ? 30 : 18;
        p.text(label, x - labelOffsetX, y + 32 + Math.round(10 * phase), FEEDBACK_TEXT_SCALE, color);
    }

    private void drawSummary(Painter p) {
        int left = laneX(0) - LANE_HALF_WIDTH + (TARGET_LINE_WIDTH - SUMMARY_BOX_WIDTH) / 2;
        int bottom = TRACK_BOTTOM + (TRACK_HEIGHT - SUMMARY_BOX_HEIGHT) / 2;
        p.fillRect(left - 3, bottom - 3, SUMMARY_BOX_WIDTH + 6, SUMMARY_BOX_HEIGHT + 6, TARGET);
        p.fillRect(left, bottom, SUMMARY_BOX_WIDTH, SUMMARY_BOX_HEIGHT, SUMMARY_BG);
        int bestStreak = Math.max(overallBestStreak, round.bestStreak());
        int perfect = canAdvanceLevel() ? round.perfectHits() : accumulatedPerfectHits + round.perfectHits();
        int accuracy = canAdvanceLevel() ? round.accuracyPercent() : totalAccuracyPercent();
        p.text(
            "Точность: " + accuracy + "%   Идеально: " + perfect,
            left + 24,
            bottom + 124,
            FEEDBACK_TEXT_SCALE,
            Color.GOLD
        );
        p.text(
            "Лучшая серия: " + bestStreak + "   Попаданий: " + round.hits() + "/" + round.size(),
            left + 24,
            bottom + 90,
            FEEDBACK_TEXT_SCALE
        );
        if (canAdvanceLevel()) {
            int buttonLeft = left + (SUMMARY_BOX_WIDTH - NEXT_BUTTON_WIDTH) / 2;
            int buttonBottom = bottom + 18;
            p.fillRect(buttonLeft - 2, buttonBottom - 2, NEXT_BUTTON_WIDTH + 4, NEXT_BUTTON_HEIGHT + 4, NOTE);
            p.fillRect(buttonLeft, buttonBottom, NEXT_BUTTON_WIDTH, NEXT_BUTTON_HEIGHT, BUTTON);
            p.text("Следующий уровень [Enter]", buttonLeft + 24, buttonBottom + 26, FEEDBACK_TEXT_SCALE);
        }
    }

    private static int laneX(int lane) { return FIRST_LANE_X + lane * LANE_SPACING; }

    private static void drawArrow(Painter p, int lane, float y, Color color) {
        int dx = DX[lane], dy = DY[lane];
        int x = laneX(lane);
        int half = ARROW_PIXEL_SIZE / 2;
        for (int step = -2; step <= 2; step++) {
            p.fillRect(x + step * dx * ARROW_PIXEL_SIZE - half, y + step * dy * ARROW_PIXEL_SIZE - half, ARROW_PIXEL_SIZE, ARROW_PIXEL_SIZE, color);
        }
        for (int step = 1; step <= 2; step++) {
            int headX = x + (2 - step) * dx * ARROW_PIXEL_SIZE;
            float headY = y + (2 - step) * dy * ARROW_PIXEL_SIZE;
            p.fillRect(headX + step * dy * ARROW_PIXEL_SIZE - half, headY - step * dx * ARROW_PIXEL_SIZE - half, ARROW_PIXEL_SIZE, ARROW_PIXEL_SIZE, color);
            p.fillRect(headX - step * dy * ARROW_PIXEL_SIZE - half, headY + step * dx * ARROW_PIXEL_SIZE - half, ARROW_PIXEL_SIZE, ARROW_PIXEL_SIZE, color);
        }
    }

    @Override public boolean finished() { return currentTrackDone() && !canAdvanceLevel(); }
    @Override public boolean trialPassed() { return round.levelNumber() == 1 && currentTrackDone() && round.accuracyPercent() >= TRIAL_PASS_ACCURACY_PERCENT; }
    @Override public boolean passed() { return round.levelNumber() == RhythmRound.TOTAL_LEVELS && currentTrackDone() && totalAccuracyPercent() >= PASS_ACCURACY_PERCENT; }
    @Override public int score() { return accumulatedScore + round.score(); }
}
