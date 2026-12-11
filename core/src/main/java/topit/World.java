package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;

public class World implements Disposable {
    enum Location { HALL, COURTYARD }
    private final Location location;
    private final Texture background;
    private final Pixmap mask;

    public World(Location location) {
        this.location = location;
        background = new Texture(isHall() ? "maps/mai-hall.png" : "maps/university-courtyard.png");
        mask = isHall() ? new Pixmap(Gdx.files.internal("maps/mai-hall-walk.png")) : null;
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
    public float spawnY() { return isHall() ? 700 : height() * 0.34f; }
    public float arcadeX() { return spawnX() + 52; }
    public float arcadeY() { return spawnY() + 15; }
    public Texture background() { return background; }

    public boolean canStand(float x, float y, float halfSize) {
        if (x - halfSize < 0 || y - halfSize < 0 || x + halfSize > width() || y + halfSize > height()) return false;
        if (isHall()) {
            int cell = width() / mask.getWidth();
            for (int col = (int) ((x - halfSize) / cell); col < Math.ceil((x + halfSize) / cell); col++) {
                for (int row = (int) ((y - halfSize) / cell); row < Math.ceil((y + halfSize) / cell); row++) {
                    if ((mask.getPixel(col, mask.getHeight() - 1 - row) >>> 24) < 128) return false;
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
