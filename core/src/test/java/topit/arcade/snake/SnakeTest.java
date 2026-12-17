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

    @Test public void multiLevelSnakeAdvancesAcrossArenasWithWalls() {
        Snake snake = Snake.withLevels(24, 15, new Random(1));
        assertEquals(1, snake.levelNumber());
        assertTrue(snake.walls().isEmpty());

        for (int i = 0; i < Snake.FOOD_PER_LEVEL; i++) {
            Snake.Cell food = snake.food();
            assertNotNull(food);
            snake.body.clear();
            snake.body.addLast(new Snake.Cell(food.x() - 1, food.y()));
            snake.body.addLast(new Snake.Cell(food.x() - 2, food.y()));
            snake.body.addLast(new Snake.Cell(food.x() - 3, food.y()));
            snake.step();
        }

        assertTrue(snake.canAdvanceLevel());
        assertEquals(Snake.FOOD_PER_LEVEL * Snake.POINTS_PER_FOOD + Snake.LEVEL_CLEAR_BONUS, snake.score());
        assertTrue(snake.advanceLevel());
        assertEquals(2, snake.levelNumber());
        assertFalse(snake.walls().isEmpty());
        for (Snake.Cell segment : snake.body) {
            assertFalse(snake.walls().contains(segment));
        }
        assertFalse(snake.walls().contains(snake.food()));

        for (int step = 0; step < 6; step++) {
            snake.step();
        }
        assertTrue(snake.finished());
    }
}
