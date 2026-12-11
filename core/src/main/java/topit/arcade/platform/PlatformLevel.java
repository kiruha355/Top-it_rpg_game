package topit.arcade.platform;

import static topit.GameConstants.*;

import java.util.List;

final class PlatformLevel {
    record Ledge(int left, int right, int top) {}

    static final List<Ledge> LEDGES = List.of(
        new Ledge(FIELD_LEFT, 167, 120), new Ledge(228, 319, 171),
        new Ledge(375, 500, 224), new Ledge(554, 642, 202),
        new Ledge(689, FIELD_RIGHT, 256)
    );
    static final int SIZE = 18;
    static final int FLAG_X = 742;

    private static final float SPEED = 245;
    private static final float GROUND_ACCEL = 1500, AIR_ACCEL = 850;
    private static final float GROUND_BRAKE = 1900, AIR_BRAKE = 650;
    private static final float RELEASE_SPEED = 175;
    private static final float GRAVITY = 1000;
    private static final float JUMP_SPEED = 420;
    private static final float MAX_STEP = 1f / 120;

    private float x = 56;
    private float y = LEDGES.get(0).top();
    private float verticalSpeed, horizontalSpeed;
    private Ledge support = LEDGES.get(0);

    float x() { return x; }
    float y() { return y; }
    boolean won() { return support == LEDGES.get(LEDGES.size() - 1) && x + SIZE >= FLAG_X; }
    boolean finished() { return won() || y + SIZE <= FIELD_BOTTOM; }

    void update(float seconds, int direction, boolean jump, boolean held) {
        if (finished()) return;
        if (jump && support != null) {
            verticalSpeed = JUMP_SPEED;
            support = null;
        }
        if (!held && verticalSpeed > RELEASE_SPEED) verticalSpeed = RELEASE_SPEED;
        while (seconds > 0 && !finished()) {
            float step = Math.min(seconds, MAX_STEP);
            advance(step, direction);
            seconds -= step;
        }
    }

    private void advance(float dt, int direction) {
        float target = direction * SPEED;
        float rate = support == null ? AIR_ACCEL : GROUND_ACCEL;
        if (direction == 0) rate = support == null ? AIR_BRAKE : GROUND_BRAKE;
        float change = Math.min(Math.abs(target - horizontalSpeed), rate * dt);
        horizontalSpeed += Math.signum(target - horizontalSpeed) * change;
        x = Math.max(FIELD_LEFT, Math.min(FIELD_RIGHT - SIZE, x + horizontalSpeed * dt));
        if (x == FIELD_LEFT || x == FIELD_RIGHT - SIZE) horizontalSpeed = 0;
        float oldY = y;
        y += verticalSpeed * dt - GRAVITY * dt * dt / 2;
        verticalSpeed -= GRAVITY * dt;
        support = null;
        if (verticalSpeed > 0) return;
        for (Ledge ledge : LEDGES) {
            boolean overlaps = x < ledge.right() && x + SIZE > ledge.left();
            if (overlaps && oldY >= ledge.top() && y <= ledge.top()) {
                y = ledge.top();
                verticalSpeed = 0;
                support = ledge;
                return;
            }
        }
    }
}
