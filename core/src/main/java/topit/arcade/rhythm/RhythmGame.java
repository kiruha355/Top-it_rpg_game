package topit.arcade.rhythm;

import topit.DirectionKey;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import topit.Painter;
import topit.arcade.MiniGame;

public final class RhythmGame implements MiniGame {
    private static final DirectionKey[] LANES = {DirectionKey.LEFT, DirectionKey.DOWN, DirectionKey.UP, DirectionKey.RIGHT};
    private static final int[] DX = {-1, 0, 0, 1};
    private static final int[] DY = {0, -1, 1, 0};
    private static final float FLASH_SECONDS = 0.30f;
    private static final int TARGET_Y = 135;
    private static final Color TRACK = Painter.rgb(35, 44, 58);
    private static final Color TARGET = Painter.rgb(118, 135, 156);
    private static final Color NOTE = Painter.rgb(121, 231, 207);
    private final RhythmRound round = new RhythmRound();
    private final Sound click = Gdx.audio.newSound(Gdx.files.internal("arcade/rhythm/click.wav"));
    private int lastBeat = -1;

    @Override public void update(float seconds) {
        round.advance(seconds);
        int beat = round.beat();
        if (!round.finished() && beat != lastBeat) {
            click.play(0.55f, beat % 4 == 0 ? 1.4f : 1f, 0f);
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
        p.text("Очки: " + round.score(), laneX(0) - 48, 496, 2);
        if (round.streak() > 1) p.text("Серия: " + round.streak(), 438, 496, 2);
        for (int lane = 0; lane < LANES.length; lane++) {
            p.fillRect(laneX(lane) - 48, 72, 96, 392, TRACK);
            drawArrow(p, lane, TARGET_Y, TARGET);
        }
        p.fillRect(laneX(0) - 48, TARGET_Y - 1, 408, 2, TARGET);
        for (int i = round.next(); i < round.size(); i++) {
            float y = TARGET_Y + (float) (round.noteTime(i) - round.elapsed()) * 210;
            if (y > 449) break;
            drawArrow(p, round.laneAt(i), y, NOTE);
        }
        drawFeedback(p);
    }

    private void drawFeedback(Painter p) {
        float phase = (float) round.sinceJudgment() / FLASH_SECONDS;
        if (phase >= 1) return;
        int x = laneX(round.judgedLane());
        int radius = 16 + Math.round(14 * phase);
        int y = TARGET_Y;
        if (round.lastHit()) {
            drawArrow(p, round.judgedLane(), y, Color.LIME);
            for (int side = -1; side <= 1; side += 2) {
                p.fillRect(x + side * radius - 3, y - 2, 6, 4, Color.LIME);
                p.fillRect(x - 2, y + side * radius - 3, 4, 6, Color.LIME);
            }
        } else {
            for (int i = -3; i <= 3; i++) {
                p.fillRect(x + i * 4 - 2, y + i * 4 - 2, 4, 4, Color.SALMON);
                p.fillRect(x + i * 4 - 2, y - i * 4 - 2, 4, 4, Color.SALMON);
            }
        }
        p.text(round.lastHit() ? "Есть!" : "Мимо", x - 18, y + 32 + Math.round(10 * phase), 1.5f);
    }

    private static int laneX(int lane) { return 244 + lane * 104; }

    private static void drawArrow(Painter p, int lane, float y, Color color) {
        int dx = DX[lane], dy = DY[lane];
        int x = laneX(lane);
        for (int step = -2; step <= 2; step++) {
            p.fillRect(x + step * dx * 6 - 3, y + step * dy * 6 - 3, 6, 6, color);
        }
        for (int step = 1; step <= 2; step++) {
            int headX = x + (2 - step) * dx * 6;
            float headY = y + (2 - step) * dy * 6;
            p.fillRect(headX + step * dy * 6 - 3, headY - step * dx * 6 - 3, 6, 6, color);
            p.fillRect(headX - step * dy * 6 - 3, headY + step * dx * 6 - 3, 6, 6, color);
        }
    }

    @Override public boolean finished() { return round.finished() && round.sinceJudgment() >= FLASH_SECONDS; }
    @Override public void dispose() { click.dispose(); }
}
