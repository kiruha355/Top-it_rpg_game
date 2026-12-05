package topit.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import topit.TopItGame;
import topit.config.GameConfig;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(GameConfig.GAME_TITLE);
        config.setWindowedMode(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT);
        config.useVsync(true);
        config.setForegroundFPS(GameConfig.FOREGROUND_FPS);
        boolean firstDay = java.util.Arrays.asList(args).contains("--first-day");
        new Lwjgl3Application(new TopItGame(firstDay), config);
    }
}
