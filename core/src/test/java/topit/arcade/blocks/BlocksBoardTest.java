package topit.arcade.blocks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BlocksBoardTest {
    @Test public void twoRowsClearTogetherAndStackAboveThemFalls() {
        BlocksBoard board = new BlocksBoard(() -> Tetromino.O);
        dropSquare(board, 0);
        dropSquare(board, 0);
        for (int x = 2; x <= 8; x += 2) dropSquare(board, x);

        assertEquals(300, board.score());
        for (int row = 2; row < BlocksBoard.HEIGHT; row++) {
            for (int x = 0; x < BlocksBoard.WIDTH; x++) {
                Tetromino expected = row >= 18 && x < 2 ? Tetromino.O : null;
                assertEquals(expected, board.at(x, row));
            }
        }
    }

    @Test public void fourRowsScoreEightHundredEachTime() {
        BlocksBoard board = new BlocksBoard(() -> Tetromino.I);
        for (int batch = 1; batch <= 2; batch++) {
            for (int column = 0; column < BlocksBoard.WIDTH; column++) {
                board.rotate();
                for (int i = 0; i < BlocksBoard.WIDTH; i++) board.move(-1);
                for (int i = 0; i < column; i++) board.move(1);
                board.drop();
            }
            assertEquals(800 * batch, board.score());
        }
    }

    @Test public void turningAgainstWallKeepsTheLastValidOrientation() {
        BlocksBoard board = new BlocksBoard(() -> Tetromino.I);
        board.rotate();
        for (int i = 0; i < 10; i++) board.move(-1);
        board.rotate();
        board.drop();
        for (int row = 16; row < 20; row++) assertEquals(Tetromino.I, board.at(0, row));
    }

    @Test public void blockedSpawnEndsTheGameAndPreservesStack() {
        BlocksBoard board = new BlocksBoard(() -> Tetromino.O);
        for (int i = 0; i < 10; i++) {
            assertFalse(board.finished());
            board.drop();
        }
        assertTrue(board.finished());
        assertEquals(0, board.score());
        for (int row = 0; row < BlocksBoard.HEIGHT; row++) {
            assertEquals(Tetromino.O, board.at(4, row));
            assertEquals(Tetromino.O, board.at(5, row));
        }
    }

    @Test public void nextPieceGhostPositionAndLevelSpeedupWorkTogether() {
        BlocksBoard board = new BlocksBoard(() -> Tetromino.I);
        assertEquals(Tetromino.I, board.nextPiece());
        assertEquals(1, board.level());
        float initialInterval = board.fallInterval();
        assertEquals(BlocksBoard.HEIGHT - 2, board.dropY());
        assertTrue(board.isGhostCell(3, BlocksBoard.HEIGHT - 1));

        for (int batch = 1; batch <= 2; batch++) {
            for (int column = 0; column < BlocksBoard.WIDTH; column++) {
                board.rotate();
                for (int i = 0; i < BlocksBoard.WIDTH; i++) board.move(-1);
                for (int i = 0; i < column; i++) board.move(1);
                board.drop();
            }
        }
        assertEquals(8, board.linesCleared());
        assertEquals(2, board.level());
        assertTrue(board.fallInterval() < initialInterval);
    }

    private static void dropSquare(BlocksBoard board, int targetX) {
        int distance = targetX - 4;
        for (int i = 0; i < Math.abs(distance); i++) board.move(Integer.signum(distance));
        board.drop();
    }
}
