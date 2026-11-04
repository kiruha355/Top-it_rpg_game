package topit.arcade.platform;

import static topit.GameConstants.*;

import topit.DirectionKey;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import topit.Painter;
import topit.arcade.MiniGame;

public final class PlatformGame implements MiniGame {
    private static final Color LEDGE = Painter.rgb(77, 95, 116);
    private static final Color EDGE = Painter.rgb(170, 192, 198);
    private static final Color PLAYER = Painter.rgb(255, 195, 106);
    private static final Color FLAG = Painter.rgb(107, 221, 154);
    private final PlatformLevel level = new PlatformLevel();

    @Override public void update(float seconds) {
        boolean left = DirectionKey.LEFT.held();
        boolean right = DirectionKey.RIGHT.held();
        boolean jump = Gdx.input.isKeyJustPressed(Keys.SPACE) || DirectionKey.UP.pressed();
        boolean held = DirectionKey.UP.held() || Gdx.input.isKeyPressed(Keys.SPACE);
        level.update(seconds, Boolean.compare(right, left), jump, held);
    }

    @Override public void draw(Painter p) {
        for (PlatformLevel.Ledge ledge : PlatformLevel.LEDGES) {
            int width = ledge.right() - ledge.left();
            p.fillRect(ledge.left(), ledge.top() - 10, width, 10, LEDGE);
            p.fillRect(ledge.left(), ledge.top() - 3, width, 3, EDGE);
        }
        int lastTop = PlatformLevel.LEDGES.get(PlatformLevel.LEDGES.size() - 1).top();
        p.fillRect(PlatformLevel.FLAG_X, lastTop, 3, 42, EDGE);
        p.fillRect(PlatformLevel.FLAG_X + 3, lastTop + 29, 18, 13, FLAG);
        float bottom = Math.max(level.y(), FIELD_BOTTOM);
        float height = level.y() + PlatformLevel.SIZE - bottom;
        if (height > 0) p.fillRect(level.x(), bottom, PlatformLevel.SIZE, height, PLAYER);
    }

    @Override public boolean finished() { return level.finished(); }
}
