package topit.world;

import org.junit.jupiter.api.Test;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.LostStone;
import topit.game.StorySetup;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourtyardMapTest {
    @Test
    void sixCharactersShareThreeLocationsAndAllFiveNpcsCanTalk() throws IOException {
        World courtyard = loadWorld(GameConfig.COURTYARD_WALK_MASK_PATH,
            GameConfig.COURTYARD_SPAWN_X, GameConfig.COURTYARD_SPAWN_Y);
        World hall = loadWorld(GameConfig.HALL_WALK_MASK_PATH, GameConfig.HALL_SPAWN_X, GameConfig.HALL_SPAWN_Y);
        World cafe = loadWorld(GameConfig.COFIX_WALK_MASK_PATH, GameConfig.COFIX_SPAWN_X, GameConfig.COFIX_SPAWN_Y);
        GameSession session = StorySetup.createSession(courtyard, hall, cafe);
        Set<String> sprites = new HashSet<>();
        sprites.add(GameConfig.STUDENT_SPRITE_PATH);
        for (World location : List.of(courtyard, hall, cafe)) {
            session.changeWorld(location, location.spawnX(), location.spawnY());
            assertEquals(location == courtyard ? 1 : 2, session.npcs().size());
            for (Npc npc : session.npcs()) {
                assertTrue(sprites.add(npc.spritePath()));
                assertTrue(location.canStand(npc.x(), npc.y(), GameConfig.PLAYER_HALF_SIZE), npc.id());
                float approachX = npc.x() + (npc.x() < location.width() / 2f ? 60 : -60);
                assertTrue(location.canStand(approachX, npc.y(), GameConfig.PLAYER_HALF_SIZE), npc.id());
                session.player().setPosition(approachX, npc.y());
                assertEquals(npc, session.findNearestInteractableNpc());
                assertTrue(session.startDialogue(npc));
                assertEquals(npc.name(), session.activeDialogue().currentLine().speaker());
                session.closeDialogue();
            }
        }
        assertEquals(6, sprites.size());
        for (String sprite : sprites) {
            assertTrue(Path.of("../assets", sprite).toFile().isFile(), sprite);
        }
        session.changeWorld(hall, GameConfig.HALL_ARCADE_X, GameConfig.HALL_ARCADE_Y - 60);
        assertNull(session.findNearestInteractableNpc());
        session.changeWorld(cafe, cafe.spawnX(), cafe.spawnY());
        assertNull(session.findNearestInteractableNpc());
    }

    @Test
    void canReachBothPorchesAcrossTheCourtyard() throws IOException {
        World world = loadWorld(GameConfig.COURTYARD_WALK_MASK_PATH,
            GameConfig.COURTYARD_SPAWN_X, GameConfig.COURTYARD_SPAWN_Y);
        assertTrue(world.canStand(GameConfig.GUIDE_X, GameConfig.GUIDE_Y, GameConfig.PLAYER_HALF_SIZE));
        checkSegment(world, world.spawnX(), world.spawnY(), 480, 1880);
        checkSegment(world, 480, 1880, 480, LostStone.Y);
        checkSegment(world, 480, LostStone.Y, LostStone.X + 22, LostStone.Y);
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

    @Test
    void canWalkFromCofixDoorToCounterAndAroundTheTable() throws IOException {
        World cafe = loadWorld(GameConfig.COFIX_WALK_MASK_PATH, GameConfig.COFIX_SPAWN_X, GameConfig.COFIX_SPAWN_Y);
        checkSegment(cafe, cafe.spawnX(), cafe.spawnY(), 458, 58);
        checkSegment(cafe, 458, 58, 458, 276);
        checkSegment(cafe, 458, 276, 193, 276);
        checkSegment(cafe, 193, 276, 193, 103);
        checkSegment(cafe, 193, 103, 400, 103);
        checkSegment(cafe, 400, 103, cafe.spawnX(), cafe.spawnY());
        assertFalse(cafe.canStand(458, 314, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(cafe.canStand(301, 196, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(cafe.canStand(156, 185, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(cafe.canStand(400, 20, GameConfig.PLAYER_HALF_SIZE));
    }

    @Test
    void canReachHallLandingsArcadeAndDoors() throws IOException {
        World hall = loadWorld(GameConfig.HALL_WALK_MASK_PATH, GameConfig.HALL_SPAWN_X, GameConfig.HALL_SPAWN_Y);
        assertTrue(hall.canStand(GameConfig.HALL_GUARD_X, GameConfig.HALL_GUARD_Y, GameConfig.PLAYER_HALF_SIZE));
        checkSegment(hall, hall.spawnX(), hall.spawnY(), 626, 1196);
        checkSegment(hall, 626, 660, GameConfig.HALL_ARCADE_X, 660);
        checkSegment(hall, 626, 660, 240, 660);
        checkSegment(hall, 240, 660, 240, 1010);
        checkSegment(hall, 626, 835, 994, 835);
        checkSegment(hall, 994, 835, 994, 1010);
        checkSegment(hall, hall.spawnX(), hall.spawnY(), 472, 366);
        checkSegment(hall, 472, 366, 472, 204);
        checkSegment(hall, 356, 204, 896, 204);
        checkSegment(hall, 782, 204, 782, 366);
        assertFalse(hall.canStand(626, 280, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(hall.canStand(400, 305, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(hall.canStand(240, 456, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(hall.canStand(1100, 705, GameConfig.PLAYER_HALF_SIZE));
        assertFalse(hall.canStand(GameConfig.HALL_ARCADE_X, GameConfig.HALL_ARCADE_Y, GameConfig.PLAYER_HALF_SIZE));
    }

    private void checkSegment(World world, float x, float y, float toX, float toY) {
        int steps = (int) Math.ceil(Math.hypot(toX - x, toY - y));
        for (int i = 0; i <= steps; i++) {
            float px = x + (toX - x) * i / steps;
            float py = y + (toY - y) * i / steps;
            assertTrue(world.canStand(px, py, GameConfig.PLAYER_HALF_SIZE), () -> "Blocked at " + px + ", " + py);
        }
    }

    private World loadWorld(String maskPath, float spawnX, float spawnY) throws IOException {
        Path path = Path.of("../assets", maskPath);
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
        return new World(cols * cell, rows * cell, spawnX, spawnY, new WalkMask(cell, cols, rows, walkable));
    }
}
