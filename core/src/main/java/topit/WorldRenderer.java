package topit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class WorldRenderer implements Disposable {
    private final Texture student = new Texture("characters/student.png");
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
        painter.batch().draw(student, x - 16, y - Player.HALF_SIZE, 32, 32);
    }

    @Override public void dispose() { student.dispose(); }

    private void drawNpc(Npc npc, boolean showGreeting) {
        int x = Math.round(npc.x());
        int y = Math.round(npc.y());
        int half = Npc.SIZE / 2;
        painter.fillRect(x - half - 2, y - half - 2, Npc.SIZE + 4, Npc.SIZE + 4, Color.BLACK);
        painter.fillRect(x - half, y - half, Npc.SIZE, Npc.SIZE, NPC_COLOR);
        if (showGreeting) drawGreeting(x, y);
    }

    private void drawGreeting(int x, int y) {
        int labelWidth = greeting.width(2);
        int left = x - labelWidth / 2 - 8;
        painter.fillRect(left - 2, y + 18, labelWidth + 20, 32, Color.WHITE);
        painter.fillRect(left, y + 20, labelWidth + 16, 28, Color.BLACK);
        painter.fillRect(x - 3, y + 14, 6, 6, Color.BLACK);
        greeting.draw(painter, left + 8, y + 27, 2, Color.WHITE);
    }
}
