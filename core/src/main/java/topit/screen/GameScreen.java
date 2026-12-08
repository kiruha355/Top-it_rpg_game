package topit.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import topit.TopItGame;
import topit.assets.GameAssets;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.StorySetup;
import topit.ui.HudOverlay;
import topit.ui.WorldRenderer;
import topit.world.Npc;

public class GameScreen extends ScreenAdapter {
    private final GameAssets assets;
    private final GameSession session;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
    private final WorldRenderer renderer;
    private final Stage ui;
    private final HudOverlay hud;

    public GameScreen(TopItGame game) {
        this.assets = game.assets();
        this.session = StorySetup.createCourtyardSession(assets.createCourtyardWorld());
        this.renderer = new WorldRenderer(game.painter(), assets.pixelFont());
        this.ui = new Stage(new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT), game.painter().batch());
        this.hud = new HudOverlay(
            assets.skin(),
            this::openNearestDialogue,
            this::advanceDialogue,
            this::chooseDialogueOption
        );
        this.ui.addActor(hud);
        refreshUi();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(ui);
    }

    @Override
    public void render(float delta) {
        update(Math.min(delta, GameConfig.MAX_FRAME_DELTA));
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        renderer.render(camera, assets.courtyardTexture(), session);
        ui.getViewport().apply();
        ui.act(delta);
        ui.draw();
    }

    private void update(float seconds) {
        if (Gdx.input.isKeyJustPressed(Keys.I)) {
            hud.toggleInventory();
            refreshUi();
        }
        if (session.isDialogueActive()) {
            if (Gdx.input.isKeyJustPressed(Keys.E) || Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                advanceDialogue();
            }
        } else {
            if (Gdx.input.isKeyJustPressed(Keys.R)) {
                session.player().reset(session.world());
            }
            if (Gdx.input.isKeyJustPressed(Keys.E)) {
                openNearestDialogue();
            }
            float dx = axis(Keys.D, Keys.RIGHT) - axis(Keys.A, Keys.LEFT);
            float dy = axis(Keys.W, Keys.UP) - axis(Keys.S, Keys.DOWN);
            session.player().move(session.world(), dx, dy, seconds);
            refreshUi();
        }
        followPlayer();
    }

    private float axis(int letter, int arrow) {
        return Gdx.input.isKeyPressed(letter) || Gdx.input.isKeyPressed(arrow) ? 1f : 0f;
    }

    private void followPlayer() {
        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;
        float x = MathUtils.clamp(session.player().x(), halfWidth, session.world().width() - halfWidth);
        float y = MathUtils.clamp(session.player().y(), halfHeight, session.world().height() - halfHeight);
        camera.position.set(Math.round(x), Math.round(y), 0f);
        camera.update();
    }

    private void openNearestDialogue() {
        Npc nearest = session.findNearestInteractableNpc();
        if (nearest != null && session.startDialogue(nearest)) {
            refreshUi();
        }
    }

    private void advanceDialogue() {
        if (session.isDialogueActive() && !session.activeDialogue().hasChoicesToSelect()) {
            session.advanceDialogue();
            refreshUi();
        }
    }

    private void chooseDialogueOption(int index) {
        if (session.isDialogueActive()) {
            session.chooseDialogueOption(index);
            refreshUi();
        }
    }

    private void refreshUi() {
        hud.refresh(session);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        ui.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        ui.dispose();
    }
}
