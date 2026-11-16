package topit.arcade.snake;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Random;

final class Snake {
    static final int INITIAL_LENGTH = 3;
    static final int MAX_BUFFERED_TURNS = 2;
    static final int POINTS_PER_FOOD = 10;
    static final float BASE_STEP_INTERVAL = 0.21f;
    static final float MIN_STEP_INTERVAL = 0.08f;
    static final float STEP_SPEEDUP_PER_FOOD = 0.008f;

    static final class Cell {
        private final int x;
        private final int y;

        Cell(int x, int y) {
            this.x = x;
            this.y = y;
        }

        int x() { return x; }
        int y() { return y; }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Cell)) return false;
            Cell cell = (Cell) other;
            return x == cell.x && y == cell.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }
    enum Heading {
        LEFT(-1, 0), RIGHT(1, 0), UP(0, 1), DOWN(0, -1);
        final int dx, dy;
        Heading(int dx, int dy) { this.dx = dx; this.dy = dy; }
    }
    private final int width, height;
    private final Random random;
    final Deque<Cell> body = new ArrayDeque<>();
    private Heading heading = Heading.RIGHT;
    private final Deque<Heading> turns = new ArrayDeque<>(MAX_BUFFERED_TURNS);
    private Cell food;
    private boolean finished;

    Snake(int width, int height, Random random) {
        this.width = width;
        this.height = height;
        this.random = random;
        for (int i = 0; i < INITIAL_LENGTH; i++) body.addLast(new Cell(width / 2 - i, height / 2));
        placeFood();
    }

    void turn(Heading next) {
        Heading last = turns.isEmpty() ? heading : turns.getLast();
        boolean perpendicular = last.dx * next.dx + last.dy * next.dy == 0;
        if (turns.size() < MAX_BUFFERED_TURNS && perpendicular) turns.addLast(next);
    }

    void step() {
        if (finished) return;
        if (!turns.isEmpty()) heading = turns.removeFirst();
        Cell head = body.getFirst();
        Cell next = new Cell(head.x + heading.dx, head.y + heading.dy);
        boolean grow = next.equals(food);
        if (next.x < 0 || next.y < 0 || next.x >= width || next.y >= height
                || (body.contains(next) && (grow || !next.equals(body.getLast())))) {
            finished = true;
            return;
        }
        if (!grow) body.removeLast();
        body.addFirst(next);
        if (grow) placeFood();
    }

    private void placeFood() {
        int free = width * height - body.size();
        if (free == 0) { food = null; finished = true; return; }
        int index = random.nextInt(free);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = new Cell(x, y);
                if (!body.contains(cell) && index-- == 0) { food = cell; return; }
            }
        }
    }

    Cell food() { return food; }
    boolean finished() { return finished; }
    boolean won() { return finished && food == null; }
    int foodEaten() { return body.size() - INITIAL_LENGTH; }
    int score() { return foodEaten() * POINTS_PER_FOOD; }
    float interval() { return Math.max(MIN_STEP_INTERVAL, BASE_STEP_INTERVAL - STEP_SPEEDUP_PER_FOOD * foodEaten()); }
}
