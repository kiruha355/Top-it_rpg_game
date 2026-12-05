package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import topit.assets.GameAssets;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.LostStone;
import topit.world.Npc;
import topit.world.Player;

public class WorldRenderer {
    private static final Color SHADOW = new Color(0.10f, 0.10f, 0.22f, 0.32f);
    private final Painter painter;
    private final CampusDirections directions = new CampusDirections();
    private final BitmapFont greetingFont;
    private final Texture studentTexture;
    private final Texture hallTexture;
    private final Texture hallForeground;
    private final Texture cofixTexture;
    private final Skin skin;
    private final GlyphLayout layout = new GlyphLayout();

    public WorldRenderer(Painter painter, GameAssets assets) {
        this.painter = painter;
        this.studentTexture = assets.studentTexture();
        this.hallTexture = assets.hallTexture();
        this.hallForeground = assets.hallForeground();
        this.cofixTexture = assets.cofixTexture();
        this.skin = assets.skin();
        BitmapFont baseFont = assets.pixelFont();
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(
            Gdx.files.internal(GameConfig.PIXEL_FONT_PATH),
            false
        );
        this.greetingFont = new BitmapFont(data, baseFont.getRegions(), baseFont.usesIntegerPositions());
        this.greetingFont.getData().setScale(GameConfig.GREETING_FONT_SCALE);
        this.greetingFont.setOwnsTexture(false);
    }

    public void render(OrthographicCamera camera, Texture background, GameSession session, Npc target) {
        SpriteBatch batch = painter.batch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(background, 0, 0);
        if (session.stone().visible(session.world())) drawStone();

        boolean inHall = background == hallTexture;
        int size = characterSize(background);
        Player player = session.player();
        var npcs = session.npcs();
        if (inHall || background == cofixTexture) {
            drawShadow(player.x(), player.y());
            for (Npc npc : npcs) {
                drawShadow(npc.x(), npc.y());
            }
        }

        for (Npc npc : npcs) {
            if (npc.y() >= player.y()) drawNpc(npc, size);
        }
        drawPlayer(player, size);
        for (Npc npc : npcs) {
            if (npc.y() < player.y()) drawNpc(npc, size);
        }
        if (inHall) {
            batch.setColor(1f, 1f, 1f, 0.78f);
            batch.draw(hallForeground, 0, 0);
            batch.setColor(Color.WHITE);
        }
        if (session.firstDay() != null && !session.isDialogueActive()) {
            if (!inHall && background != cofixTexture) directions.draw(painter, session.firstDay(), player);
            for (Npc npc : npcs) {
                if (npc != target && session.firstDay().targetId().equals(npc.id())) {
                    int x = Math.round(npc.x());
                    int y = Math.round(npc.y()) + size;
                    painter.fillRect(x - 5, y - 2, 10, 21, Color.BLACK);
                    painter.fillRect(x - 3, y + 6, 6, 11, Color.GOLD);
                    painter.fillRect(x - 3, y, 6, 4, Color.GOLD);
                }
            }
        }
        if (target != null) {
            drawGreeting(Math.round(target.x()), Math.round(target.y()) + size - GameConfig.CHARACTER_SIZE, target.greeting());
        }
        batch.end();
    }

    private static final Color STONE_EDGE = Painter.rgb(36, 39, 56);
    private static final Color STONE_FACE = Painter.rgb(119, 140, 158);
    private static final Color STONE_LIGHT = Painter.rgb(192, 214, 220);

    private void drawStone() {
        int x = LostStone.X;
        int y = LostStone.Y;
        painter.fillRect(x - 6, y - 4, 16, 4, SHADOW);
        painter.fillRect(x - 7, y - 3, 14, 6, STONE_EDGE);
        painter.fillRect(x - 5, y - 4, 10, 10, STONE_EDGE);
        painter.fillRect(x - 3, y + 6, 6, 1, STONE_EDGE);
        painter.fillRect(x - 5, y - 1, 10, 4, STONE_FACE);
        painter.fillRect(x - 3, y + 2, 6, 3, STONE_LIGHT);
        painter.fillRect(x - 4, y + 2, 3, 2, Color.WHITE);
        painter.fillRect(x + 1, y, 4, 1, STONE_LIGHT);
    }

    private int characterSize(Texture background) {
        if (background == hallTexture) return GameConfig.HALL_CHARACTER_SIZE;
        if (background == cofixTexture) return GameConfig.COFIX_CHARACTER_SIZE;
        return GameConfig.CHARACTER_SIZE;
    }

    private void drawShadow(float x, float y) {
        int left = Math.round(x) - 13;
        int bottom = Math.round(y) - GameConfig.PLAYER_HALF_SIZE;
        painter.fillRect(left, bottom - 2, 32, 5, SHADOW);
        painter.fillRect(left + 4, bottom - 4, 24, 2, SHADOW);
        painter.fillRect(left + 4, bottom + 3, 24, 2, SHADOW);
    }

    private void drawPlayer(Player player, int spriteSize) {
        int x = Math.round(player.x());
        int y = Math.round(player.y());
        painter.batch().draw(studentTexture, x - spriteSize / 2f, y - GameConfig.PLAYER_HALF_SIZE, spriteSize, spriteSize);
    }

    private void drawNpc(Npc npc, int size) {
        int x = Math.round(npc.x());
        int y = Math.round(npc.y());
        painter.batch().draw(skin.getRegion(npc.spritePath()), x - size / 2f, y - GameConfig.PLAYER_HALF_SIZE, size, size);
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
