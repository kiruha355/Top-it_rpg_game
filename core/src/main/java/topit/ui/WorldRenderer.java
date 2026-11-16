package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.world.Npc;
import topit.world.Player;

public class WorldRenderer {
    private final Painter painter;
    private final BitmapFont greetingFont;
    private final Texture studentTexture;
    private final GlyphLayout layout = new GlyphLayout();

    public WorldRenderer(Painter painter, BitmapFont baseFont, Texture studentTexture) {
        this.painter = painter;
        this.studentTexture = studentTexture;
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(
            Gdx.files.internal(GameConfig.PIXEL_FONT_PATH),
            false
        );
        this.greetingFont = new BitmapFont(data, baseFont.getRegions(), baseFont.usesIntegerPositions());
        this.greetingFont.getData().setScale(GameConfig.GREETING_FONT_SCALE);
        this.greetingFont.setOwnsTexture(false);
    }

    public void render(OrthographicCamera camera, Texture background, GameSession session, boolean showArcadeCabinet) {
        SpriteBatch batch = painter.batch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(background, 0, 0);

        if (showArcadeCabinet) {
            drawCabinet(GameConfig.HALL_ARCADE_X, GameConfig.HALL_ARCADE_Y);
        }

        Npc nearest = session.isDialogueActive() ? null : session.findNearestInteractableNpc();
        for (Npc npc : session.npcs()) {
            drawNpc(npc, npc == nearest);
        }
        drawPlayer(session.player());
        batch.end();
    }

    private void drawCabinet(float x, float y) {
        painter.fillRect(x - 15, y - 18, 30, 43, Color.DARK_GRAY);
        painter.fillRect(x - 11, y + 3, 22, 16, Color.SKY);
        painter.fillRect(x - 16, y - 5, 32, 6, Color.LIGHT_GRAY);
        painter.fillRect(x + 6, y + 1, 5, 3, Color.CORAL);
    }

    private void drawPlayer(Player player) {
        int x = Math.round(player.x());
        int y = Math.round(player.y());
        int spriteSize = GameConfig.PLAYER_SPRITE_SIZE;
        painter.batch().draw(studentTexture, x - spriteSize / 2f, y - GameConfig.PLAYER_HALF_SIZE, spriteSize, spriteSize);
    }

    private void drawNpc(Npc npc, boolean showGreeting) {
        int x = Math.round(npc.x());
        int y = Math.round(npc.y());
        int size = GameConfig.NPC_SIZE;
        int half = size / 2;
        int border = GameConfig.NPC_BORDER_THICKNESS;
        painter.fillRect(x - half - border, y - half - border, size + border * 2, size + border * 2, Color.BLACK);
        painter.fillRect(x - half, y - half, size, size, Painter.fromRgbInt(npc.colorRgb()));
        if (showGreeting) {
            drawGreeting(x, y, npc.greeting());
        }
    }

    private void drawGreeting(int x, int y, String text) {
        layout.setText(greetingFont, text);
        float boxWidth = layout.width + GameConfig.GREETING_PADDING_X * 2;
        float boxHeight = layout.height + GameConfig.GREETING_PADDING_Y * 2;
        float left = x - boxWidth / 2f;
        float bottom = y + GameConfig.GREETING_OFFSET_Y;
        int border = GameConfig.GREETING_BORDER;

        painter.fillRect(left - border, bottom - border, boxWidth + border * 2, boxHeight + border * 2, Color.WHITE);
        painter.fillRect(left, bottom, boxWidth, boxHeight, Color.BLACK);
        painter.fillRect(x - 3, bottom - 6, 6, 6, Color.BLACK);

        greetingFont.setColor(Color.WHITE);
        greetingFont.draw(painter.batch(), layout, left + GameConfig.GREETING_PADDING_X, bottom + boxHeight - GameConfig.GREETING_PADDING_Y);
    }
}
