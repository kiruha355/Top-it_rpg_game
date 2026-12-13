package topit.arcade.chamber;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import topit.assets.GameAudio;
import topit.config.GameConfig;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import topit.DirectionKey;
import topit.arcade.MiniGame;
import topit.ui.Painter;

public final class ChamberGame implements MiniGame {
    private static final float HURT_VOLUME = 0.30f;
    private static final float HURT_PITCH = 0.55f;
    private static final float KILL_VOLUME = 0.24f;
    private static final float KILL_PITCH = 1.65f;
    private static final float SHOT_VOLUME = 0.14f;
    private static final float SHOT_PITCH = 1.1f;

    private static final int WALL_BORDER = 6;
    private static final int FLOOR_TILE_SIZE = 32;
    private static final int SPRITE_SIZE = 16;
    private static final int ACTOR_DRAW_SIZE = 32;
    private static final int PLAYER_SPRITE_X = 0;
    private static final int KEEPER_SPRITE_X = 16;
    private static final float WARNING_MIN_DISTANCE = 15f;
    private static final float WARNING_DISTANCE_RANGE = 8f;
    private static final float MUZZLE_FLASH_THRESHOLD = 0.14f;
    private static final float FRIENDLY_ORB_SIZE = 5f;
    private static final float ENEMY_ORB_SIZE = 10f;
    private static final int HUD_COOLDOWN_WIDTH = 42;
    private static final int HUD_ROOM_X = 205;
    private static final int HUD_STATUS_X = 330;
    private static final int HUD_KEEPERS_X = 635;
    private static final float HUD_TEXT_SCALE = 1.5f;
    private static final int NEXT_BOX_WIDTH = 380;
    private static final int NEXT_BOX_HEIGHT = 112;
    private static final int NEXT_BUTTON_WIDTH = 280;
    private static final int NEXT_BUTTON_HEIGHT = 40;

    private static final Color STONE = Painter.rgb(51, 56, 76);
    private static final Color TILE = Painter.rgb(57, 64, 82);
    private static final Color EDGE = Painter.rgb(94, 103, 124);
    private static final Color SHADOW = Painter.rgb(34, 36, 51);
    private static final Color ORANGE = Painter.rgb(255, 136, 88);
    private static final Color CYAN = Painter.rgb(116, 225, 212);
    private static final Color PANEL = Painter.rgb(24, 34, 48);
    private static final Color BUTTON = Painter.rgb(62, 92, 114);
    private final Chamber room = new Chamber();
    private final Vector2 target = new Vector2();
    private final Viewport viewport;
    private final Texture sprites;
    private final GameAudio audio;

    public ChamberGame(Viewport viewport, Texture sprites, GameAudio audio) {
        this.viewport = viewport;
        this.sprites = sprites;
        this.audio = audio;
    }

    @Override public void update(float seconds) {
        viewport.unproject(target.set(Gdx.input.getX(), Gdx.input.getY()));
        if (room.canAdvanceRoom()) {
            boolean keyNext = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                    || Gdx.input.isKeyJustPressed(Input.Keys.E)
                    || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
            boolean buttonClicked = Gdx.input.justTouched() && isOverNextButton(target.x, target.y);
            if (keyNext || buttonClicked) {
                room.advanceRoom();
                audio.effect(GameConfig.ARCADE_CHAMBER_SOUND_PATH, KILL_VOLUME, KILL_PITCH);
            }
            return;
        }
        int dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
        int dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
        float previousReload = room.reload;
        int previousHealth = room.health, enemies = room.keepers.size();
        room.update(seconds, dx, dy, target, Gdx.input.isButtonPressed(Input.Buttons.LEFT),
                Gdx.input.isKeyJustPressed(Input.Keys.SPACE));
        if (room.health < previousHealth) audio.effect(GameConfig.ARCADE_CHAMBER_SOUND_PATH, HURT_VOLUME, HURT_PITCH);
        else if (room.keepers.size() < enemies) audio.effect(GameConfig.ARCADE_CHAMBER_SOUND_PATH, KILL_VOLUME, KILL_PITCH);
        else if (room.reload > previousReload) audio.effect(GameConfig.ARCADE_CHAMBER_SOUND_PATH, SHOT_VOLUME, SHOT_PITCH);
    }

