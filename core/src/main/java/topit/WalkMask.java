package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;

public class WalkMask {
    private final int cellSize;
    private final int columns;
    private final int rows;
    private final boolean[] walkable;

    public WalkMask(String path, int cellSize) {
        this.cellSize = cellSize;
        Pixmap pixmap = new Pixmap(Gdx.files.internal(path));
        columns = pixmap.getWidth();
        rows = pixmap.getHeight();
        walkable = new boolean[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                walkable[row * columns + column] = pixmap.getPixel(column, row) >>> 24 > 127;
            }
        }
        pixmap.dispose();
    }

    public int cellSize() { return cellSize; }

    public boolean isWalkable(float x, float y) {
        int column = (int) (x / cellSize);
        int row = rows - 1 - (int) (y / cellSize);
        if (column < 0 || row < 0 || column >= columns || row >= rows) return false;
        return walkable[row * columns + column];
    }
}
