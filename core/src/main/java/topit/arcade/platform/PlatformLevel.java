package topit.arcade.platform;

import static topit.config.GameConfig.ARCADE_FIELD_BOTTOM;
import static topit.config.GameConfig.ARCADE_FIELD_LEFT;
import static topit.config.GameConfig.ARCADE_FIELD_RIGHT;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class PlatformLevel {
    static final class Ledge {
        private final int left;
        private final int right;
        private final int top;

        Ledge(int left, int right, int top) {
            this.left = left;
            this.right = right;
            this.top = top;
        }

        int left() { return left; }
        int right() { return right; }
        int top() { return top; }
    }

    static final List<Ledge> LEDGES = Collections.unmodifiableList(Arrays.asList(
        new Ledge(ARCADE_FIELD_LEFT, 167, 120), new Ledge(228, 319, 171),
        new Ledge(375, 500, 224), new Ledge(554, 642, 202),
        new Ledge(689, ARCADE_FIELD_RIGHT, 256)
    ));
    static final int SIZE = 18;
    static final int FLAG_X = 742;
    static final float COYOTE_TIME = 0.09f;
    static final float JUMP_BUFFER_TIME = 0.10f;

    private static final float START_X = 56f;
    private static final float SPEED = 245f;
    private static final float GROUND_ACCEL = 1500f;
    private static final float AIR_ACCEL = 850f;
    private static final float GROUND_BRAKE = 1900f;
    private static final float AIR_BRAKE = 650f;
    private static final float RELEASE_SPEED = 175f;
    private static final float GRAVITY = 1000f;
    private static final float HALF_GRAVITY_FACTOR = 0.5f;
    private static final float JUMP_SPEED = 420f;
    private static final float MAX_STEP = 1f / 120f;
    private static final int BASE_WIN_SCORE = 1000;
    private static final int TIME_PENALTY_PER_SECOND = 40;
    private static final int MIN_WIN_SCORE = 100;

    private float x = START_X;
    private float y = LEDGES.get(0).top();
    private float verticalSpeed, horizontalSpeed;
    private Ledge support = LEDGES.get(0);
    private float coyoteTimer = COYOTE_TIME;
    private float jumpBufferTimer;
    private float elapsedSeconds;

    float x() { return x; }
    float y() { return y; }
    float elapsedSeconds() { return elapsedSeconds; }
    boolean won() { return support == LEDGES.get(LEDGES.size() - 1) && x + SIZE >= FLAG_X; }
    boolean finished() { return won() || y + SIZE <= ARCADE_FIELD_BOTTOM; }

    int score() {
        if (!won()) return 0;
        return Math.max(MIN_WIN_SCORE, Math.round(BASE_WIN_SCORE - elapsedSeconds * TIME_PENALTY_PER_SECOND));
    }

    void update(float seconds, int direction, boolean jump, boolean held) {
        if (finished()) return;
        if (jump) jumpBufferTimer = JUMP_BUFFER_TIME;
        while (seconds > 0 && !finished()) {
            float step = Math.min(seconds, MAX_STEP);
            advance(step, direction, held);
            seconds -= step;
        }
    }

    private void advance(float dt, int direction, boolean held) {
        elapsedSeconds += dt;
        if (support != null) coyoteTimer = COYOTE_TIME;
        else coyoteTimer = Math.max(0f, coyoteTimer - dt);

        if (jumpBufferTimer > 0f && (support != null || coyoteTimer > 0f)) {
            verticalSpeed = JUMP_SPEED;
            support = null;
            coyoteTimer = 0f;
            jumpBufferTimer = 0f;
        } else {
            jumpBufferTimer = Math.max(0f, jumpBufferTimer - dt);
        }

        if (!held && verticalSpeed > RELEASE_SPEED) verticalSpeed = RELEASE_SPEED;

        float target = direction * SPEED;
        float rate = support == null ? AIR_ACCEL : GROUND_ACCEL;
        if (direction == 0) rate = support == null ? AIR_BRAKE : GROUND_BRAKE;
        float change = Math.min(Math.abs(target - horizontalSpeed), rate * dt);
        horizontalSpeed += Math.signum(target - horizontalSpeed) * change;
        x = Math.max(ARCADE_FIELD_LEFT, Math.min(ARCADE_FIELD_RIGHT - SIZE, x + horizontalSpeed * dt));
        if (x == ARCADE_FIELD_LEFT || x == ARCADE_FIELD_RIGHT - SIZE) horizontalSpeed = 0;
        float oldY = y;
        y += verticalSpeed * dt - GRAVITY * dt * dt * HALF_GRAVITY_FACTOR;
        verticalSpeed -= GRAVITY * dt;
        support = null;
        if (verticalSpeed > 0) return;
        for (Ledge ledge : LEDGES) {
            boolean overlaps = x < ledge.right() && x + SIZE > ledge.left();
            if (overlaps && oldY >= ledge.top() && y <= ledge.top()) {
                y = ledge.top();
                verticalSpeed = 0;
                support = ledge;
                coyoteTimer = COYOTE_TIME;
                return;
            }
        }
    }
}
