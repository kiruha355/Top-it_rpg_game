package topit;

public final class GameConstants {
    private GameConstants() {}

    public static final int WIDTH = 800;
    public static final int HEIGHT = 556;
    public static final int FIELD_LEFT = 20;
    public static final int FIELD_RIGHT = WIDTH - FIELD_LEFT;
    public static final int FIELD_BOTTOM = 62;
    public static final int FIELD_TOP = HEIGHT - 86;

    public static final float MAX_FRAME_DELTA = 0.05f;
    public static final float RGB_CHANNEL_MAX = 255f;
    public static final float OPAQUE_ALPHA = 1f;
    public static final int ALPHA_BIT_SHIFT = 24;
    public static final int WALK_MASK_ALPHA_THRESHOLD = 128;
}
