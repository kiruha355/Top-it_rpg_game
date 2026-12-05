package topit.arcade.blocks;

import static topit.config.GameConfig.ARCADE_FIELD_BOTTOM;
import static topit.config.GameConfig.ARCADE_FIELD_LEFT;
import static topit.config.GameConfig.ARCADE_FIELD_RIGHT;
import static topit.config.GameConfig.ARCADE_FIELD_TOP;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import topit.DirectionKey;
import topit.arcade.MiniGame;
import topit.ui.Painter;

public final class BlocksGame implements MiniGame {
    private static final int PASS_LINES = 8;
    private static final float SOFT_DROP_INTERVAL = 0.06f;
    private static final int CELL_GAP = 1;
    private static final int GHOST_INSET = 2;
    private static final int SCORE_OFFSET_Y = 26;
    private static final float SCORE_TEXT_SCALE = 2f;
    private static final float SIDE_TEXT_SCALE = 1.6f;
    private static final int SIDE_PANEL_GAP = 28;
    private static final int PREVIEW_CELL_SIZE = 18;
    private static final int PREVIEW_GRID_SIZE = 4;
    private static final int PREVIEW_PADDING = 10;
    private static final int PREVIEW_BOX_SIZE = PREVIEW_GRID_SIZE * PREVIEW_CELL_SIZE + PREVIEW_PADDING * 2;
    private static final int SIDE_LABEL_GAP = 24;
    private static final int SIDE_STAT_LINE_STEP = 28;

    private static final Color EMPTY = Painter.rgb(35, 44, 58);
    private static final Color GHOST = Painter.rgb(74, 92, 114);
    private static final Color PANEL = Painter.rgb(26, 34, 46);
    private static final Color[] COLORS = {
        Color.CYAN, Color.GOLD, Color.VIOLET, Color.ROYAL, Color.ORANGE, Color.LIME, Color.SALMON
    };
    private final BlocksBoard board = BlocksBoard.shuffled();
    private float fallProgress;

    @Override public void update(float seconds) {
        if (DirectionKey.LEFT.pressed()) board.move(-1);
        if (DirectionKey.RIGHT.pressed()) board.move(1);
        if (DirectionKey.UP.pressed()) board.rotate();
        if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            board.drop();
            fallProgress = 0;
            return;
        }
        float interval = DirectionKey.DOWN.held() ? SOFT_DROP_INTERVAL : board.fallInterval();
        fallProgress += seconds / interval;
        while (fallProgress >= 1 && !board.finished()) {
            board.fall();
            fallProgress--;
        }
    }

    @Override public void draw(Painter p) {
        int cell = (ARCADE_FIELD_TOP - ARCADE_FIELD_BOTTOM) / BlocksBoard.HEIGHT;
        int boardWidth = cell * BlocksBoard.WIDTH;
        int boardHeight = cell * BlocksBoard.HEIGHT;
        int left = (ARCADE_FIELD_LEFT + ARCADE_FIELD_RIGHT - boardWidth) / 2;
        int bottom = (ARCADE_FIELD_TOP + ARCADE_FIELD_BOTTOM - boardHeight) / 2;
        p.text("Очки: " + board.score(), left, ARCADE_FIELD_TOP + SCORE_OFFSET_Y, SCORE_TEXT_SCALE);
        int ghostY = board.dropY();
        for (int row = 0; row < BlocksBoard.HEIGHT; row++) {
            for (int col = 0; col < BlocksBoard.WIDTH; col++) {
                int cellX = left + col * cell;
                int cellY = bottom + (BlocksBoard.HEIGHT - 1 - row) * cell;
                Tetromino piece = board.at(col, row);
                Color color = piece == null ? EMPTY : COLORS[piece.ordinal()];
                p.fillRect(cellX, cellY, cell - CELL_GAP, cell - CELL_GAP, color);
                if (piece == null && board.isGhostCell(col, row, ghostY)) {
                    p.fillRect(
                        cellX + GHOST_INSET,
                        cellY + GHOST_INSET,
                        cell - CELL_GAP - GHOST_INSET * 2,
                        cell - CELL_GAP - GHOST_INSET * 2,
                        GHOST
                    );
                }
            }
        }
        drawSidePanel(p, left + boardWidth + SIDE_PANEL_GAP, bottom + boardHeight);
    }

    private void drawSidePanel(Painter p, int x, int top) {
        p.text("Далее:", x, top, SIDE_TEXT_SCALE);
        int boxBottom = top - SIDE_LABEL_GAP - PREVIEW_BOX_SIZE;
        p.fillRect(x, boxBottom, PREVIEW_BOX_SIZE, PREVIEW_BOX_SIZE, PANEL);
        Tetromino next = board.nextPiece();
        if (next != null) {
            int offset = (PREVIEW_GRID_SIZE - next.size) * PREVIEW_CELL_SIZE / 2;
            Color color = COLORS[next.ordinal()];
            for (int row = 0; row < next.size; row++) {
                for (int col = 0; col < next.size; col++) {
                    if (next.contains(0, col, row)) {
                        int px = x + PREVIEW_PADDING + offset + col * PREVIEW_CELL_SIZE;
                        int py = boxBottom + PREVIEW_PADDING + offset + (next.size - 1 - row) * PREVIEW_CELL_SIZE;
                        p.fillRect(px, py, PREVIEW_CELL_SIZE - CELL_GAP, PREVIEW_CELL_SIZE - CELL_GAP, color);
                    }
                }
            }
        }
        int statsTop = boxBottom - SIDE_LABEL_GAP;
        p.text("Линии: " + board.linesCleared(), x, statsTop, SIDE_TEXT_SCALE);
        p.text("Уровень: " + board.level(), x, statsTop - SIDE_STAT_LINE_STEP, SIDE_TEXT_SCALE);
        if (board.finished()) {
            p.text("Игра окончена", x, statsTop - SIDE_STAT_LINE_STEP * 2, SIDE_TEXT_SCALE, Color.SALMON);
        }
    }

    @Override public boolean finished() { return board.finished(); }
    @Override public boolean trialPassed() { return board.linesCleared() >= 1; }
    @Override public boolean passed() { return board.linesCleared() >= PASS_LINES; }
    @Override public int score() { return (int) board.score(); }
    @Override public boolean tracksScore() { return true; }
}
