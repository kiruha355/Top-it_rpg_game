package topit.arcade.snake;

import com.badlogic.gdx.graphics.Color;
import java.util.Random;
import topit.DirectionKey;
import topit.GameConstants;
import topit.Painter;
import topit.arcade.MiniGame;

public final class SnakeGame implements MiniGame {
    private static final int COLS = 24, ROWS = 15, TILE = 24;
    private static final int LEFT = (GameConstants.WIDTH - COLS * TILE) / 2, BOTTOM = 92;
    private static final Color GROUND = Painter.rgb(35, 51, 53), BODY = Painter.rgb(92, 178, 126);
    private final Snake snake = new Snake(COLS, ROWS, new Random());
    private float elapsed;

    @Override public void update(float seconds) {
        if (DirectionKey.LEFT.pressed()) snake.turn(Snake.Heading.LEFT);
        if (DirectionKey.RIGHT.pressed()) snake.turn(Snake.Heading.RIGHT);
        if (DirectionKey.UP.pressed()) snake.turn(Snake.Heading.UP);
        if (DirectionKey.DOWN.pressed()) snake.turn(Snake.Heading.DOWN);
        elapsed += seconds;
        while (!finished() && elapsed >= snake.interval()) {
            elapsed -= snake.interval();
            snake.step();
        }
    }

    @Override public void draw(Painter p) {
        p.fillRect(LEFT, BOTTOM, COLS * TILE, ROWS * TILE, GROUND);
        for (Snake.Cell cell : snake.body) {
            Color color = cell.equals(snake.body.getFirst()) ? Color.LIME : BODY;
            tile(p, cell, color, 1);
        }
        if (snake.food() != null) tile(p, snake.food(), Color.CORAL, 4);
    }

    private void tile(Painter p, Snake.Cell cell, Color color, int pad) {
        p.fillRect(LEFT + TILE * cell.x() + pad, BOTTOM + TILE * cell.y() + pad,
                TILE - 2 * pad, TILE - 2 * pad, color);
    }
    @Override public boolean finished() { return snake.finished(); }
}
