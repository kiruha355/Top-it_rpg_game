package topit.arcade.platform;

import static topit.config.GameConfig.ARCADE_FIELD_BOTTOM;
import static topit.config.GameConfig.ARCADE_FIELD_LEFT;
import static topit.config.GameConfig.ARCADE_FIELD_RIGHT;
import static topit.config.GameConfig.ARCADE_FIELD_TOP;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import java.util.List;
import java.util.Locale;
import topit.DirectionKey;
import topit.arcade.LevelPrompt;
import topit.arcade.MiniGame;
import topit.ui.Painter;

public final class PlatformGame implements MiniGame {
    private static final int LEDGE_HEIGHT = 10;
    private static final int LEDGE_EDGE_HEIGHT = 3;
    private static final int FLAG_POLE_WIDTH = 3;
    private static final int FLAG_POLE_HEIGHT = 42;
    private static final int FLAG_BANNER_OFFSET_Y = 29;
    private static final int FLAG_BANNER_WIDTH = 18;
    private static final int FLAG_BANNER_HEIGHT = 13;
    private static final int HUD_Y = ARCADE_FIELD_TOP + 26;
    private static final int TIMER_OFFSET_X = 185;
    private static final int STATUS_OFFSET_X = 375;
    private static final float HUD_TEXT_SCALE = 1.8f;

    private static final Color LEDGE = Painter.rgb(77, 95, 116);
    private static final Color EDGE = Painter.rgb(170, 192, 198);
    private static final Color PLAYER = Painter.rgb(255, 195, 106);
    private static final Color FLAG = Painter.rgb(107, 221, 154);
    private final PlatformLevel level = new PlatformLevel();

    @Override public void update(float seconds) {
        if (level.canAdvanceLevel()) {
            if (LevelPrompt.confirmed()) level.advanceLevel();
            return;
        }
        boolean left = DirectionKey.LEFT.held();
        boolean right = DirectionKey.RIGHT.held();
        boolean jump = Gdx.input.isKeyJustPressed(Keys.SPACE) || DirectionKey.UP.pressed();
        boolean held = DirectionKey.UP.held() || Gdx.input.isKeyPressed(Keys.SPACE);
        level.update(seconds, Boolean.compare(right, left), jump, held);
    }

    @Override public void draw(Painter p) {
        p.text("Уровень " + level.levelNumber() + "/" + PlatformLevel.TOTAL_LEVELS, ARCADE_FIELD_LEFT, HUD_Y, HUD_TEXT_SCALE);
        String timer = String.format(Locale.ROOT, "Время: %.1fс", level.elapsedSeconds());
        p.text(timer, ARCADE_FIELD_LEFT + TIMER_OFFSET_X, HUD_Y, HUD_TEXT_SCALE);
        if (level.finished()) {
            String message = level.won() ? "Победа! Очки: " + level.score() : "Падение! Попробуй снова";
            Color color = level.won() ? Color.LIME : Color.SALMON;
            p.text(message, ARCADE_FIELD_LEFT + STATUS_OFFSET_X, HUD_Y, HUD_TEXT_SCALE, color);
        }
        List<PlatformLevel.Ledge> ledges = level.ledges();
        for (PlatformLevel.Ledge ledge : ledges) {
            int width = ledge.right() - ledge.left();
            p.fillRect(ledge.left(), ledge.top() - LEDGE_HEIGHT, width, LEDGE_HEIGHT, LEDGE);
            p.fillRect(ledge.left(), ledge.top() - LEDGE_EDGE_HEIGHT, width, LEDGE_EDGE_HEIGHT, EDGE);
        }
        int lastTop = ledges.get(ledges.size() - 1).top();
        int flagX = level.flagX();
        p.fillRect(flagX, lastTop, FLAG_POLE_WIDTH, FLAG_POLE_HEIGHT, EDGE);
        p.fillRect(flagX + FLAG_POLE_WIDTH, lastTop + FLAG_BANNER_OFFSET_Y, FLAG_BANNER_WIDTH, FLAG_BANNER_HEIGHT, FLAG);
        float bottom = Math.max(level.y(), ARCADE_FIELD_BOTTOM);
        float height = level.y() + PlatformLevel.SIZE - bottom;
        if (height > 0) p.fillRect(level.x(), bottom, PlatformLevel.SIZE, height, PLAYER);
        if (level.canAdvanceLevel()) {
            LevelPrompt.draw(
                p,
                (ARCADE_FIELD_LEFT + ARCADE_FIELD_RIGHT) / 2,
                (ARCADE_FIELD_BOTTOM + ARCADE_FIELD_TOP) / 2,
                "Уровень " + level.levelNumber() + " пройден!  Очки: " + level.score(),
                "Следующий уровень [Enter]"
            );
        }
    }

    @Override public boolean finished() { return level.finished(); }
    @Override public boolean trialPassed() { return level.stageCleared(); }
    @Override public boolean passed() { return level.won(); }
    @Override public int score() { return level.score(); }
}
