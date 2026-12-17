package topit.arcade.snake;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

final class Snake {
    static final int INITIAL_LENGTH = 3;
    static final int MAX_BUFFERED_TURNS = 2;
    static final int POINTS_PER_FOOD = 10;
    static final int LEVEL_CLEAR_BONUS = 50;
    static final int TOTAL_LEVELS = 3;
    static final int FOOD_PER_LEVEL = 6;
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
    private final boolean multiLevel;
    final Deque<Cell> body = new ArrayDeque<>();
    private final Set<Cell> walls = new HashSet<>();
    private Heading heading = Heading.RIGHT;
    private final Deque<Heading> turns = new ArrayDeque<>(MAX_BUFFERED_TURNS);
    private Cell food;
    private boolean finished;
    private int levelNumber = 1;
    private int totalFoodEaten;
    private int levelFoodEaten;
    private int levelsCleared;

    Snake(int width, int height, Random random) {
        this(width, height, random, false);
    }

    static Snake withLevels(int width, int height, Random random) {
        return new Snake(width, height, random, true);
    }

    private Snake(int width, int height, Random random, boolean multiLevel) {
        this.width = width;
        this.height = height;
        this.random = random;
        this.multiLevel = multiLevel;
        loadLevel(1);
    }

    private void loadLevel(int number) {
        levelNumber = number;
        levelFoodEaten = 0;
        heading = Heading.RIGHT;
        turns.clear();
        body.clear();
        walls.clear();
        if (multiLevel) {
            buildWalls(number);
        }
        for (int i = 0; i < INITIAL_LENGTH; i++) {
            body.addLast(new Cell(width / 2 - i, height / 2));
        }
        placeFood();
    }

    private void buildWalls(int number) {
        if (number == 2) {
            addWallLine(6, 3, 6, 11);
            addWallLine(17, 3, 17, 11);
        } else if (number >= 3) {
            addWallLine(4, 3, 8, 3);
            addWallLine(15, 3, 19, 3);
            addWallLine(4, 11, 8, 11);
            addWallLine(15, 11, 19, 11);
            addWallLine(4, 4, 4, 5);
            addWallLine(4, 9, 4, 10);
            addWallLine(19, 4, 19, 5);
            addWallLine(19, 9, 19, 10);
        }
    }

    private void addWallLine(int x1, int y1, int x2, int y2) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                if (x >= 0 && y >= 0 && x < width && y < height) walls.add(new Cell(x, y));
            }
        }
    }

    void turn(Heading next) {
        Heading last = turns.isEmpty() ? heading : turns.getLast();
        boolean perpendicular = last.dx * next.dx + last.dy * next.dy == 0;
        if (turns.size() < MAX_BUFFERED_TURNS && perpendicular) turns.addLast(next);
    }

    void step() {
        if (finished || canAdvanceLevel()) return;
        if (!turns.isEmpty()) heading = turns.removeFirst();
        Cell head = body.getFirst();
        Cell next = new Cell(head.x + heading.dx, head.y + heading.dy);
        boolean grow = next.equals(food);
        if (next.x < 0 || next.y < 0 || next.x >= width || next.y >= height
                || walls.contains(next)
                || (body.contains(next) && (grow || !next.equals(body.getLast())))) {
            finished = true;
            return;
        }
        if (!grow) body.removeLast();
        body.addFirst(next);
        if (grow) {
            totalFoodEaten++;
            levelFoodEaten++;
            if (canAdvanceLevel()) {
                levelsCleared++;
                food = null;
            } else {
                placeFood();
            }
        }
    }

    boolean advanceLevel() {
        if (!canAdvanceLevel()) return false;
        loadLevel(levelNumber + 1);
        return true;
    }

    private void placeFood() {
        int free = width * height - body.size() - walls.size();
        if (free <= 0) { food = null; finished = true; return; }
        int index = random.nextInt(free);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = new Cell(x, y);
                if (!body.contains(cell) && !walls.contains(cell) && index-- == 0) { food = cell; return; }
            }
        }
    }

    Cell food() { return food; }
    Set<Cell> walls() { return Collections.unmodifiableSet(walls); }
    int levelNumber() { return levelNumber; }
    int levelFoodEaten() { return levelFoodEaten; }
    boolean canAdvanceLevel() { return multiLevel && !finished && levelNumber < TOTAL_LEVELS && levelFoodEaten >= FOOD_PER_LEVEL; }
    boolean finished() { return finished; }
    boolean won() { return finished && food == null; }
    int foodEaten() { return totalFoodEaten; }
    int score() { return totalFoodEaten * POINTS_PER_FOOD + levelsCleared * LEVEL_CLEAR_BONUS; }
    float interval() { return Math.max(MIN_STEP_INTERVAL, BASE_STEP_INTERVAL - STEP_SPEEDUP_PER_FOOD * totalFoodEaten); }
}
