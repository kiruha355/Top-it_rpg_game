package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class MenuScreen extends ScreenAdapter {
    private static final int TITLE_SCALE = 7;
    private static final int TITLE_VERTICAL_OFFSET = 130;
    private static final Color TITLE_COLOR = Painter.rgb(230, 240, 250);
    private static final Color TITLE_SHADOW = Painter.rgb(56, 76, 99);
    private final PixelFont title = new PixelFont("Топ топ айти");
    private final Painter painter;
    private final Stage stage;

    public MenuScreen(TopItGame game) {
        painter = game.painter();
        stage = new Stage(new FitViewport(GameConstants.WIDTH, GameConstants.HEIGHT), painter.batch());
        PixelButton play = new PixelButton("Играть", painter, () -> Gdx.app.postRunnable(game::startGame));
        play.setPosition((GameConstants.WIDTH - play.getWidth()) / 2f, (GameConstants.HEIGHT - play.getHeight()) / 2f);
        stage.addActor(play);
    }

    @Override public void show() { Gdx.input.setInputProcessor(stage); }

    @Override public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        stage.getViewport().apply();
        stage.act(delta);
        drawTitle();
        stage.draw();
    }

    private void drawTitle() {
        SpriteBatch batch = painter.batch();
        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        int x = (GameConstants.WIDTH - title.width(TITLE_SCALE)) / 2;
        int y = GameConstants.HEIGHT / 2 + TITLE_VERTICAL_OFFSET - title.height(TITLE_SCALE);
        title.draw(painter, x + TITLE_SCALE, y - TITLE_SCALE, TITLE_SCALE, TITLE_SHADOW);
        title.draw(painter, x, y, TITLE_SCALE, TITLE_COLOR);
        batch.end();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
}
