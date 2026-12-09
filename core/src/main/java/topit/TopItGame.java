package topit;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import java.util.HashMap;
import java.util.Map;
import topit.arcade.ArcadeScreen;
import topit.arcade.MiniGameKind;
import topit.assets.GameAssets;
import topit.game.StorySetup;
import topit.game.CampusSave;
import topit.life.StudentLife;
import topit.screen.GameScreen;
import topit.screen.MenuScreen;
import topit.ui.Painter;

public class TopItGame extends Game {
    private final Map<String, Integer> arcadeBestScores = new HashMap<>();
    private Preferences saves;
    private String slot;
    private Painter painter;
    private GameAssets assets;
    private GameScreen gameScreen;
    private StudentLife life;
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
        CampusSave saved = null;
        if (hasSave(story)) {
            try {
                saved = CampusSave.decode(saves.getString(slot));
            } catch (RuntimeException error) {
                backupInvalidSave(error);
            }
        }
        try {
            start(story, saved);
        } catch (RuntimeException error) {
            if (saved == null) throw error;
            backupInvalidSave(error);
            start(story, null);
        }
    }

    private void backupInvalidSave(RuntimeException error) {
        Gdx.app.error("Save", "Could not resume " + slot, error);
        saves.putString(slot + ".backup", saves.getString(slot));
        saves.remove(slot);
        saves.flush();
    }

    public void restart() {
        start(gameScreen.firstDay() != null, null);
        save();
    }

    private void start(boolean story, CampusSave saved) {
        life = story ? StudentLife.firstDay() : new StudentLife(StorySetup.createCurriculum());
        gameScreen = new GameScreen(this, life, story, saved);
        replaceScreen(gameScreen);
    }

    public void mainMenu() {
        save();
        gameScreen = null;
        replaceScreen(new MenuScreen(this));
    }

    private void replaceScreen(Screen next) {
        Screen previous = getScreen();
        setScreen(next);
        if (previous != null) previous.dispose();
    }

    public void save() {
        if (gameScreen == null) return;
        saves.putString(slot, gameScreen.snapshot().encode());
        saves.flush();
    }

    public void openArcade(MiniGameKind direct) {
        if (getScreen() == gameScreen) {
            setScreen(new ArcadeScreen(painter, assets, arcadeBestScores, life, this::returnFromArcade, this::save, gameScreen.firstDay(), direct));
        }
    }

    private void returnFromArcade() {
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
