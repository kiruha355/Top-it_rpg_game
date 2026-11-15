package topit.arcade.blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

final class BlocksBoard {
    static final int WIDTH = 10;
    static final int HEIGHT = 20;
    static final int LINES_PER_LEVEL = 5;
    static final float BASE_FALL_INTERVAL = 0.65f;
    static final float MIN_FALL_INTERVAL = 0.14f;
    static final float LEVEL_SPEEDUP_STEP = 0.06f;
    private static final int[] LINE_CLEAR_POINTS = {0, 100, 300, 500, 800};

    private final Tetromino[][] cells = new Tetromino[HEIGHT][WIDTH];
    private final Supplier<Tetromino> next;
    private Tetromino piece;
    private Tetromino upcoming;
    private int x, y, turn;
    private long score;
    private int linesCleared;
    private boolean finished;

    BlocksBoard(Supplier<Tetromino> next) {
        this.next = next;
        this.upcoming = next.get();
        spawn();
    }

    static BlocksBoard shuffled() {
        List<Tetromino> bag = new ArrayList<>();
        return new BlocksBoard(() -> {
            if (bag.isEmpty()) {
                Collections.addAll(bag, Tetromino.values());
                Collections.shuffle(bag);
            }
            return bag.remove(bag.size() - 1);
        });
    }

    long score() { return score; }
    int linesCleared() { return linesCleared; }
    int level() { return 1 + linesCleared / LINES_PER_LEVEL; }
    float fallInterval() { return Math.max(MIN_FALL_INTERVAL, BASE_FALL_INTERVAL - (level() - 1) * LEVEL_SPEEDUP_STEP); }
    Tetromino nextPiece() { return upcoming; }
    boolean finished() { return finished; }

    Tetromino at(int column, int row) {
        if (!finished && piece.contains(turn, column - x, row - y)) return piece;
        return cells[row][column];
    }

    int dropY() {
        if (finished) return y;
        int landingY = y;
        while (fits(x, landingY + 1, turn)) landingY++;
        return landingY;
    }

    boolean isGhostCell(int column, int row) {
        return isGhostCell(column, row, dropY());
    }

    boolean isGhostCell(int column, int row, int landingY) {
        if (finished || landingY == y) return false;
        return piece.contains(turn, column - x, row - landingY)
                && !piece.contains(turn, column - x, row - y)
                && cells[row][column] == null;
    }

    void move(int direction) {
        if (!finished && fits(x + direction, y, turn)) x += direction;
    }

    void rotate() {
        int nextTurn = (turn + 1) % Tetromino.ROTATION_COUNT;
        if (!finished && fits(x, y, nextTurn)) turn = nextTurn;
    }

    void fall() {
        if (finished) return;
        if (fits(x, y + 1, turn)) y++;
        else lock();
    }

    void drop() {
        if (finished) return;
        y = dropY();
        lock();
    }

    private boolean fits(int left, int top, int rotation) {
        for (int dy = 0; dy < piece.size; dy++) {
            for (int dx = 0; dx < piece.size; dx++) {
                if (!piece.contains(rotation, dx, dy)) continue;
                int col = left + dx;
                int row = top + dy;
                if (col < 0 || col >= WIDTH || row < 0 || row >= HEIGHT || cells[row][col] != null) {
                    return false;
                }
            }
        }
        return true;
    }

    private void lock() {
        for (int dy = 0; dy < piece.size; dy++) {
            for (int dx = 0; dx < piece.size; dx++) {
                if (piece.contains(turn, dx, dy)) cells[y + dy][x + dx] = piece;
            }
        }
        clearRows();
        spawn();
    }

    private void clearRows() {
        int cleared = 0;
        int write = HEIGHT - 1;
        for (int read = HEIGHT - 1; read >= 0; read--) {
            if (Arrays.asList(cells[read]).contains(null)) {
                if (write != read) System.arraycopy(cells[read], 0, cells[write], 0, WIDTH);
                write--;
            } else {
                cleared++;
            }
        }
        linesCleared += cleared;
        score += LINE_CLEAR_POINTS[cleared];
        while (write >= 0) Arrays.fill(cells[write--], null);
    }

    private void spawn() {
        piece = upcoming;
        upcoming = next.get();
        x = (WIDTH - piece.size) / 2;
        y = 0;
        turn = 0;
        finished = !fits(x, y, turn);
    }
}
