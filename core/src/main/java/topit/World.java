package topit;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

public class World implements Disposable {
    private static final float SPAWN_X = 1088;
    private static final float SPAWN_Y = 2024;
    private final Texture background = new Texture("maps/mai-courtyard.png");
    private final WalkMask walkMask = new WalkMask("maps/mai-courtyard-walk.png", 4);

    public int width() { return background.getWidth(); }
    public int height() { return background.getHeight(); }
    public float spawnX() { return SPAWN_X; }
    public float spawnY() { return SPAWN_Y; }
    public Texture background() { return background; }
    public boolean canStand(float x, float y, float halfSize) {
        if (x - halfSize < 0 || y - halfSize < 0 || x + halfSize > width() || y + halfSize > height()) return false;
        for (float offsetY = -halfSize; offsetY <= halfSize; offsetY += walkMask.cellSize()) {
            for (float offsetX = -halfSize; offsetX <= halfSize; offsetX += walkMask.cellSize()) {
                if (!walkMask.isWalkable(x + offsetX, y + offsetY)) return false;
            }
        }
        return true;
    }

    @Override public void dispose() { background.dispose(); }
}
