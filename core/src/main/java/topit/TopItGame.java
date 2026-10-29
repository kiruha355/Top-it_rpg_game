package topit;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import topit.assets.GameAssets;
import topit.screen.GameScreen;
import topit.screen.MenuScreen;
import topit.ui.Painter;

public class TopItGame extends Game {
    private Painter painter;
    private GameAssets assets;

    @Override
    public void create() {
        painter = new Painter();
        assets = new GameAssets();
        assets.loadAll();
        setScreen(new MenuScreen(this));
    }

    public Painter painter() {
        return painter;
    }

    public GameAssets assets() {
        return assets;
    }

    public void startGame() {
        Screen current = getScreen();
        setScreen(new GameScreen(this));
        if (current != null) {
            current.dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }
        if (assets != null) {
            assets.dispose();
        }
        if (painter != null) {
            painter.dispose();
        }
    }
}
