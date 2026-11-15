package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;

public class World implements Disposable {
    enum Location { HALL, COURTYARD }

    private static final String HALL_MAP_PATH = "maps/mai-hall.png";
    private static final String COURTYARD_MAP_PATH = "maps/university-courtyard.png";
    private static final String HALL_WALK_MASK_PATH = "maps/mai-hall-walk.png";
    private static final float HALL_SPAWN_Y = 700f;
    private static final float COURTYARD_SPAWN_Y_RATIO = 0.34f;
    private static final float ARCADE_OFFSET_X = 52f;
    private static final float ARCADE_OFFSET_Y = 15f;

    private final Location location;
    private final Texture background;
    private final Pixmap mask;

    public World(Location location) {
        this.location = location;
        background = new Texture(isHall() ? HALL_MAP_PATH : COURTYARD_MAP_PATH);
        mask = isHall() ? new Pixmap(Gdx.files.internal(HALL_WALK_MASK_PATH)) : null;
    }

    public boolean isHall() { return location == Location.HALL; }

    private final Rectangle[] obstacles = {
        new Rectangle(0, 608, 1536, 416),
        new Rectangle(502, 573, 496, 35),
        new Rectangle(50, 363, 244, 281),
        new Rectangle(1060, 480, 132, 190),
        new Rectangle(1156, 279, 344, 95),
        new Rectangle(1275, 154, 100, 394),
        new Rectangle(1209, 203, 245, 77)
    };
    private final Rectangle body = new Rectangle();

    public int width() { return background.getWidth(); }
    public int height() { return background.getHeight(); }
    public float spawnX() { return width() / 2f; }
    public float spawnY() { return isHall() ? HALL_SPAWN_Y : height() * COURTYARD_SPAWN_Y_RATIO; }
    public float arcadeX() { return spawnX() + ARCADE_OFFSET_X; }
    public float arcadeY() { return spawnY() + ARCADE_OFFSET_Y; }
    public Texture background() { return background; }

    public boolean canStand(float x, float y, float halfSize) {
        if (x - halfSize < 0 || y - halfSize < 0 || x + halfSize > width() || y + halfSize > height()) return false;
        if (isHall()) {
            int cell = width() / mask.getWidth();
            for (int col = (int) ((x - halfSize) / cell); col < Math.ceil((x + halfSize) / cell); col++) {
                for (int row = (int) ((y - halfSize) / cell); row < Math.ceil((y + halfSize) / cell); row++) {
                    int alpha = mask.getPixel(col, mask.getHeight() - 1 - row) >>> GameConstants.ALPHA_BIT_SHIFT;
                    if (alpha < GameConstants.WALK_MASK_ALPHA_THRESHOLD) return false;
                }
            }
            return true;
        }
        body.set(x - halfSize, y - halfSize, halfSize * 2, halfSize * 2);
        for (Rectangle obstacle : obstacles) {
            if (obstacle.overlaps(body)) return false;
        }
        return true;
    }

    @Override public void dispose() { background.dispose(); if (mask != null) mask.dispose(); }
}