    private boolean isOverNextButton(float x, float y) {
        float boxLeft = (Chamber.LEFT + Chamber.RIGHT - NEXT_BOX_WIDTH) / 2f;
        float boxBottom = (Chamber.BOTTOM + Chamber.TOP - NEXT_BOX_HEIGHT) / 2f;
        float buttonLeft = boxLeft + (NEXT_BOX_WIDTH - NEXT_BUTTON_WIDTH) / 2f;
        float buttonBottom = boxBottom + 16f;
        return x >= buttonLeft && x <= buttonLeft + NEXT_BUTTON_WIDTH
                && y >= buttonBottom && y <= buttonBottom + NEXT_BUTTON_HEIGHT;
    }

    @Override public void draw(Painter p) {
        int left = Chamber.LEFT;
        int bottom = Chamber.BOTTOM;
        int width = Chamber.RIGHT - left;
        int height = Chamber.TOP - bottom;
        p.fillRect(left - WALL_BORDER, bottom - WALL_BORDER, width + WALL_BORDER * 2, height + WALL_BORDER * 2, EDGE);
        p.fillRect(left, bottom, width, height, STONE);
        for (int y = 0; y < height; y += FLOOR_TILE_SIZE) {
            for (int x = 0; x < width; x += FLOOR_TILE_SIZE) {
                if ((x / FLOOR_TILE_SIZE + y / FLOOR_TILE_SIZE) % 2 == 0) {
                    p.fillRect(
                        left + x,
                        bottom + y,
                        Math.min(FLOOR_TILE_SIZE, width - x),
                        Math.min(FLOOR_TILE_SIZE, height - y),
                        TILE
                    );
                }
            }
        }
        for (Rectangle pillar : room.pillars()) {
            p.fillRect(pillar.x + 4, pillar.y - 4, pillar.width, pillar.height, SHADOW);
            p.fillRect(pillar.x, pillar.y, pillar.width, pillar.height, EDGE);
            p.fillRect(pillar.x + 4, pillar.y + 9, pillar.width - 8, pillar.height - 13, STONE);
        }
        for (Chamber.Keeper enemy : room.keepers) {
            float x = enemy.pos.x, y = enemy.pos.y;
            actor(p, x, y, KEEPER_SPRITE_X, enemy.flash > 0 ? Color.PINK : Color.WHITE);
            if (enemy.warning()) {
                float distance = WARNING_MIN_DISTANCE + WARNING_DISTANCE_RANGE * enemy.wait / Chamber.WARNING;
                dot(p, x + enemy.aim.x * distance, y + enemy.aim.y * distance, 7, ORANGE);
                dot(p, x + enemy.aim.x * distance, y + enemy.aim.y * distance, 3, Color.WHITE);
            }
        }
        float x = room.player.x, y = room.player.y;
        if (room.rollTime > 0) {
            dot(p, x - room.rollDir.x * 16, y - room.rollDir.y * 16, 8, EDGE);
            dot(p, x - room.rollDir.x * 23, y - room.rollDir.y * 23, 4, CYAN);
        }
        actor(p, x, y, PLAYER_SPRITE_X, room.hurtTime > 0 ? Color.SALMON : Color.WHITE);
        dot(p, x + room.aim.x * 12, y + room.aim.y * 12, 6, CYAN);
        if (room.reload > MUZZLE_FLASH_THRESHOLD) {
            dot(p, x + room.aim.x * 18, y + room.aim.y * 18, 5, Color.WHITE);
        }
        for (Chamber.Orb orb : room.orbs) {
            float size = orb.friendly() ? FRIENDLY_ORB_SIZE : ENEMY_ORB_SIZE;
            Color color = orb.friendly() ? CYAN : ORANGE;
            p.fillRect(orb.pos().x - size / 2f, orb.pos().y - size / 2f + 2, size, size - 4, color);
            p.fillRect(orb.pos().x - size / 2f + 2, orb.pos().y - size / 2f, size - 4, size, color);
            dot(p, orb.pos().x, orb.pos().y, size - 4, Color.WHITE);
        }
        for (int i = 0; i < Chamber.PLAYER_MAX_HEALTH; i++) {
            p.fillRect(left + i * 18, Chamber.TOP + 19, 13, 7, i < room.health ? ORANGE : STONE);
        }
        p.fillRect(left + 67, Chamber.TOP + 20, HUD_COOLDOWN_WIDTH, 4, STONE);
        float readyFraction = 1f - room.cooldown / Chamber.ROLL_COOLDOWN;
        p.fillRect(left + 67, Chamber.TOP + 20, HUD_COOLDOWN_WIDTH * readyFraction, 4, CYAN);
        p.text("Комната " + room.roomNumber() + "/" + Chamber.TOTAL_ROOMS, HUD_ROOM_X, Chamber.TOP + 29, HUD_TEXT_SCALE);
        p.text("Стражи: " + room.keepers.size(), HUD_KEEPERS_X, Chamber.TOP + 29, HUD_TEXT_SCALE);
        if (room.canAdvanceRoom()) {
            drawNextRoomPrompt(p);
        } else if (finished()) {
            String message = room.won() ? "Победа! Очки: " + room.score() : "Попытка окончена";
            Color color = room.won() ? Color.LIME : Color.SALMON;
            p.text(message, HUD_STATUS_X, Chamber.TOP + 29, HUD_TEXT_SCALE, color);
        }
    }

