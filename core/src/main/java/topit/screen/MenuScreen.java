package topit.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import topit.TopItGame;
import topit.config.GameConfig;

public class MenuScreen extends ScreenAdapter {
    private final Stage stage;

    public MenuScreen(TopItGame game) {
        Skin skin = game.assets().skin();
        stage = new Stage(new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT), game.painter().batch());

        Table root = new Table();
        root.setFillParent(true);

        Label title = new Label(GameConfig.GAME_TITLE, skin, "title");
        Label titleShadow = new Label(GameConfig.GAME_TITLE, skin, "title-shadow");
        float shadow = GameConfig.MENU_TITLE_SHADOW_OFFSET;
        Stack titleStack = new Stack(
            new Container<>(titleShadow).padLeft(shadow).padTop(shadow),
            new Container<>(title).padRight(shadow).padBottom(shadow)
        );
        TextButton play = new TextButton(game.hasSave(true) ? "Продолжить день" : "Первый день", skin, "menu");
        play.getLabelCell().padBottom(GameConfig.MENU_BUTTON_LABEL_LIFT);
        play.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.postRunnable(game::startGame);
            }
        });

        root.add(titleStack).padBottom(GameConfig.MENU_TITLE_SPACING).row();
        root.add(play).size(GameConfig.MENU_PLAY_BUTTON_WIDTH, GameConfig.MENU_PLAY_BUTTON_HEIGHT).row();
        TextButton study = new TextButton(game.hasSave(false) ? "Продолжить учёбу" : "Учёба", skin);
        study.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.postRunnable(() -> game.startGame(false));
            }
        });
        root.add(study).size(GameConfig.MENU_PLAY_BUTTON_WIDTH, 44).padTop(14);
        stage.addActor(root);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
