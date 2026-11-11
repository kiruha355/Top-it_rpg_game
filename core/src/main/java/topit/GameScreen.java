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
    private final World world;
    private final Player player;
    private final Npc npc = new Npc(1010, 404);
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
        talk.setBounds(GameConstants.WIDTH - 196, 20, 180, 44);
        dialogueBox = new DialogueBox(painter, this::closeDialogue);
        dialogueBox.setBounds(12, 12, GameConstants.WIDTH - 24, 132);
        arcade = new PixelButton(world.isHall() ? "Е Играть" : "Е Войти", painter, () -> Gdx.app.postRunnable(this::interact));
        arcade.setBounds(16, 20, 180, 44);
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
        update(Math.min(delta, 0.05f));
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
        float halfWidth = camera.viewportWidth / 2;
        float halfHeight = camera.viewportHeight / 2;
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
        arcade.setVisible(!dialogueActive && Math.hypot(player.x() - world.arcadeX(), player.y() - world.arcadeY()) <= 80);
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
