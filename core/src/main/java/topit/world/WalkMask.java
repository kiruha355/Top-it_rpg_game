package topit.world;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import java.util.Objects;
import topit.config.GameConfig;

public class WalkMask {
    private final int cellSize;
    private final int columns;
    private final int rows;
    private final boolean[] walkable;

    public WalkMask(int cellSize, int columns, int rows, boolean[] walkable) {
        if (cellSize <= 0 || columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException("WalkMask dimensions must be positive");
        }
        Objects.requireNonNull(walkable, "walkable");
        if (walkable.length != columns * rows) {
            throw new IllegalArgumentException("Walkable array length mismatch");
        }
        this.cellSize = cellSize;
        this.columns = columns;
        this.rows = rows;
        this.walkable = walkable.clone();
    }

    public static WalkMask load(FileHandle file, int cellSize) {
        Pixmap pixmap = new Pixmap(file);
        try {
            return fromPixmap(pixmap, cellSize);
        } finally {
            pixmap.dispose();
        }
    }

    public static WalkMask fromPixmap(Pixmap pixmap, int cellSize) {
        int columns = pixmap.getWidth();
        int rows = pixmap.getHeight();
        boolean[] walkable = new boolean[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                walkable[row * columns + column] =
                    (pixmap.getPixel(column, row) >>> 24) > GameConfig.ALPHA_WALKABLE_THRESHOLD;
            }
        }
        return new WalkMask(cellSize, columns, rows, walkable);
    }

    public int cellSize() {
        return cellSize;
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    public boolean isWalkable(float x, float y) {
        if (x < 0 || y < 0) {
            return false;
        }
        int column = (int) (x / cellSize);
        int row = rows - 1 - (int) (y / cellSize);
        if (column < 0 || row < 0 || column >= columns || row >= rows) {
            return false;
        }
        return walkable[row * columns + column];
    }
}
