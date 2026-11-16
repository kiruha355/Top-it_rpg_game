package topit.world;

import java.util.Objects;

public class World {
    private final int width;
    private final int height;
    private final float spawnX;
    private final float spawnY;
    private final WalkMask walkMask;

    public World(int width, int height, float spawnX, float spawnY, WalkMask walkMask) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.walkMask = Objects.requireNonNull(walkMask, "walkMask");
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public float spawnX() {
        return spawnX;
    }

    public float spawnY() {
        return spawnY;
    }

    public boolean canStand(float x, float y, float halfSize) {
        if (x - halfSize < 0 || y - halfSize < 0 || x + halfSize > width || y + halfSize > height) {
            return false;
        }
        for (float offsetY = -halfSize; offsetY <= halfSize; offsetY += walkMask.cellSize()) {
            for (float offsetX = -halfSize; offsetX <= halfSize; offsetX += walkMask.cellSize()) {
                if (!walkMask.isWalkable(x + offsetX, y + offsetY)) {
                    return false;
                }
            }
        }
        return walkMask.isWalkable(x + halfSize, y + halfSize)
            && walkMask.isWalkable(x - halfSize, y + halfSize)
            && walkMask.isWalkable(x + halfSize, y - halfSize)
            && walkMask.isWalkable(x - halfSize, y - halfSize);
    }
}
