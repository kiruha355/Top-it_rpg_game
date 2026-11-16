package topit.arcade.snake;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SnakeTest {
    @Test public void eatingTheLastFreeCellGrowsAndCompletesBoard() {
        Snake snake = new Snake(4, 1, new Random(0));
        float initial = snake.interval();
        snake.step();
        assertEquals(4, snake.body.size());
        assertEquals(1, snake.foodEaten());
        assertEquals(Snake.POINTS_PER_FOOD, snake.score());
        assertTrue(snake.finished());
        assertTrue(snake.won());
        assertNull(snake.food());
        assertTrue(snake.interval() < initial);
    }

    @Test public void reverseIsIgnoredAndWallEndsTheRun() {
        Snake snake = new Snake(8, 5, new Random(0));
        snake.turn(Snake.Heading.LEFT);
        snake.step();
        assertEquals(new Snake.Cell(5, 2), snake.body.getFirst());
        for (int i = 0; i < 4; i++) snake.step();
        assertTrue(snake.finished());
        assertFalse(snake.won());
    }

    @Test public void bufferedTurnsRunOnSeparateSteps() {
        Snake snake = new Snake(8, 5, new Random(0));
        snake.turn(Snake.Heading.UP);
        snake.turn(Snake.Heading.LEFT);
        snake.step();
        assertEquals(new Snake.Cell(4, 3), snake.body.getFirst());
        snake.step();
        assertEquals(new Snake.Cell(3, 3), snake.body.getFirst());
    }
}
