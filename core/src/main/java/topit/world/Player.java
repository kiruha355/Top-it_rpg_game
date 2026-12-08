package topit.world;

import topit.config.GameConfig;

public class Player {
    private float x;
    private float y;

    public Player(World world) {
        reset(world);
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void move(World world, float dx, float dy, float seconds) {
        float length = (float) Math.hypot(dx, dy);
        if (length == 0 || seconds <= 0) {
            return;
        }
        float stepX = dx / length * GameConfig.PLAYER_SPEED * seconds;
        float stepY = dy / length * GameConfig.PLAYER_SPEED * seconds;
        if (world.canStand(x + stepX, y, GameConfig.PLAYER_HALF_SIZE)) {
            x += stepX;
        }
        if (world.canStand(x, y + stepY, GameConfig.PLAYER_HALF_SIZE)) {
            y += stepY;
        }
    }

    public void reset(World world) {
        x = world.spawnX();
        y = world.spawnY();
    }
}
