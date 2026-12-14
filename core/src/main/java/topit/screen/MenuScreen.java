package topit.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import topit.TopItGame;
import topit.ui.Buttons;
import topit.config.GameConfig;

public class MenuScreen extends ScreenAdapter {
    private final Stage stage;
    private final TopItGame game;

    public MenuScreen(TopItGame game) {
        this.game = game;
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
        String titlePlay = game.hasSave(true) ? "Продолжить день" : "Первый день";
        TextButton play = Buttons.create(skin, titlePlay, "menu", () -> Gdx.app.postRunnable(game::startGame));
        play.getLabelCell().padBottom(GameConfig.MENU_BUTTON_LABEL_LIFT);
        root.add(titleStack).padBottom(GameConfig.MENU_TITLE_SPACING).row();
        root.add(play).size(GameConfig.MENU_PLAY_BUTTON_WIDTH, GameConfig.MENU_PLAY_BUTTON_HEIGHT).row();
        String titleStudy = game.hasSave(false) ? "Продолжить учёбу" : "Учёба";
        TextButton study = Buttons.create(skin, titleStudy, "default", () -> Gdx.app.postRunnable(() -> game.startGame(false)));
        root.add(study).size(GameConfig.MENU_PLAY_BUTTON_WIDTH, 44).padTop(14).row();
        Label keys = new Label("1, 2   Выбор режима       F11   На весь экран", skin, "small");
        root.add(keys).padTop(24);
        stage.addActor(root);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.NUM_1)) {
            Gdx.app.postRunnable(game::startGame);
        } else if (Gdx.input.isKeyJustPressed(Keys.NUM_2)) {
            Gdx.app.postRunnable(() -> game.startGame(false));
        }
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
