package topit;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Input.Keys;
import topit.config.GameConfig;
import com.badlogic.gdx.Screen;
import topit.arcade.ArcadeScreen;
import topit.arcade.MiniGameKind;
import topit.assets.GameAssets;
import topit.game.Campus;
import topit.game.CampusSave;
import topit.screen.GameScreen;
import topit.screen.MenuScreen;
import topit.ui.Painter;

public class TopItGame extends Game {
    private Campus campus;
    private Preferences saves;
    private String slot;
    private Painter painter;
    private GameAssets assets;
    private GameScreen gameScreen;
    private final boolean skipMenu;

    public TopItGame() {
        this(false);
    }

    public TopItGame(boolean skipMenu) {
        this.skipMenu = skipMenu;
    }

    @Override
    public void create() {
        saves = Gdx.app.getPreferences("topit-campus-v1");
        painter = new Painter();
        assets = new GameAssets();
        assets.loadAll();
        painter.attachFont(assets.pixelFont());
        if (skipMenu) startGame();
        else setScreen(new MenuScreen(this));
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Keys.F11) && Gdx.graphics.supportsDisplayModeChange()) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }
        super.render();
    }

    public Painter painter() {
        return painter;
    }

    public GameAssets assets() {
        return assets;
    }

    public void startGame() {
        startGame(true);
    }

    private String slot(boolean story) {
        return story ? "story" : "study";
    }

    public boolean hasSave(boolean story) {
        return saves.contains(slot(story));
    }

    public void startGame(boolean story) {
        slot = slot(story);
        Campus loaded;
        if (hasSave(story)) {
            try {
                loaded = load(story, CampusSave.decode(saves.getString(slot)));
            } catch (RuntimeException error) {
                backupInvalidSave(error);
                loaded = load(story, null);
            }
        } else loaded = load(story, null);
        start(loaded, hasSave(story));
    }

    private Campus load(boolean story, CampusSave saved) {
        return new Campus(assets.createCourtyardWorld(), assets.createHallWorld(), assets.createCofixWorld(), story, saved);
    }

    private void backupInvalidSave(RuntimeException error) {
        Gdx.app.error("Save", "Could not resume " + slot, error);
        saves.putString(slot + ".backup", saves.getString(slot));
        saves.remove(slot);
        saves.flush();
    }

    public void restart() {
        start(load(campus.session.firstDay() != null, null), false);
        save();
    }

    private void start(Campus loaded, boolean resumed) {
        campus = loaded;
        gameScreen = new GameScreen(this, campus, resumed);
        replaceScreen(gameScreen);
    }

    public void mainMenu() {
        save();
        gameScreen = null;
        campus = null;
        replaceScreen(new MenuScreen(this));
    }

    private void replaceScreen(Screen next) {
        Screen previous = getScreen();
        setScreen(next);
        if (previous != null) previous.dispose();
    }

    public void save() {
        if (gameScreen == null) return;
        saves.putString(slot, campus.snapshot().encode());
        saves.flush();
    }

    public void openArcade(MiniGameKind direct) {
        if (getScreen() == gameScreen) {
            setScreen(new ArcadeScreen(this, campus, direct));
        }
    }

    public void returnFromArcade() {
        replaceScreen(gameScreen);
        save();
    }

    @Override
    public void pause() {
        super.pause();
        save();
    }

    @Override
    public void dispose() {
        save();
        super.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }
        if (gameScreen != null && getScreen() != gameScreen) {
            gameScreen.dispose();
        }
        if (assets != null) {
            assets.dispose();
        }
        if (painter != null) {
            painter.dispose();
        }
    }
}
