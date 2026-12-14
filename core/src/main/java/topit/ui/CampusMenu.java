package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import topit.TopItGame;
import topit.config.GameConfig;
import topit.assets.GameAudio;
import topit.game.FirstDay;
import topit.life.StudentLife;

public final class CampusMenu extends Table {
    private final TopItGame game;
    private final Skin skin;
    private final StudentLife life;
    private final FirstDay story;
    private final Table panel = new Table();
    private boolean confirming;

    public CampusMenu(TopItGame game, StudentLife life, FirstDay story) {
        this.game = game;
        this.life = life;
        this.story = story;
        skin = game.assets().skin();
        setFillParent(true);
        setTouchable(Touchable.enabled);
        panel.setBackground(skin.getDrawable("panel-dark"));
        panel.pad(22);
        add(panel);
        setVisible(false);
    }

    public boolean finished() {
        return story == null ? life.plan().allDone() : story.finished();
    }

    public void open() {
        confirming = false;
        setVisible(true);
        panel.clearChildren();
        if (finished()) showResults();
        else panel.add(new Label("Пауза", skin, "speaker")).padBottom(12).row();
        button(finished() ? "Свободная игра [Enter]" : "Продолжить [P]", this::close);
        if (life.canEndDay()) button("Завершить день [N]", this::nextDay);
        addSoundSettings();
        button("Начать заново [R]", this::confirmRestart);
        button("Сохранить и выйти в меню [M]", this::leave);
    }

    private void addSoundSettings() {
        GameAudio audio = game.assets().audio();
        button("Громкость  " + audio.volume() + "% [V]", this::changeVolume);
        button("Музыка  " + (audio.musicEnabled() ? "вкл." : "выкл.") + " [B]", this::toggleMusic);
    }

    private void changeVolume() {
        game.assets().audio().changeVolume();
        open();
    }

    private void toggleMusic() {
        game.assets().audio().toggleMusic();
        open();
    }

    private void showResults() {
        String title = story == null ? "Учёба завершена" : "Допуск к полётам получен!";
        panel.add(new Label(title, skin, "speaker")).padBottom(10).row();
        String result = story == null ? "Все работы сданы" : "Все испытания пройдены";
        panel.add(new Label(result, skin)).row();
        String stats = life.clock().timeText() + "     " + life.stats().money() + " руб.     "
            + "Силы " + HudOverlay.amount(life.stats().energy()) + " / " + GameConfig.MAX_ENERGY;
        panel.add(new Label(stats, skin, "accent")).pad(10).row();
    }

    private void confirmRestart() {
        confirming = true;
        panel.clearChildren();
        panel.add(new Label("Начать заново?", skin, "speaker")).row();
        panel.add(new Label("Прогресс этого режима будет заменён.", skin, "small")).pad(12).row();
        button("Начать заново [Enter]", this::restart);
        button("Отмена [Esc]", this::open);
    }

    private void button(String text, Runnable action) {
        TextButton button = Buttons.create(skin, text, "default", action);
        panel.add(button).width(410).height(42).padTop(8).row();
    }

    public void handleKeys() {
        if (confirming) {
            if (pressed(Keys.ENTER)) restart();
            else if (pressed(Keys.ESCAPE)) open();
        } else if (pressed(Keys.ESCAPE) || pressed(Keys.P) || pressed(Keys.ENTER)) close();
        else if (pressed(Keys.V)) changeVolume();
        else if (pressed(Keys.B)) toggleMusic();
        else if (pressed(Keys.R)) confirmRestart();
        else if (pressed(Keys.M)) leave();
        else if (pressed(Keys.N) && life.canEndDay()) nextDay();
    }

    private boolean pressed(int key) {
        return Gdx.input.isKeyJustPressed(key);
    }

    private void nextDay() {
        life.startNextDay();
        close();
    }

    private void leave() {
        Gdx.app.postRunnable(game::mainMenu);
    }

    private void restart() {
        Gdx.app.postRunnable(game::restart);
    }

    private void close() {
        setVisible(false);
    }
}
