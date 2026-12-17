package topit.arcade.snake;

import com.badlogic.gdx.graphics.Color;
import java.util.Random;
import topit.DirectionKey;
import topit.arcade.LevelPrompt;
import topit.arcade.MiniGame;
import topit.config.GameConfig;
import topit.ui.Painter;

public final class SnakeGame implements MiniGame {
    private static final int PASS_FOOD_EATEN = 12;
    private static final int COLS = 24;
    private static final int ROWS = 15;
    private static final int TILE = 24;
    private static final int BOARD_WIDTH = COLS * TILE;
    private static final int BOARD_HEIGHT = ROWS * TILE;
    private static final int LEFT = (GameConfig.VIEWPORT_WIDTH - BOARD_WIDTH) / 2;
    private static final int BOTTOM = 92;
    private static final int BORDER_THICKNESS = 3;
    private static final int SEGMENT_PADDING = 1;
    private static final int FOOD_PADDING = 4;
    private static final int HUD_Y = BOTTOM + BOARD_HEIGHT + 34;
    private static final int SCORE_HUD_OFFSET_X = 180;
    private static final int STATUS_HUD_OFFSET_X = 365;
    private static final float HUD_TEXT_SCALE = 1.8f;
    private static final Color BORDER = Painter.rgb(94, 112, 124);
    private static final Color GROUND = Painter.rgb(35, 51, 53);
    private static final Color BODY = Painter.rgb(92, 178, 126);
    private static final Color WALL = Painter.rgb(112, 130, 148);
    private final Snake snake = Snake.withLevels(COLS, ROWS, new Random());
    private float elapsed;

    @Override public void update(float seconds) {
        if (snake.canAdvanceLevel()) {
            if (LevelPrompt.confirmed()) {
                snake.advanceLevel();
                elapsed = 0f;
            }
            return;
        }
        if (DirectionKey.LEFT.pressed()) snake.turn(Snake.Heading.LEFT);
        if (DirectionKey.RIGHT.pressed()) snake.turn(Snake.Heading.RIGHT);
        if (DirectionKey.UP.pressed()) snake.turn(Snake.Heading.UP);
        if (DirectionKey.DOWN.pressed()) snake.turn(Snake.Heading.DOWN);
        elapsed += seconds;
        while (!finished() && !snake.canAdvanceLevel() && elapsed >= snake.interval()) {
            elapsed -= snake.interval();
            snake.step();
        }
    }

    @Override public void draw(Painter p) {
        p.fillRect(LEFT - BORDER_THICKNESS, BOTTOM - BORDER_THICKNESS,
            BOARD_WIDTH + BORDER_THICKNESS * 2, BOARD_HEIGHT + BORDER_THICKNESS * 2, BORDER);
        p.fillRect(LEFT, BOTTOM, BOARD_WIDTH, BOARD_HEIGHT, GROUND);
        p.text("Уровень " + snake.levelNumber() + "/" + Snake.TOTAL_LEVELS, LEFT, HUD_Y, HUD_TEXT_SCALE);
        p.text("Очки: " + snake.score(), LEFT + SCORE_HUD_OFFSET_X, HUD_Y, HUD_TEXT_SCALE);
        if (finished()) {
            String message = snake.won() ? "Победа!" : "Игра окончена";
            p.text(message, LEFT + STATUS_HUD_OFFSET_X, HUD_Y, HUD_TEXT_SCALE, snake.won() ? Color.LIME : Color.SALMON);
        } else {
            p.text("Метки: " + snake.foodEaten(), LEFT + STATUS_HUD_OFFSET_X, HUD_Y, HUD_TEXT_SCALE);
        }
        for (Snake.Cell wall : snake.walls()) tile(p, wall, WALL, SEGMENT_PADDING);
        for (Snake.Cell cell : snake.body) {
            tile(p, cell, cell.equals(snake.body.getFirst()) ? Color.LIME : BODY, SEGMENT_PADDING);
        }
        if (snake.food() != null) tile(p, snake.food(), Color.CORAL, FOOD_PADDING);
        if (snake.canAdvanceLevel()) {
            LevelPrompt.draw(
                p,
                LEFT + BOARD_WIDTH / 2,
                BOTTOM + BOARD_HEIGHT / 2,
                "Уровень " + snake.levelNumber() + " пройден!  Очки: " + snake.score(),
                "Следующий уровень [Enter]"
            );
        }
    }

    private void tile(Painter p, Snake.Cell cell, Color color, int pad) {
        p.fillRect(
            LEFT + TILE * cell.x() + pad,
            BOTTOM + TILE * cell.y() + pad,
            TILE - 2 * pad,
            TILE - 2 * pad,
            color
        );
    }

    @Override public boolean finished() { return snake.finished(); }
    @Override public boolean trialPassed() { return snake.foodEaten() >= 3; }
    @Override public boolean passed() { return snake.won() || snake.foodEaten() >= PASS_FOOD_EATEN; }
    @Override public int score() { return snake.score(); }
}
