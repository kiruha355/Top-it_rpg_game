package topit.arcade.rhythm;

import topit.assets.GameAudio;
import topit.config.GameConfig;
import com.badlogic.gdx.graphics.Color;
import topit.DirectionKey;
import topit.arcade.MiniGame;
import topit.ui.Painter;

public final class RhythmGame implements MiniGame {
    private static final DirectionKey[] LANES = {DirectionKey.LEFT, DirectionKey.DOWN, DirectionKey.UP, DirectionKey.RIGHT};
    private static final int[] DX = {-1, 0, 0, 1};
    private static final int[] DY = {0, -1, 1, 0};
    private static final int PASS_ACCURACY_PERCENT = 70;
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
    private static final int STREAK_HUD_X = 438;
    private static final float HUD_TEXT_SCALE = 2f;
    private static final float FEEDBACK_TEXT_SCALE = 1.5f;
    private static final int FEEDBACK_BASE_RADIUS = 16;
    private static final int FEEDBACK_EXPAND_RADIUS = 14;
    private static final int ARROW_PIXEL_SIZE = 6;
    private static final int SUMMARY_BOX_WIDTH = 420;
    private static final int SUMMARY_BOX_HEIGHT = 112;

    private static final Color TRACK = Painter.rgb(35, 44, 58);
    private static final Color TARGET = Painter.rgb(118, 135, 156);
    private static final Color NOTE = Painter.rgb(121, 231, 207);
    private static final Color SUMMARY_BG = Painter.rgb(24, 34, 48);

    private final RhythmRound round = new RhythmRound();
    private final GameAudio audio;
    private int lastBeat = -1;

    public RhythmGame(GameAudio audio) {
        this.audio = audio;
    }

    @Override public void update(float seconds) {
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
        p.text("Очки: " + round.score(), laneX(0) - LANE_HALF_WIDTH, HUD_Y, HUD_TEXT_SCALE);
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
        if (finished()) drawSummary(p);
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
        p.text(
            "Точность: " + round.accuracyPercent() + "%   Идеально: " + round.perfectHits(),
            left + 24,
            bottom + 82,
            FEEDBACK_TEXT_SCALE,
            Color.GOLD
        );
        p.text(
            "Лучшая серия: " + round.bestStreak() + "   Попаданий: " + round.hits() + "/" + round.size(),
            left + 24,
            bottom + 44,
            FEEDBACK_TEXT_SCALE
        );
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

    @Override public boolean finished() { return round.finished() && round.sinceJudgment() >= FLASH_SECONDS; }
    @Override public boolean trialPassed() { return finished() && round.accuracyPercent() >= 50; }
    @Override public boolean passed() { return finished() && round.accuracyPercent() >= PASS_ACCURACY_PERCENT; }
    @Override public int score() { return round.score(); }
    @Override public boolean tracksScore() { return true; }
}
