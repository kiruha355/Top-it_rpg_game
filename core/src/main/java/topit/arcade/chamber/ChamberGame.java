package topit.arcade.chamber;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import topit.DirectionKey;
import topit.Painter;
import topit.arcade.MiniGame;

public final class ChamberGame implements MiniGame {
    private static final Color STONE = Painter.rgb(51, 56, 76), TILE = Painter.rgb(57, 64, 82);
    private static final Color EDGE = Painter.rgb(94, 103, 124), SHADOW = Painter.rgb(34, 36, 51);
    private static final Color ORANGE = Painter.rgb(255, 136, 88), CYAN = Painter.rgb(116, 225, 212);
    private final Chamber room = new Chamber();
    private final Vector2 target = new Vector2();
    private final Viewport viewport;
    private final Texture sprites = new Texture("arcade/chamber/actors.png");

    private final Sound pulse = Gdx.audio.newSound(Gdx.files.internal("arcade/chamber/pulse.wav"));

    public ChamberGame(Viewport viewport) { this.viewport = viewport; }

    @Override public void update(float seconds) {
        viewport.unproject(target.set(Gdx.input.getX(), Gdx.input.getY()));
        int dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
        int dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
        float previousReload = room.reload;
        int previousHealth = room.health, enemies = room.keepers.size();
        room.update(seconds, dx, dy, target, Gdx.input.isButtonPressed(Input.Buttons.LEFT),
                Gdx.input.isKeyJustPressed(Input.Keys.SPACE));
        if (room.health < previousHealth) pulse.play(0.30f, 0.55f, 0);
        else if (room.keepers.size() < enemies) pulse.play(0.24f, 1.65f, 0);
        else if (room.reload > previousReload) pulse.play(0.14f, 1.1f, 0);
    }

    @Override public void draw(Painter p) {
        int l = Chamber.LEFT, b = Chamber.BOTTOM, w = Chamber.RIGHT-l, h = Chamber.TOP-b;
        p.fillRect(l-6, b-6, w+12, h+12, EDGE);
        p.fillRect(l, b, w, h, STONE);
        for (int y = 0; y < h; y += 32) {
            for (int x = 0; x < w; x += 32) {
                if ((x/32 + y/32) % 2 == 0)
                    p.fillRect(l+x, b+y, Math.min(32,w-x), Math.min(32,h-y), TILE);
            }
        }
        for (Rectangle pillar : Chamber.PILLARS) {
            p.fillRect(pillar.x+4, pillar.y-4, pillar.width, pillar.height, SHADOW);
            p.fillRect(pillar.x, pillar.y, pillar.width, pillar.height, EDGE);
            p.fillRect(pillar.x+4, pillar.y+9, pillar.width-8, pillar.height-13, STONE);
        }
        for (Chamber.Keeper enemy : room.keepers) {
            float x = enemy.pos.x, y = enemy.pos.y;
            actor(p, x, y, 16, enemy.flash > 0 ? Color.PINK : Color.WHITE);
            if (enemy.warning()) {
                float distance = 15 + 8 * enemy.wait / Chamber.WARNING;
                dot(p, x + enemy.aim.x * distance, y + enemy.aim.y * distance, 7, ORANGE);
                dot(p, x + enemy.aim.x * distance, y + enemy.aim.y * distance, 3, Color.WHITE);
            }
        }
        float x = room.player.x, y = room.player.y;
        if (room.rollTime > 0) {
            dot(p, x-room.rollDir.x*16, y-room.rollDir.y*16, 8, EDGE);
            dot(p, x-room.rollDir.x*23, y-room.rollDir.y*23, 4, CYAN);
        }
        actor(p, x, y, 0, room.hurtTime > 0 ? Color.SALMON : Color.WHITE);
        dot(p, x+room.aim.x*12, y+room.aim.y*12, 6, CYAN);
        if (room.reload > 0.14f) dot(p, x+room.aim.x*18, y+room.aim.y*18, 5, Color.WHITE);
        for (Chamber.Orb orb : room.orbs) {
            float size = orb.friendly() ? 5 : 10;
            Color color = orb.friendly() ? CYAN : ORANGE;
            p.fillRect(orb.pos().x-size/2, orb.pos().y-size/2+2, size, size-4, color);
            p.fillRect(orb.pos().x-size/2+2, orb.pos().y-size/2, size-4, size, color);
            dot(p, orb.pos().x, orb.pos().y, size-4, Color.WHITE);
        }
        for (int i = 0; i < 3; i++) p.fillRect(l + i*18, Chamber.TOP+19, 13, 7, i < room.health ? ORANGE : STONE);
        p.fillRect(l+67, Chamber.TOP+20, 42, 4, STONE);
        p.fillRect(l+67, Chamber.TOP+20, 42*(1-room.cooldown/Chamber.ROLL_COOLDOWN), 4, CYAN);
        if (finished()) p.text(room.health > 0 ? "Комната пройдена" : "Попытка окончена", 333, Chamber.TOP+29, 1.5f);
    }

    private void actor(Painter p, float x, float y, int srcX, Color tint) {
        p.fillRect(x-11,y-11,22,5,SHADOW);
        p.batch().setColor(tint);
        p.batch().draw(sprites,x-16,y-13,32,32,srcX,0,16,16,false,false);
        p.batch().setColor(Color.WHITE);
    }

    private void dot(Painter p, float x, float y, float size, Color color) {
        p.fillRect(x-size/2,y-size/2,size,size,color);
    }

    @Override public boolean finished() { return room.finished(); }
    @Override public void dispose() { sprites.dispose(); pulse.dispose(); }
}
