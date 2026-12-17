package topit.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import topit.DirectionKey;
import topit.TopItGame;
import topit.assets.GameAssets;
import topit.assets.GameAudio.Cue;
import topit.arcade.MiniGameKind;
import topit.game.FirstDay;
import topit.game.Campus;
import topit.game.Campus.Action;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.life.StudentLife;
import topit.ui.HudOverlay;
import topit.ui.CofixMenu;
import topit.ui.CampusMenu;
import topit.ui.WinterAtmosphere;
import topit.ui.WorldRenderer;
import topit.world.Npc;

public class GameScreen extends ScreenAdapter {
    private static final float STEP_SOUND_INTERVAL = 0.32f;

    private final TopItGame game;
    private final GameAssets assets;
    private final GameSession session;
    private final Campus campus;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
    private final WorldRenderer renderer;
    private final Stage ui;
    private final HudOverlay hud;
    private final CofixMenu menu;
    private final CampusMenu pauseMenu;
    private boolean resultsShown;
    private final StudentLife life;
    private final WinterAtmosphere atmosphere = new WinterAtmosphere();
    private int shownDay;
    private float stepTimer;
    private Npc dialogueTarget;

    public GameScreen(TopItGame game, Campus campus, boolean resumed) {
        this.game = game;
        this.campus = campus;
        session = campus.session;
        life = campus.life;
        assets = game.assets();
        shownDay = life.clock().day();
        this.renderer = new WorldRenderer(game.painter(), assets);
        this.ui = new Stage(new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT), game.painter().batch());
        this.hud = new HudOverlay(
            assets.skin(), game.painter().pixel(),
            this::openNearestDialogue,
            this::advanceDialogue,
            this::chooseDialogueOption,
            this::triggerLocationAction,
            () -> travel(Action.EXIT),
            this::pause
        );
        if (firstDay() != null || resumed) hud.hideIntro();
        hud.setCompactStats(session.world() == campus.cafe);
        this.ui.addActor(hud);
        this.menu = new CofixMenu(assets.skin(), life.stats(), () -> {
            assets.audio().play(Cue.CASH);
            game.save();
        });
        this.ui.addActor(menu);
        pauseMenu = new CampusMenu(game, life, firstDay());
        this.ui.addActor(pauseMenu);
        refreshUi();
    }

    public FirstDay firstDay() {
        return session.firstDay();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(ui);
        assets.audio().campus(true);
        hud.invalidateInventory();
        followPlayer();
        refreshUi();
    }

    @Override
    public void hide() {
        assets.audio().campus(false);
    }

    @Override
    public void render(float delta) {
        update(Math.min(delta, GameConfig.MAX_FRAME_DELTA));
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        renderer.render(camera, background(), session, hud.inventoryOpen() ? null : dialogueTarget);
        ui.getViewport().apply();
        if (session.world() == campus.yard) {
            atmosphere.draw(game.painter(), ui.getCamera().combined, life.clock().lightPhase());
        }
        hud.setVisible(!pauseMenu.isVisible());
        ui.act(delta);
        ui.draw();
    }

    private Texture background() {
        if (session.world() == campus.hall) return assets.hallTexture();
        if (session.world() == campus.cafe) return assets.cofixTexture();
        return assets.courtyardTexture();
    }

    @Override
    public void pause() {
        if (!pauseMenu.isVisible()) pauseMenu.open();
    }

    private void update(float seconds) {
        if (pauseMenu.isVisible()) {
            pauseMenu.handleKeys();
            return;
        }
        if (pauseMenu.finished() && !resultsShown && !session.isDialogueActive()) {
            resultsShown = true;
            pauseMenu.open();
            return;
        }
        if (pressed(Keys.P)) {
            pauseMenu.open();
            return;
        }
        if (menu.isVisible()) {
            menu.handleKeys();
            refreshUi();
        } else if (session.isDialogueActive()) {
            handleDialogueKeys();
        } else {
            updateWorld(seconds);
        }
        followPlayer();
    }

    private boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    private void updateWorld(float seconds) {
        if (hud.introVisible() && (pressed(Keys.ANY_KEY) || Gdx.input.justTouched())) hud.hideIntro();
        if (pressed(Keys.ESCAPE)) {
            if (hud.inventoryOpen()) hud.toggleInventory();
            else if (session.world() == campus.yard) pauseMenu.open();
            else travel(Action.EXIT);
            return;
        }
        if (pressed(Keys.I)) hud.toggleInventory();
        if (life.canEndDay() && pressed(Keys.N)) life.startNextDay();
        life.update(seconds);
        if (life.clock().day() != shownDay) {
            startNewDay();
            return;
        }
        atmosphere.update(seconds);
        if (pressed(Keys.R)) session.player().reset(session.world());
        if (pressed(Keys.E)) {
            handleInteractKey();
            return;
        }
        movePlayer(seconds);
        refreshUi();
    }

    private void movePlayer(float seconds) {
        float x = session.player().x();
        float y = session.player().y();
        float dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
        float dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
        session.player().move(session.world(), dx, dy, seconds);
        stepTimer -= seconds;
        if (stepTimer <= 0 && (x != session.player().x() || y != session.player().y())) {
            assets.audio().play(Cue.STEP);
            stepTimer = STEP_SOUND_INTERVAL;
        }
    }

    private void handleDialogueKeys() {
        if (pressed(Keys.ESCAPE)) {
            session.closeDialogue();
            refreshUi();
            return;
        }
        boolean confirm = pressed(Keys.E) || pressed(Keys.ENTER)
            || pressed(Keys.SPACE);
        int count = session.activeDialogue().availableChoices().size();
        if (count == 0) {
            if (confirm) advanceDialogue();
            return;
        }
        for (int i = 0; i < count; i++) {
            if (confirm || pressed(Keys.NUM_1 + i)) {
                chooseDialogueOption(i);
                return;
            }
        }
    }

    private void startNewDay() {
        shownDay = life.clock().day();
        hud.invalidateInventory();
        session.closeDialogue();
        if (session.world() != campus.yard) campus.travel(Action.EXIT);
        hud.setCompactStats(false);
        session.player().reset(session.world());
        game.save();
        refreshUi();
    }

    private void handleInteractKey() {
        dialogueTarget = campus.target(campus.nearby());
        if (dialogueTarget != null) openNearestDialogue();
        else triggerLocationAction();
    }

    private void triggerLocationAction() {
        Action action = campus.nearby();
        switch (action) {
            case FOOD -> {
                if (hud.inventoryOpen()) hud.toggleInventory();
                menu.open();
            }
            case STONE -> {
                if (session.stone().collect(session)) {
                    assets.audio().play(Cue.ITEM);
                    hud.invalidateInventory();
                    if (!hud.inventoryOpen()) hud.toggleInventory();
                }
            }
            case ARCADE -> Gdx.app.postRunnable(() -> game.openArcade(null));
            case HALL, CAFE, EXIT -> {
                travel(action);
                return;
            }
            case NONE -> { return; }
        }
        game.save();
        refreshUi();
    }

    private void travel(Action action) {
        campus.travel(action);
        hud.invalidateInventory();
        hud.setCompactStats(session.world() == campus.cafe);
        followPlayer();
        game.save();
        refreshUi();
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
        if (dialogueTarget != null && session.startDialogue(dialogueTarget)) {
            assets.audio().play(Cue.TALK);
            game.save();
            refreshUi();
        }
    }

    private void advanceDialogue() {
        if (session.isDialogueActive() && !session.activeDialogue().hasChoicesToSelect()) {
            session.advanceDialogue();
            game.save();
            refreshUi();
        }
    }

    private void chooseDialogueOption(int index) {
        if (session.isDialogueActive()) {
            session.chooseDialogueOption(index);
            if (firstDay() != null) {
                MiniGameKind launch = firstDay().takeLaunch();
                if (launch != null) Gdx.app.postRunnable(() -> game.openArcade(launch));
            }
            game.save();
            refreshUi();
        }
    }

    private void refreshUi() {
        Action action = menu.isVisible() ? Action.NONE : campus.nearby();
        dialogueTarget = menu.isVisible() ? null : campus.target(action);
        String exit = session.world() == campus.yard ? null : action == Action.EXIT ? "Во двор [E, Esc]" : "Во двор [Esc]";
        hud.refresh(session, life, dialogueTarget == null ? action.label : null, exit, dialogueTarget);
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
