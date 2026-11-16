package topit.arcade.chamber;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ChamberTest {
    private static final float FRAME = 1f / 60;

    @Test public void patrolIsSmoothAndWarningLocksAimBeforeFiring() {
        Chamber room = new Chamber();
        Chamber.Keeper first = room.keepers.get(0);
        float start = first.pos.x;
        room.update(FRAME, 0, 0, first.pos, false, false);
        assertEquals(28 * FRAME, first.pos.x - start, 0.001f);
        while (!first.warning()) room.update(FRAME, 0, 0, first.pos, false, false);
        Vector2 direction = first.aim.cpy(), position = first.pos.cpy();
        assertTrue(room.orbs.isEmpty());
        for (int i = 0; i < 32; i++) room.update(FRAME, 1, 0, first.pos, false, false);
        assertEquals(position, first.pos);
        assertEquals(direction, first.aim);
        assertTrue(room.orbs.isEmpty());
        for (int i = 0; i < 10; i++) room.update(FRAME, 0, 0, first.pos, false, false);
        assertTrue(room.orbs.stream().anyMatch(orb -> orb.velocity().cpy().nor().epsilonEquals(direction, 0.001f)));
    }

    @Test public void rollEvadesAHitButCannotBeChainedDuringRecovery() {
        Chamber room = new Chamber();
        Vector2 target = room.keepers.get(1).pos;
        incoming(room);
        room.update(FRAME, 1, 0, target, false, true);
        assertEquals(3, room.health);
        for (int i = 0; i < 18; i++) room.update(FRAME, 0, 0, target, false, false);
        incoming(room);
        room.update(FRAME, 0, 0, target, false, true);
        assertEquals(0, room.rollTime, 0);
        assertEquals(2, room.health);
        incoming(room);
        room.update(FRAME, 0, 0, target, false, false);
        assertEquals(2, room.health);
    }

    private static void incoming(Chamber room) {
        room.orbs.add(new Chamber.Orb(room.player.cpy(), new Vector2(0,-120), false));
    }

    @Test public void pillarStopsThePlayerAndBothKindsOfOrb() {
        Chamber room = new Chamber();
        room.player.set(257, 180);
        Vector2 target = new Vector2(257, 360);
        room.orbs.add(new Chamber.Orb(new Vector2(257,290), new Vector2(0,-120), false));
        for (int i = 0; i < 50; i++) room.update(FRAME, 0, 1, target, true, false);
        assertTrue(room.player.y > 215 && room.player.y <= 221);
        assertEquals(3, room.health);
        assertTrue(room.orbs.stream().noneMatch(orb -> !orb.friendly() || orb.pos().y > 230));
    }

    @Test public void roomCanBeClearedThroughOrdinaryMovementAndFire() {
        Chamber room = new Chamber();
        for (int i = 0; i < 900 && !room.finished(); i++) {
            Chamber.Keeper closest = room.keepers.get(0);
            for (Chamber.Keeper enemy : room.keepers) {
                if (room.player.dst2(enemy.pos) < room.player.dst2(closest.pos)) closest = enemy;
            }
            room.update(FRAME, 0, room.player.y < 321 ? 1 : 0, closest.pos, true, false);
        }
        assertTrue(room.finished());
        assertTrue(room.keepers.isEmpty());
        assertEquals(Chamber.INITIAL_KEEPER_COUNT, room.defeatedKeepers());
        assertTrue(room.health > 0);
        assertTrue(room.score() >= 350);
    }
}
