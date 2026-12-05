package topit;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import java.util.HashMap;
import java.util.Map;
import topit.arcade.ArcadeScreen;
import topit.arcade.MiniGameKind;
import topit.assets.GameAssets;
import topit.game.StorySetup;
import topit.life.PreferencesRestStore;
import topit.life.StudentLife;
import topit.screen.GameScreen;
import topit.screen.MenuScreen;
import topit.ui.Painter;

public class TopItGame extends Game {
    private final Map<String, Integer> arcadeBestScores = new HashMap<>();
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

    public void startGame(boolean firstDay) {
        Screen current = getScreen();
        life = firstDay ? StudentLife.firstDay() : new StudentLife(StorySetup.createCurriculum(), new PreferencesRestStore(), System::currentTimeMillis);
        gameScreen = new GameScreen(this, life, firstDay);
        setScreen(gameScreen);
        if (current != null) {
            current.dispose();
        }
    }

    public void openArcade(MiniGameKind direct) {
        if (getScreen() == gameScreen) {
            setScreen(new ArcadeScreen(painter, assets, arcadeBestScores, life, this::returnFromArcade, gameScreen.firstDay(), direct));
        }
    }

    private void returnFromArcade() {
        Screen arcade = getScreen();
        setScreen(gameScreen);
        if (arcade != null) {
            arcade.dispose();
        }
    }

    @Override
    public void dispose() {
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
