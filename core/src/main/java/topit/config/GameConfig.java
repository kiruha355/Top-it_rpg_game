package topit.config;

public final class GameConfig {
    public static final String GAME_TITLE = "Топ топ айти";
    public static final int VIEWPORT_WIDTH = 800;
    public static final int VIEWPORT_HEIGHT = 556;
    public static final int ARCADE_FIELD_LEFT = 20;
    public static final int ARCADE_FIELD_RIGHT = VIEWPORT_WIDTH - ARCADE_FIELD_LEFT;
    public static final int ARCADE_FIELD_BOTTOM = 62;
    public static final int ARCADE_FIELD_TOP = VIEWPORT_HEIGHT - 86;
    public static final int FOREGROUND_FPS = 60;
    public static final float MAX_FRAME_DELTA = 0.05f;
    public static final float RGB_CHANNEL_MAX = 255f;
    public static final float OPAQUE_ALPHA = 1f;

    public static final String COURTYARD_MAP_PATH = "maps/mai-courtyard.png";
    public static final String COURTYARD_WALK_MASK_PATH = "maps/mai-courtyard-walk.png";
    public static final String HALL_MAP_PATH = "maps/mai-hall.png";
    public static final String HALL_FOREGROUND_PATH = "maps/mai-hall-foreground.png";
    public static final String HALL_WALK_MASK_PATH = "maps/mai-hall-walk.png";
    public static final String COFIX_MAP_PATH = "maps/cofix.png";
    public static final String COFIX_WALK_MASK_PATH = "maps/cofix-walk.png";
    public static final String STUDENT_SPRITE_PATH = "characters/student.png";
    public static final String GUIDE_SPRITE_PATH = "characters/guide.png";
    public static final String GUARD_SPRITE_PATH = "characters/guard.png";
    public static final String PROFESSOR_SPRITE_PATH = "characters/lecturer-moustache.png";
    public static final String SCARF_LECTURER_SPRITE_PATH = "characters/lecturer-scarf.png";
    public static final String LECTURER_SPRITE_PATH = "characters/lecturer.png";
    public static final String PIXEL_FONT_PATH = "fonts/pixel.fnt";
    public static final String ARCADE_CHAMBER_SPRITES_PATH = "arcade/chamber/actors.png";
    public static final String ARCADE_CHAMBER_SOUND_PATH = "arcade/chamber/pulse.wav";
    public static final String ARCADE_RHYTHM_SOUND_PATH = "arcade/rhythm/click.wav";
    public static final int WALK_MASK_CELL_SIZE = 4;
    public static final int ALPHA_WALKABLE_THRESHOLD = 127;

    public static final float COURTYARD_SPAWN_X = 1088f;
    public static final float COURTYARD_SPAWN_Y = 2024f;
    public static final float GUIDE_X = COURTYARD_SPAWN_X + 74f;
    public static final float GUIDE_Y = COURTYARD_SPAWN_Y + 24f;
    public static final float COURTYARD_PORCH_LEFT = 860f;
    public static final float COURTYARD_PORCH_RIGHT = 1280f;
    public static final float COURTYARD_PORCH_BOTTOM = 2170f;
    public static final float COURTYARD_PORCH_TOP = 2260f;
    public static final float COFIX_DOOR_X = 1548f;
    public static final float COFIX_DOOR_Y = 722f;
    public static final float COFIX_PORCH_SLOPE = 171f / 298f;
    public static final float COFIX_PORCH_HALF_WIDTH = 52f;
    public static final float COFIX_PORCH_DEPTH = 48f;
    public static final float COFIX_SPAWN_X = 400f;
    public static final float COFIX_SPAWN_Y = 58f;
    public static final float COFIX_MAT_HALF_WIDTH = 40f;
    public static final float COFIX_MAT_TOP = 72f;
    public static final int COFIX_CHARACTER_SIZE = 64;
    public static final int HALL_CHARACTER_SIZE = 56;
    public static final float HALL_SPAWN_X = 626f;
    public static final float HALL_SPAWN_Y = 366f;
    public static final float HALL_ARCADE_X = 956f;
    public static final float HALL_ARCADE_Y = 720f;
    public static final float HALL_EXIT_TOP = 220f;
    public static final float HALL_EXIT_SPACING = 270f;
    public static final float HALL_EXIT_HALF_WIDTH = 104f;
    public static final float INTERACTION_ZONE_RADIUS = 80f;
    public static final float HALL_GUARD_X = HALL_SPAWN_X - 76f;
    public static final float HALL_GUARD_Y = HALL_SPAWN_Y - 4f;

