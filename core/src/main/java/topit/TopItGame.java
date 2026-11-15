package topit;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import java.util.HashMap;
import java.util.Map;
import topit.arcade.ArcadeScreen;

public class TopItGame extends Game {
    private final Map<String, Integer> arcadeBestScores = new HashMap<>();
    private Painter painter;
    private GameScreen hall;
    private GameScreen courtyard;

    @Override public void create() {
        painter = new Painter();
        setScreen(new MenuScreen(this));
    }

    public Painter painter() { return painter; }

    public void startGame() {
        Screen menu = getScreen();
        hall = new GameScreen(this, World.Location.HALL);
        setScreen(hall);
        menu.dispose();
    }

    public void openArcade() {
        if (getScreen() == hall) setScreen(new ArcadeScreen(painter, arcadeBestScores, this::returnToHall));
    }

    public void openCourtyard() {
        if (courtyard == null) courtyard = new GameScreen(this, World.Location.COURTYARD);
        setScreen(courtyard);
    }

    public void openHall() { setScreen(hall); }

    private void returnToHall() {
        Screen arcade = getScreen();
        openHall();
        arcade.dispose();
    }

    @Override public void dispose() {
        super.dispose();
        if (getScreen() != null) getScreen().dispose();
        if (courtyard != null && getScreen() != courtyard) courtyard.dispose();
        if (hall != null && getScreen() != hall) hall.dispose();
        painter.dispose();
    }
}
