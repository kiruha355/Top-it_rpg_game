package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import topit.config.GameConfig;
import topit.life.LightPhase;

public final class WinterAtmosphere {
    private static final int FLAKE_COUNT = 160;
    private static final float MIN_FALL_SPEED = 28f;
    private static final float MAX_FALL_SPEED = 70f;
    private static final float MAX_SWAY = 18f;
    private static final float SWAY_FREQUENCY = 1.3f;
    private static final Color DUSK_TINT = new Color(0.12f, 0.14f, 0.32f, 0.30f);
    private static final Color NIGHT_TINT = new Color(0.03f, 0.05f, 0.15f, 0.58f);
    private static final Color FLAKE = new Color(1f, 1f, 1f, 0.85f);

    private final float[] x = new float[FLAKE_COUNT];
    private final float[] y = new float[FLAKE_COUNT];
    private final float[] speed = new float[FLAKE_COUNT];
    private final float[] sway = new float[FLAKE_COUNT];
    private final float[] phase = new float[FLAKE_COUNT];
    private final int[] size = new int[FLAKE_COUNT];
    private float time;

    public WinterAtmosphere() {
        for (int i = 0; i < FLAKE_COUNT; i++) {
            x[i] = MathUtils.random(GameConfig.VIEWPORT_WIDTH);
            y[i] = MathUtils.random(GameConfig.VIEWPORT_HEIGHT);
            speed[i] = MathUtils.random(MIN_FALL_SPEED, MAX_FALL_SPEED);
            sway[i] = MathUtils.random(MAX_SWAY);
            phase[i] = MathUtils.random(MathUtils.PI2);
            size[i] = MathUtils.randomBoolean(0.3f) ? 3 : 2;
        }
    }

    public void update(float seconds) {
        time += seconds;
        for (int i = 0; i < FLAKE_COUNT; i++) {
            y[i] -= speed[i] * seconds;
            if (y[i] < -size[i]) {
                y[i] += GameConfig.VIEWPORT_HEIGHT + size[i];
                x[i] = MathUtils.random(GameConfig.VIEWPORT_WIDTH);
            }
        }
    }

    public void draw(Painter painter, Matrix4 screenProjection, LightPhase light) {
        painter.batch().setProjectionMatrix(screenProjection);
        painter.batch().begin();
        Color tint = tintFor(light);
        if (tint != null) {
            painter.fillRect(0, 0, GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, tint);
        }
        for (int i = 0; i < FLAKE_COUNT; i++) {
            float swayX = MathUtils.sin(time * SWAY_FREQUENCY + phase[i]) * sway[i];
            float flakeX = (x[i] + swayX + GameConfig.VIEWPORT_WIDTH) % GameConfig.VIEWPORT_WIDTH;
            painter.fillRect(Math.round(flakeX), Math.round(y[i]), size[i], size[i], FLAKE);
        }
        painter.batch().end();
    }

    private static Color tintFor(LightPhase light) {
        switch (light) {
            case DUSK:
                return DUSK_TINT;
            case NIGHT:
                return NIGHT_TINT;
            default:
                return null;
        }
    }
}