    public static final int PLAYER_HALF_SIZE = 8;
    public static final int CHARACTER_SIZE = 32;
    public static final float PLAYER_SPEED = 190f;

    public static final float NPC_INTERACTION_RADIUS = 100f;

    public static final float GREETING_FONT_SCALE = 1.6f;
    public static final int GREETING_PADDING_X = 10;
    public static final int GREETING_PADDING_Y = 6;
    public static final int GREETING_OFFSET_Y = CHARACTER_SIZE - PLAYER_HALF_SIZE + 10;
    public static final int GREETING_BORDER = 2;

    public static final float MENU_TITLE_SCALE = 7.0f;
    public static final float MENU_TITLE_SHADOW_OFFSET = 7f;
    public static final float MENU_BUTTON_FONT_SCALE = 3.0f;
    public static final float MENU_BUTTON_LABEL_LIFT = 10f;
    public static final float MENU_PLAY_BUTTON_WIDTH = 360f;
    public static final float MENU_PLAY_BUTTON_HEIGHT = 52f;
    public static final float MENU_TITLE_SPACING = 36f;

    public static final float HUD_PADDING = 12f;
    public static final float HUD_ACTION_BUTTON_WIDTH = 180f;
    public static final float HUD_ACTION_BUTTON_HEIGHT = 44f;
    public static final float HUD_INVENTORY_BUTTON_WIDTH = 156f;
    public static final float HUD_INVENTORY_BUTTON_HEIGHT = 38f;
    public static final float DIALOGUE_PANEL_HEIGHT = 156f;
    public static final float DIALOGUE_PORTRAIT_SIZE = 64f;
    public static final float DIALOGUE_NEXT_BUTTON_WIDTH = 160f;
    public static final float DIALOGUE_NEXT_BUTTON_HEIGHT = 38f;
    public static final float INVENTORY_PANEL_WIDTH = 340f;
    public static final float QUEST_PANEL_MAX_WIDTH = 340f;

    public static final float UI_FONT_SCALE_DEFAULT = 2.0f;
    public static final float UI_FONT_SCALE_SMALL = 1.6f;
    public static final float UI_FONT_SCALE_SPEAKER = 2.2f;
    public static final float UI_FONT_SCALE_HUD = 2.0f;

    public static final float REAL_SECONDS_PER_GAME_MINUTE = 2f;
    public static final int MINUTES_PER_HOUR = 60;
    public static final int DAY_START_MINUTE = 9 * MINUTES_PER_HOUR;
    public static final int DUSK_START_MINUTE = 15 * MINUTES_PER_HOUR;
    public static final int NIGHT_START_MINUTE = 17 * MINUTES_PER_HOUR + 30;
    public static final int DAY_END_MINUTE = 24 * MINUTES_PER_HOUR;
    public static final int START_MONEY = 50;
    public static final float MAX_FOOD = 5f;
    public static final int MAX_ENERGY = 5;
    public static final int TASK_REWARD_MONEY = 100;
    public static final float TASK_FOOD_COST = 0.5f;
    public static final int FAILURES_PER_PENALTY = 3;
    public static final float TASK_FAILURE_ENERGY_COST = 0.5f;
    public static final long FIRST_DAY_REST_MILLIS = 10_000L;
    public static final long REST_DURATION_MILLIS = 3L * 60L * 60L * 1000L;
    public static final int TASKS_PER_DAY = 3;
    public static final String LIFE_PREFERENCES_NAME = "topit-student-life";

    private GameConfig() {
    }
}
