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
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.StorySetup;
import topit.life.StudentLife;
import topit.ui.HudOverlay;
import topit.ui.WinterAtmosphere;
import topit.ui.WorldRenderer;
import topit.world.Npc;
import topit.world.World;

public class GameScreen extends ScreenAdapter {
    private final TopItGame game;
    private final GameAssets assets;
    private final World courtyardWorld;
    private final World hallWorld;
    private final GameSession session;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
    private final WorldRenderer renderer;
    private final Stage ui;
    private final HudOverlay hud;
    private final StudentLife life;
    private final WinterAtmosphere atmosphere = new WinterAtmosphere();
    private int shownDay;
    private boolean inHall;
    private boolean checkedCofixDoor;
    private float courtyardX;
    private float courtyardY;
    private float hallX;
    private float hallY;

    public GameScreen(TopItGame game, StudentLife life) {
        this.game = game;
        this.life = life;
        this.shownDay = life.clock().day();
        this.assets = game.assets();
        this.courtyardWorld = assets.createCourtyardWorld();
        this.hallWorld = assets.createHallWorld();
        this.courtyardX = courtyardWorld.spawnX();
        this.courtyardY = courtyardWorld.spawnY();
        this.hallX = hallWorld.spawnX();
        this.hallY = hallWorld.spawnY();
        this.session = StorySetup.createCourtyardSession(courtyardWorld);
        this.renderer = new WorldRenderer(game.painter(), assets.pixelFont(), assets.studentTexture());
        this.ui = new Stage(new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT), game.painter().batch());
        this.hud = new HudOverlay(
            assets.skin(),
            this::openNearestDialogue,
            this::advanceDialogue,
            this::chooseDialogueOption,
            this::triggerLocationAction,
            this::exitHall
        );
        this.ui.addActor(hud);
        refreshUi();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(ui);
        refreshUi();
    }

    @Override
    public void render(float delta) {
        update(Math.min(delta, GameConfig.MAX_FRAME_DELTA));
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        Texture background = inHall ? assets.hallTexture() : assets.courtyardTexture();
        renderer.render(camera, background, session, inHall);
        ui.getViewport().apply();
        if (!inHall) {
            atmosphere.draw(game.painter(), ui.getCamera().combined, life.clock().lightPhase());
        }
        ui.act(delta);
        ui.draw();
    }

    private void update(float seconds) {
        life.update(seconds);
        atmosphere.update(seconds);
        if (life.clock().day() != shownDay) {
            startNewDay();
        }
        if (life.resting()) {
            refreshUi();
            followPlayer();
            return;
        }
        if (hud.introVisible() && (Gdx.input.isKeyJustPressed(Keys.ANY_KEY) || Gdx.input.justTouched())) {
            hud.hideIntro();
        }
        if (Gdx.input.isKeyJustPressed(Keys.I)) {
            hud.toggleInventory();
            refreshUi();
        }
        if (session.isDialogueActive()) {
            if (Gdx.input.isKeyJustPressed(Keys.E) || Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                advanceDialogue();
            }
        } else {
            if (inHall && Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
                exitHall();
                return;
            }
            if (Gdx.input.isKeyJustPressed(Keys.R)) {
                session.player().reset(session.world());
            }
            if (Gdx.input.isKeyJustPressed(Keys.E)) {
                handleInteractKey();
            }
            float dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
            float dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
            session.player().move(session.world(), dx, dy, seconds);
            refreshUi();
        }
        followPlayer();
    }

    private void startNewDay() {
        shownDay = life.clock().day();
        session.closeDialogue();
        exitHall();
        session.player().reset(session.world());
        refreshUi();
    }

    private void handleInteractKey() {
        if (!inHall && session.findNearestInteractableNpc() != null) {
            openNearestDialogue();
            return;
        }
        triggerLocationAction();
    }

    private void triggerLocationAction() {
        if (inHall && isNearArcade()) {
            Gdx.app.postRunnable(game::openArcade);
        } else if (!inHall && isNearHallEntrance()) {
            enterHall();
        } else if (isNearCofix()) {
            checkedCofixDoor = true;
            refreshUi();
        }
    }

    private void enterHall() {
        courtyardX = session.player().x();
        courtyardY = session.player().y();
        inHall = true;
        session.changeWorld(hallWorld, hallX, hallY);
        refreshUi();
    }

    private void exitHall() {
        if (!inHall) {
            return;
        }
        hallX = session.player().x();
        hallY = session.player().y();
        inHall = false;
        session.changeWorld(courtyardWorld, courtyardX, courtyardY);
        refreshUi();
    }

    private boolean isNearHallEntrance() {
        float px = session.player().x();
        float py = session.player().y();
        return px >= GameConfig.COURTYARD_PORCH_LEFT
            && px <= GameConfig.COURTYARD_PORCH_RIGHT
            && py >= GameConfig.COURTYARD_PORCH_BOTTOM
            && py <= GameConfig.COURTYARD_PORCH_TOP;
    }

    private boolean isNearCofix() {
        float offset = session.player().x() - GameConfig.COFIX_DOOR_X;
        float doorLine = GameConfig.COFIX_DOOR_Y + offset * GameConfig.COFIX_PORCH_SLOPE;
        return !inHall && Math.abs(offset) <= GameConfig.COFIX_PORCH_HALF_WIDTH
            && Math.abs(session.player().y() - doorLine) <= GameConfig.COFIX_PORCH_DEPTH;
    }

    private boolean isNearArcade() {
        return isWithinInteractionRadius(GameConfig.HALL_ARCADE_X, GameConfig.HALL_ARCADE_Y);
    }

    private boolean isWithinInteractionRadius(float targetX, float targetY) {
        double distance = Math.hypot(session.player().x() - targetX, session.player().y() - targetY);
        return distance <= GameConfig.INTERACTION_ZONE_RADIUS;
    }

    private String currentActionLabel() {
        if (inHall && isNearArcade()) {
            return "Аркада [E]";
        }
        if (!inHall && isNearHallEntrance()) {
            return "Войти в холл [E]";
        }
        if (isNearCofix()) {
            return checkedCofixDoor ? "Кофейня закрыта" : "Cofix [E]";
        }
        return null;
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
        if (!isNearCofix()) checkedCofixDoor = false;
        hud.refresh(session, life, currentActionLabel(), inHall);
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
