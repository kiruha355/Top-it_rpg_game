package topit.world;

import org.junit.jupiter.api.Test;
import topit.config.GameConfig;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourtyardMapTest {
    @Test
    void canReachBothPorchesAcrossTheCourtyard() throws IOException {
        World world = courtyard();
        assertTrue(world.canStand(GameConfig.GUIDE_X, GameConfig.GUIDE_Y, GameConfig.PLAYER_HALF_SIZE));
        float x = world.spawnX();
        float y = world.spawnY();
        float[][] route = {
            {1088, 2200}, {1088, 1700}, {1188, 1350}, {1284, 1178},
            {1404, 1242}, {1680, 1010}, {1680, 780}, {1600, 712},
            {GameConfig.COFIX_DOOR_X, GameConfig.COFIX_DOOR_Y - 18}
        };
        for (float[] end : route) {
            checkSegment(world, x, y, end[0], end[1]);
            x = end[0];
            y = end[1];
        }
        assertFalse(world.canStand(x, y + 24, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(world.canStand(1650, 2000, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(world.canStand(220, 1640, GameConfig.PLAYER_HALF_SIZE));
        assertTrue(world.canStand(331, 1640, GameConfig.PLAYER_HALF_SIZE));
        assertTrue(world.canStand(2400, 1000, GameConfig.PLAYER_HALF_SIZE));
    }

    private void checkSegment(World world, float x, float y, float toX, float toY) {
        int steps = (int) Math.ceil(Math.hypot(toX - x, toY - y));
        for (int i = 0; i <= steps; i++) {
            float px = x + (toX - x) * i / steps;
            float py = y + (toY - y) * i / steps;
            assertTrue(world.canStand(px, py, GameConfig.PLAYER_HALF_SIZE), () -> "Blocked at " + px + ", " + py);
        }
    }

    private World courtyard() throws IOException {
        Path path = Path.of("../assets", GameConfig.COURTYARD_WALK_MASK_PATH);
        BufferedImage image = ImageIO.read(path.toFile());
        int cols = image.getWidth();
        int rows = image.getHeight();
        int cell = GameConfig.WALK_MASK_CELL_SIZE;
        boolean[] walkable = new boolean[cols * rows];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                walkable[y * cols + x] = (image.getRGB(x, y) >> 16 & 255) > GameConfig.ALPHA_WALKABLE_THRESHOLD;
            }
        }
        return new World(cols * cell, rows * cell, GameConfig.COURTYARD_SPAWN_X, GameConfig.COURTYARD_SPAWN_Y,
            new WalkMask(cell, cols, rows, walkable));
    }
}
