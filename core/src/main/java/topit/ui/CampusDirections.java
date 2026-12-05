package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import topit.game.FirstDay;
import topit.config.GameConfig;
import topit.world.Player;

final class CampusDirections {
    private static final Vector2[] PATH = {
        new Vector2(1088, 2200), new Vector2(1088, 1700), new Vector2(1188, 1350),
        new Vector2(1284, 1178), new Vector2(1404, 1242), new Vector2(1680, 1010),
        new Vector2(1680, 780), new Vector2(1600, 712), new Vector2(1548, 704)
    };
    private final Vector2 closest = new Vector2();
    private final Vector2 segment = new Vector2();
    private final Vector2 direction = new Vector2();

    void draw(Painter painter, FirstDay day, Player player) {
        if (day.finished()) return;
        float px = player.x();
        float py = player.y();
        int step = day.towardsCafe() ? 1 : -1;
        int end = step == 1 ? PATH.length - 1 : 0;
        if ("guide".equals(day.targetId())) {
            direction.set(GameConfig.GUIDE_X, GameConfig.GUIDE_Y).sub(px, py);
            if (direction.len() <= GameConfig.NPC_INTERACTION_RADIUS) return;
        } else {
            if (PATH[end].dst(px, py) <= 32) return;
            int next = closestSegmentEnd(px, py, step);
            if (next != end && PATH[next].dst(px, py) < 38) next += step;
            direction.set(PATH[next]).sub(px, py);
        }
        direction.nor();
        int x = Math.round(px + direction.x * 54);
        int y = Math.round(py + 10 + direction.y * 54);
        arrow(painter, x, y, 7, Color.BLACK);
        arrow(painter, x, y, 4, Color.GOLD);
    }

    private int closestSegmentEnd(float x, float y, int step) {
        float best = Float.MAX_VALUE;
        int next = 0;
        for (int i = 1; i < PATH.length; i++) {
            Vector2 start = PATH[i - 1];
            segment.set(PATH[i]).sub(start);
            float t = closest.set(x, y).sub(start).dot(segment) / segment.len2();
            closest.set(start).mulAdd(segment, Math.max(0, Math.min(1, t)));
            float distance = closest.dst2(x, y);
            if (distance < best) {
                best = distance;
                next = step == 1 ? i : i - 1;
            }
        }
        return next;
    }

    private void arrow(Painter painter, int x, int y, int size, Color color) {
        for (int i = -4; i <= 4; i++) {
            float forward = 5 - 2 * Math.abs(i);
            int dx = Math.round(direction.x * forward - direction.y * 2 * i);
            int dy = Math.round(direction.y * forward + direction.x * 2 * i);
            painter.fillRect(x + dx - size / 2, y + dy - size / 2, size, size, color);
        }
    }
}