    private void drawNextRoomPrompt(Painter p) {
        int boxLeft = (Chamber.LEFT + Chamber.RIGHT - NEXT_BOX_WIDTH) / 2;
        int boxBottom = (Chamber.BOTTOM + Chamber.TOP - NEXT_BOX_HEIGHT) / 2;
        int buttonLeft = boxLeft + (NEXT_BOX_WIDTH - NEXT_BUTTON_WIDTH) / 2;
        int buttonBottom = boxBottom + 16;
        p.fillRect(boxLeft - 3, boxBottom - 3, NEXT_BOX_WIDTH + 6, NEXT_BOX_HEIGHT + 6, EDGE);
        p.fillRect(boxLeft, boxBottom, NEXT_BOX_WIDTH, NEXT_BOX_HEIGHT, PANEL);
        p.text(
            "Комната " + room.roomNumber() + " пройдена!  Очки: " + room.score(),
            boxLeft + 26,
            boxBottom + 88,
            HUD_TEXT_SCALE,
            Color.LIME
        );
        p.fillRect(buttonLeft - 2, buttonBottom - 2, NEXT_BUTTON_WIDTH + 4, NEXT_BUTTON_HEIGHT + 4, CYAN);
        p.fillRect(buttonLeft, buttonBottom, NEXT_BUTTON_WIDTH, NEXT_BUTTON_HEIGHT, BUTTON);
        p.text("Следующая комната [Enter]", buttonLeft + 24, buttonBottom + 27, HUD_TEXT_SCALE);
    }

    private void actor(Painter p, float x, float y, int srcX, Color tint) {
        p.fillRect(x - 11, y - 11, 22, 5, SHADOW);
        p.batch().setColor(tint);
        p.batch().draw(sprites, x - ACTOR_DRAW_SIZE / 2f, y - 13, ACTOR_DRAW_SIZE, ACTOR_DRAW_SIZE, srcX, 0, SPRITE_SIZE, SPRITE_SIZE, false, false);
        p.batch().setColor(Color.WHITE);
    }

    private void dot(Painter p, float x, float y, float size, Color color) {
        p.fillRect(x - size / 2f, y - size / 2f, size, size, color);
    }

    @Override public boolean finished() { return room.finished(); }
    @Override public boolean trialPassed() { return room.roomCleared(); }
    @Override public boolean passed() { return room.won(); }
    @Override public int score() { return room.score(); }
    @Override public boolean tracksScore() { return true; }
}
