package topit.world;

import org.junit.jupiter.api.Test;
import topit.config.GameConfig;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldAndPlayerTest {
    private World createOpenWorldWithWallAtRight(int width, int height, int blockedStartCol) {
        int cell = 4;
        int cols = width / cell;
        int rows = height / cell;
        boolean[] grid = new boolean[cols * rows];
        Arrays.fill(grid, true);
        for (int r = 0; r < rows; r++) {
            for (int c = blockedStartCol; c < cols; c++) {
                grid[r * cols + c] = false;
            }
        }
        return new World(width, height, 40f, 40f, new WalkMask(cell, cols, rows, grid));
    }

    @Test
    void playerSpawnsAndResetsToWorldSpawn() {
        World world = createOpenWorldWithWallAtRight(200, 200, 40);
        Player player = new Player(world);

        assertEquals(40f, player.x());
        assertEquals(40f, player.y());

        player.move(world, 1f, 0f, 0.2f);
        assertTrue(player.x() > 40f);

        player.reset(world);
        assertEquals(40f, player.x());
        assertEquals(40f, player.y());
    }

    @Test
    void playerSlidesAlongBlockedAxis() {
        World world = createOpenWorldWithWallAtRight(200, 200, 15);
        Player player = new Player(world);
        player.setPosition(60f - GameConfig.PLAYER_HALF_SIZE - 0.5f, 40f);

        float startX = player.x();
        player.move(world, 1f, 1f, 0.2f);

        assertEquals(startX, player.x(), 0.001f);
        assertTrue(player.y() > 40f);
    }

    @Test
    void npcInteractionRadiusCheckIsInclusive() {
        World world = createOpenWorldWithWallAtRight(400, 400, 90);
        Player player = new Player(world);
        player.setPosition(100f, 100f);

        Npc inside = new Npc("a", "A", 100f + GameConfig.NPC_INTERACTION_RADIUS, 100f, "hi", "d", 0xFFFFFF);
        Npc outside = new Npc("b", "B", 100f + GameConfig.NPC_INTERACTION_RADIUS + 1f, 100f, "hi", "d", 0xFFFFFF);

        assertTrue(inside.isNear(player));
        assertFalse(outside.isNear(player));
    }
}
