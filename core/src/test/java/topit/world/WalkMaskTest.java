package topit.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalkMaskTest {
    @Test
    void flipsYCoordinateFromTopRowToLibgdxBottomUp() {
        boolean[] grid = {
            false, true,
            true, false
        };
        WalkMask mask = new WalkMask(4, 2, 2, grid);

        assertTrue(mask.isWalkable(1f, 1f));
        assertFalse(mask.isWalkable(5f, 1f));
        assertFalse(mask.isWalkable(1f, 5f));
        assertTrue(mask.isWalkable(5f, 5f));
    }

    @Test
    void rejectsOutOfBoundsCoordinates() {
        boolean[] grid = {true, true, true, true};
        WalkMask mask = new WalkMask(4, 2, 2, grid);

        assertFalse(mask.isWalkable(-0.1f, 2f));
        assertFalse(mask.isWalkable(2f, -0.1f));
        assertFalse(mask.isWalkable(8f, 2f));
        assertFalse(mask.isWalkable(2f, 8f));
    }

    @Test
    void validatesGridDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new WalkMask(4, 2, 2, new boolean[]{true}));
        assertThrows(IllegalArgumentException.class, () -> new WalkMask(0, 1, 1, new boolean[]{true}));
    }
}
