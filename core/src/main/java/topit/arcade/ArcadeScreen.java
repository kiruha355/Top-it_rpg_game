package topit.arcade;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.function.Supplier;
import topit.Painter;
import topit.GameConstants;
import topit.arcade.blocks.BlocksGame;
import topit.arcade.snake.SnakeGame;
import topit.arcade.platform.PlatformGame;
import topit.arcade.rhythm.RhythmGame;
import topit.arcade.chamber.ChamberGame;

public final class ArcadeScreen extends ScreenAdapter {
    private record Entry(String title, String controls, Supplier<MiniGame> create) {}
    private final FitViewport viewport = new FitViewport(GameConstants.WIDTH, GameConstants.HEIGHT);
    private final Entry[] games = {
        new Entry("Змейка", "Стрелки или WASD - поворот", SnakeGame::new),
        new Entry("Зал стражей", "WASD или стрелки - ходьба    Мышь + ЛКМ - огонь    Пробел - перекат", () -> new ChamberGame(viewport)),
        new Entry("Блоки", "A/D - сдвиг   W - поворот   S - быстрее   или стрелки   Пробел - сброс", BlocksGame::new),
        new Entry("Платформер", "A/D или стрелки - бег    W, вверх или пробел - удерживай для высокого прыжка", PlatformGame::new),
        new Entry("Ритм", "Стрелки или WASD - нажимать в такт у линии", RhythmGame::new)
    };
    private static final Color BACKGROUND = Painter.rgb(17, 24, 34);
    private static final Color ROW = Painter.rgb(40, 54, 68);
    private final Painter painter;
    private final Runnable leave;
    private final Vector2 pointer = new Vector2();
    private MiniGame round;
    private Entry selected;
    private boolean resumed;

    public ArcadeScreen(Painter painter, Runnable leave) {
        this.painter = painter;
        this.leave = leave;
    }

    @Override public void show() { Gdx.input.setInputProcessor(null); }
    @Override public void resize(int width, int height) { viewport.update(width, height, true); }

    @Override public void resume() { resumed = true; }

    @Override public void render(float delta) {
        if (resumed) {
            delta = 0;
            resumed = false;
        }
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            leave.run();
            return;
        }
        if (round == null) {
            selectGame();
        } else if (Gdx.input.isKeyJustPressed(Keys.R)) {
            start(selected);
        } else if (Gdx.input.isKeyJustPressed(Keys.TAB)) {
            endRound();
        } else if (!round.finished()) {
            round.update(delta);
        }
        ScreenUtils.clear(BACKGROUND);
        viewport.apply();
        painter.batch().setProjectionMatrix(viewport.getCamera().combined);
        painter.batch().begin();
        if (round == null) drawMenu();
        else drawRound();
        painter.batch().end();
    }

    private void selectGame() {
        boolean tapped = Gdx.input.justTouched();
        if (tapped) viewport.unproject(pointer.set(Gdx.input.getX(), Gdx.input.getY()));
        for (int i = 0; i < games.length; i++) {
            float bottom = rowBottom(i);
            boolean clicked = tapped && pointer.x >= 90 && pointer.x <= 710
                    && pointer.y >= bottom && pointer.y <= bottom + 54;
            if (clicked || Gdx.input.isKeyJustPressed(Keys.NUM_1 + i)) {
                start(games[i]);
                return;
            }
        }
    }

    private static int rowBottom(int index) { return 387 - index * 64; }

    private void start(Entry entry) {
        endRound();
        selected = entry;
        round = entry.create().get();
    }

    private void endRound() {
        if (round != null) round.dispose();
        round = null;
    }

    private void drawMenu() {
        for (int i = 0; i < games.length; i++) {
            int y = rowBottom(i);
            painter.fillRect(90, y, 620, 54, ROW);
            painter.text(Integer.toString(i + 1), 110, y + 34, 1.5f);
            painter.text(games[i].title(), 162, y + 38, 2);
        }
        painter.text("1-5 или щелчок - выбрать игру      Esc - в холл", 90, 75, 1.5f);
    }

    private void drawRound() {
        round.draw(painter);
        painter.text(selected.controls(), 20, 51, 1.5f);
        String action = round.finished() ? "R - сыграть снова" : "R - заново";
        painter.text(action + "      Tab - выбор игры      Esc - в холл", 20, 24, 1.5f);
    }

    @Override public void dispose() {
        endRound();
    }
}
