package topit.arcade.blocks;

import static topit.GameConstants.*;

import topit.DirectionKey;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import topit.Painter;
import topit.arcade.MiniGame;

public final class BlocksGame implements MiniGame {
    private static final Color EMPTY = Painter.rgb(35, 44, 58);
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
        float interval = DirectionKey.DOWN.held() ? 0.06f : 0.65f;
        fallProgress += seconds / interval;
        while (fallProgress >= 1 && !board.finished()) {
            board.fall();
            fallProgress--;
        }
    }

    @Override public void draw(Painter p) {
        int cell = (FIELD_TOP - FIELD_BOTTOM) / BlocksBoard.HEIGHT;
        int left = (FIELD_LEFT + FIELD_RIGHT - cell * BlocksBoard.WIDTH) / 2;
        int bottom = (FIELD_TOP + FIELD_BOTTOM - cell * BlocksBoard.HEIGHT) / 2;
        p.text("Очки: " + board.score(), left, FIELD_TOP + 26, 2);
        for (int row = 0; row < BlocksBoard.HEIGHT; row++) {
            for (int col = 0; col < BlocksBoard.WIDTH; col++) {
                Tetromino piece = board.at(col, row);
                Color color = piece == null ? EMPTY : COLORS[piece.ordinal()];
                p.fillRect(left + col * cell, bottom + (BlocksBoard.HEIGHT - 1 - row) * cell,
                        cell - 1, cell - 1, color);
            }
        }
    }

    @Override public boolean finished() { return board.finished(); }
}
