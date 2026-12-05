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
import topit.arcade.MiniGameKind;
import topit.game.FirstDay;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.game.StorySetup;
import topit.life.StudentLife;
import topit.ui.HudOverlay;
import topit.ui.CofixMenu;
import topit.ui.WinterAtmosphere;
import topit.ui.WorldRenderer;
import topit.world.Npc;
import topit.world.World;

public class GameScreen extends ScreenAdapter {
    private final TopItGame game;
    private final GameAssets assets;
    private final World courtyardWorld;
    private final World hallWorld;
    private final World cofixWorld;
    private final GameSession session;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
    private final WorldRenderer renderer;
    private final Stage ui;
    private final HudOverlay hud;
    private final CofixMenu menu;
    private final StudentLife life;
    private final WinterAtmosphere atmosphere = new WinterAtmosphere();
    private int shownDay;
    private Npc dialogueTarget;
    private float courtyardX;
    private float courtyardY;
    private float hallX;
    private float hallY;

    public GameScreen(TopItGame game, StudentLife life, boolean firstDay) {
        this.game = game;
        this.life = life;
        this.shownDay = life.clock().day();
        this.assets = game.assets();
        this.courtyardWorld = assets.createCourtyardWorld();
        this.hallWorld = assets.createHallWorld();
        this.cofixWorld = assets.createCofixWorld();
        this.courtyardX = courtyardWorld.spawnX();
        this.courtyardY = courtyardWorld.spawnY();
        this.hallX = hallWorld.spawnX();
        this.hallY = hallWorld.spawnY();
        this.session = StorySetup.createSession(courtyardWorld, hallWorld, cofixWorld, firstDay ? life : null);
        this.renderer = new WorldRenderer(game.painter(), assets);
        this.ui = new Stage(new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT), game.painter().batch());
        this.hud = new HudOverlay(
            assets.skin(), game.painter().pixel(),
            this::openNearestDialogue,
            this::advanceDialogue,
            this::chooseDialogueOption,
            this::triggerLocationAction,
            this::returnToCourtyard
        );
        if (firstDay) hud.hideIntro();
        this.ui.addActor(hud);
        this.menu = new CofixMenu(assets.skin(), life.stats());
        this.ui.addActor(menu);
        refreshUi();
    }

    public FirstDay firstDay() {
        return session.firstDay();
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
        renderer.render(camera, background(), session, hud.inventoryOpen() ? null : dialogueTarget);
        ui.getViewport().apply();
        if (session.world() == courtyardWorld) {
            atmosphere.draw(game.painter(), ui.getCamera().combined, life.clock().lightPhase());
        }
        ui.act(delta);
        ui.draw();
    }

    private Texture background() {
        if (session.world() == hallWorld) return assets.hallTexture();
        if (session.world() == cofixWorld) return assets.cofixTexture();
        return assets.courtyardTexture();
    }

    private void update(float seconds) {
        life.update(seconds);
        atmosphere.update(seconds);
        if (life.clock().day() != shownDay) {
            startNewDay();
        }
        if (menu.isVisible()) {
            menu.handleKeys();
            refreshUi();
            return;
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
            handleDialogueKeys();
        } else {
            if (session.world() != courtyardWorld && Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
                returnToCourtyard();
                return;
            }
            if (Gdx.input.isKeyJustPressed(Keys.R)) {
                session.player().reset(session.world());
                refreshUi();
            }
            if (Gdx.input.isKeyJustPressed(Keys.E)) {
                handleInteractKey();
                followPlayer();
                return;
            }
            float dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
            float dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
            session.player().move(session.world(), dx, dy, seconds);
            refreshUi();
        }
        followPlayer();
    }

    private void handleDialogueKeys() {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            session.closeDialogue();
            refreshUi();
            return;
        }
        boolean confirm = Gdx.input.isKeyJustPressed(Keys.E) || Gdx.input.isKeyJustPressed(Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Keys.SPACE);
        int count = session.activeDialogue().availableChoices().size();
        if (count == 0) {
            if (confirm) advanceDialogue();
            return;
        }
        for (int i = 0; i < count; i++) {
            if (confirm || Gdx.input.isKeyJustPressed(Keys.NUM_1 + i)) {
                chooseDialogueOption(i);
                return;
            }
        }
    }

    private void startNewDay() {
        shownDay = life.clock().day();
        session.closeDialogue();
        returnToCourtyard();
        session.player().reset(session.world());
        refreshUi();
    }

    private void handleInteractKey() {
        dialogueTarget = findDialogueTarget();
        if (dialogueTarget != null) {
            openNearestDialogue();
            return;
        }
        triggerLocationAction();
    }

    private void triggerLocationAction() {
        if (atRegister()) {
            if (hud.inventoryOpen()) hud.toggleInventory();
            menu.open();
            refreshUi();
        } else if (session.stone().collect(session)) {
            if (!hud.inventoryOpen()) hud.toggleInventory();
            refreshUi();
        } else if (isNearArcade()) {
            Gdx.app.postRunnable(() -> game.openArcade(null));
        } else if (isNearHallEntrance()) {
            enter(hallWorld, hallX, hallY);
        } else if (isNearCofix()) {
            enter(cofixWorld, cofixWorld.spawnX(), cofixWorld.spawnY());
        } else if (isOnCofixMat() || isAtHallDoors()) {
            returnToCourtyard();
        }
    }

    private void enter(World room, float x, float y) {
        courtyardX = session.player().x();
        courtyardY = session.player().y();
        session.changeWorld(room, x, y);
        hud.setCompactStats(room == cofixWorld);
        followPlayer();
        refreshUi();
    }

    private void returnToCourtyard() {
        menu.setVisible(false);
        if (session.world() == courtyardWorld) return;
        if (session.world() == hallWorld) {
            hallX = session.player().x();
            hallY = session.player().y();
        }
        session.changeWorld(courtyardWorld, courtyardX, courtyardY);
        hud.setCompactStats(false);
        followPlayer();
        refreshUi();
    }

    private boolean isNearHallEntrance() {
        if (session.world() != courtyardWorld) return false;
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
        return session.world() == courtyardWorld && Math.abs(offset) <= GameConfig.COFIX_PORCH_HALF_WIDTH
            && Math.abs(session.player().y() - doorLine) <= GameConfig.COFIX_PORCH_DEPTH;
    }

    private boolean atRegister() {
        if (session.world() != cofixWorld) return false;
        float x = session.player().x();
        float y = session.player().y();
        return (x >= 405 && x <= 480 && y >= 230) || (x >= 595 && y >= 245);
    }

    private boolean isOnCofixMat() {
        return session.world() == cofixWorld && session.player().y() <= GameConfig.COFIX_MAT_TOP
            && Math.abs(session.player().x() - cofixWorld.spawnX()) <= GameConfig.COFIX_MAT_HALF_WIDTH;
    }

    private boolean isAtHallDoors() {
        if (session.world() != hallWorld || session.player().y() > GameConfig.HALL_EXIT_TOP) return false;
        float offset = Math.abs(session.player().x() - hallWorld.width() / 2f);
        return offset <= GameConfig.HALL_EXIT_HALF_WIDTH
            || Math.abs(offset - GameConfig.HALL_EXIT_SPACING) <= GameConfig.HALL_EXIT_HALF_WIDTH;
    }

    private float arcadeDistanceSquared() {
        float dx = session.player().x() - GameConfig.HALL_ARCADE_X;
        float dy = session.player().y() - GameConfig.HALL_ARCADE_Y;
        return dx * dx + dy * dy;
    }

    private boolean isNearArcade() {
        return session.world() == hallWorld && arcadeDistanceSquared() <= GameConfig.INTERACTION_ZONE_RADIUS * GameConfig.INTERACTION_ZONE_RADIUS;
    }

    private Npc findDialogueTarget() {
        if (session.isDialogueActive() || atRegister() || menu.isVisible()) {
            return null;
        }
        Npc nearest = session.findNearestInteractableNpc();
        if (nearest != null && isNearArcade() && arcadeDistanceSquared() < nearest.distanceSquaredTo(session.player())) {
            return null;
        }
        return nearest;
    }

    private String currentActionLabel() {
        if (menu.isVisible()) return null;
        if (atRegister()) return "Купить еду [E]";
        if (session.stone().nearby(session)) return "Взять камень [E]";
        if (isNearArcade()) {
            return "Аркада [E]";
        }
        if (isNearHallEntrance()) {
            return "Войти в холл [E]";
        }
        if (isNearCofix()) {
            return "Войти в Cofix [E]";
        }
        return null;
    }

    private String exitLabel() {
        if (session.world() == courtyardWorld) return null;
        return isOnCofixMat() || isAtHallDoors() ? "Во двор [E, Esc]" : "Во двор [Esc]";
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
            if (firstDay() != null) {
                MiniGameKind launch = firstDay().takeLaunch();
                if (launch != null) Gdx.app.postRunnable(() -> game.openArcade(launch));
            }
            refreshUi();
        }
    }

    private void refreshUi() {
        dialogueTarget = findDialogueTarget();
        hud.refresh(session, life, dialogueTarget == null ? currentActionLabel() : null, exitLabel(), dialogueTarget);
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
