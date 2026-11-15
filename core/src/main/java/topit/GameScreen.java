package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class GameScreen extends ScreenAdapter {
    private static final float NPC_X = 1010f;
    private static final float NPC_Y = 404f;
    private static final int ACTION_BUTTON_WIDTH = 180;
    private static final int ACTION_BUTTON_HEIGHT = 44;
    private static final int ACTION_BUTTON_MARGIN_X = 16;
    private static final int ACTION_BUTTON_MARGIN_Y = 20;
    private static final int DIALOGUE_MARGIN = 12;
    private static final int DIALOGUE_HEIGHT = 132;
    private static final double ARCADE_INTERACTION_RADIUS = 80.0;

    private final World world;
    private final Player player;
    private final Npc npc = new Npc(NPC_X, NPC_Y);
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConstants.WIDTH, GameConstants.HEIGHT, camera);
    private final WorldRenderer renderer;
    private final Stage ui;
    private final PixelButton talk;
    private final PixelButton arcade;
    private final TopItGame game;
    private final DialogueBox dialogueBox;
    private boolean dialogueActive;

    public GameScreen(TopItGame game, World.Location location) {
        world = new World(location);
        player = new Player(world);
        this.game = game;
        Painter painter = game.painter();
        renderer = new WorldRenderer(painter);
        ui = new Stage(new FitViewport(GameConstants.WIDTH, GameConstants.HEIGHT), painter.batch());
        talk = new PixelButton("Диалог", painter, this::openDialogue);
        talk.setBounds(
            GameConstants.WIDTH - ACTION_BUTTON_WIDTH - ACTION_BUTTON_MARGIN_X,
            ACTION_BUTTON_MARGIN_Y,
            ACTION_BUTTON_WIDTH,
            ACTION_BUTTON_HEIGHT
        );
        dialogueBox = new DialogueBox(painter, this::closeDialogue);
        dialogueBox.setBounds(
            DIALOGUE_MARGIN,
            DIALOGUE_MARGIN,
            GameConstants.WIDTH - DIALOGUE_MARGIN * 2,
            DIALOGUE_HEIGHT
        );
        arcade = new PixelButton(world.isHall() ? "Е Играть" : "Е Войти", painter, () -> Gdx.app.postRunnable(this::interact));
        arcade.setBounds(ACTION_BUTTON_MARGIN_X, ACTION_BUTTON_MARGIN_Y, ACTION_BUTTON_WIDTH, ACTION_BUTTON_HEIGHT);
        ui.addActor(arcade);
        ui.addActor(talk);
        ui.addActor(dialogueBox);
        updateInteraction();
    }

    @Override public void show() { Gdx.input.setInputProcessor(ui); }

    @Override public void render(float delta) {
        if (arcade.isVisible() && Gdx.input.isKeyJustPressed(Keys.E)) {
            interact();
            return;
        }
        if (world.isHall() && Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            game.openCourtyard();
            return;
        }
        update(Math.min(delta, GameConstants.MAX_FRAME_DELTA));
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        renderer.render(camera, world, npc, player, !dialogueActive && npc.isNear(player));
        ui.getViewport().apply();
        ui.act(delta);
        ui.draw();
    }

    private void update(float seconds) {
        if (!dialogueActive) {
            if (Gdx.input.isKeyJustPressed(Keys.R)) player.reset(world);
            float dx = Boolean.compare(DirectionKey.RIGHT.held(), DirectionKey.LEFT.held());
            float dy = Boolean.compare(DirectionKey.UP.held(), DirectionKey.DOWN.held());
            player.move(world, dx, dy, seconds);
        }
        updateInteraction();
        followPlayer();
    }

    private void followPlayer() {
        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;
        float x = MathUtils.clamp(player.x(), halfWidth, world.width() - halfWidth);
        float y = MathUtils.clamp(player.y(), halfHeight, world.height() - halfHeight);
        camera.position.set(Math.round(x), Math.round(y), 0);
        camera.update();
    }

    private void interact() {
        if (world.isHall()) game.openArcade();
        else game.openHall();
    }

    private void openDialogue() {
        if (!npc.isNear(player) || dialogueActive) return;
        dialogueActive = true;
        updateInteraction();
    }

    private void closeDialogue() {
        dialogueActive = false;
        updateInteraction();
    }

    private void updateInteraction() {
        boolean nearArcade = Math.hypot(player.x() - world.arcadeX(), player.y() - world.arcadeY()) <= ARCADE_INTERACTION_RADIUS;
        arcade.setVisible(!dialogueActive && nearArcade);
        talk.setVisible(!world.isHall() && !dialogueActive && npc.isNear(player));
        dialogueBox.setVisible(dialogueActive);
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height);
        ui.getViewport().update(width, height, true);
    }

    @Override public void dispose() {
        renderer.dispose();
        ui.dispose();
        world.dispose();
    }
}
