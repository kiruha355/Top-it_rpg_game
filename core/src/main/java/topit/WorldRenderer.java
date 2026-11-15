package topit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class WorldRenderer implements Disposable {
    private static final String STUDENT_TEXTURE_PATH = "characters/student.png";
    private static final int PLAYER_SPRITE_SIZE = 32;
    private static final int NPC_BORDER = 2;
    private static final int GREETING_SCALE = 2;
    private static final int GREETING_PADDING_X = 8;
    private static final int GREETING_BORDER = 2;

    private final Texture student = new Texture(STUDENT_TEXTURE_PATH);
    public static final Color NPC_COLOR = Painter.rgb(119, 187, 220);
    private final Painter painter;
    private final PixelFont greeting = new PixelFont("Привет!");

    public WorldRenderer(Painter painter) { this.painter = painter; }

    public void render(OrthographicCamera camera, World world, Npc npc, Player player, boolean showGreeting) {
        SpriteBatch batch = painter.batch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(world.background(), 0, 0);
        if (world.isHall()) drawCabinet(world.arcadeX(), world.arcadeY());
        else drawNpc(npc, showGreeting);
        drawPlayer(player);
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
        painter.batch().draw(student, x - PLAYER_SPRITE_SIZE / 2, y - Player.HALF_SIZE, PLAYER_SPRITE_SIZE, PLAYER_SPRITE_SIZE);
    }

    @Override public void dispose() { student.dispose(); }

    private void drawNpc(Npc npc, boolean showGreeting) {
        int x = Math.round(npc.x());
        int y = Math.round(npc.y());
        int half = Npc.SIZE / 2;
        painter.fillRect(x - half - NPC_BORDER, y - half - NPC_BORDER, Npc.SIZE + NPC_BORDER * 2, Npc.SIZE + NPC_BORDER * 2, Color.BLACK);
        painter.fillRect(x - half, y - half, Npc.SIZE, Npc.SIZE, NPC_COLOR);
        if (showGreeting) drawGreeting(x, y);
    }

    private void drawGreeting(int x, int y) {
        int labelWidth = greeting.width(GREETING_SCALE);
        int left = x - labelWidth / 2 - GREETING_PADDING_X;
        int boxWidth = labelWidth + GREETING_PADDING_X * 2;
        painter.fillRect(left - GREETING_BORDER, y + 18, boxWidth + GREETING_BORDER * 2, 28 + GREETING_BORDER * 2, Color.WHITE);
        painter.fillRect(left, y + 20, boxWidth, 28, Color.BLACK);
        painter.fillRect(x - 3, y + 14, 6, 6, Color.BLACK);
        greeting.draw(painter, left + GREETING_PADDING_X, y + 27, GREETING_SCALE, Color.WHITE);
    }
}
