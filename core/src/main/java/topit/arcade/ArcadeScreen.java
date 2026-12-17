package topit.arcade;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.Preferences;
import topit.TopItGame;
import topit.game.Campus;
import topit.assets.GameAudio.Cue;
import java.util.function.Supplier;
import topit.arcade.blocks.BlocksGame;
import topit.arcade.chamber.ChamberGame;
import topit.arcade.platform.PlatformGame;
import topit.arcade.rhythm.RhythmGame;
import topit.arcade.snake.SnakeGame;
import topit.assets.GameAssets;
import topit.config.GameConfig;
import topit.life.StudentLife;
import topit.game.FirstDay;
import topit.arcade.ArcadeRound.State;
import topit.ui.Painter;
import topit.ui.HeartBar;

public final class ArcadeScreen extends ScreenAdapter {
    private record Entry(MiniGameKind kind, String controls, Supplier<MiniGame> create) {
        String title() { return kind.title(); }
    }

    private static final int MENU_LEFT = 90;
    private static final int MENU_ROW_WIDTH = 620;
    private static final int MENU_ROW_HEIGHT = 54;
    private static final int MENU_FIRST_ROW_Y = 387;
    private static final int MENU_ROW_STEP = 64;
    private static final int MENU_HEADER_Y = 486;
    private static final int MENU_INDEX_OFFSET_X = 20;
    private static final int MENU_INDEX_OFFSET_Y = 34;
    private static final int MENU_TITLE_OFFSET_X = 72;
    private static final int MENU_TITLE_OFFSET_Y = 38;
    private static final int MENU_BEST_OFFSET_X = 430;
    private static final int MENU_TASK_OFFSET_X = 300;
    private static final int MENU_STATUS_Y = 110;
    private static final int RESULT_Y = 540;
    private static final int MENU_FOOTER_Y = 75;
    private static final int HUD_LEFT = GameConfig.ARCADE_FIELD_LEFT;
    private static final int CONTROLS_Y = 51;
    private static final int ACTIONS_Y = 24;
    private static final float SMALL_TEXT_SCALE = 1.5f;
    private static final float TITLE_TEXT_SCALE = 2f;
    private static final float HEADER_TEXT_SCALE = 2.5f;
    private static final int MODE_BUTTON_X = 410;
    private static final int MODE_BUTTON_Y = 450;
    private static final int MODE_BUTTON_WIDTH = 300;
    private static final int MODE_BUTTON_HEIGHT = 48;
    private static final int MODE_BUTTON_TEXT_OFFSET_X = 20;
    private static final int MODE_BUTTON_TEXT_OFFSET_Y = 33;
    private static final int MESSAGE_BOX_LEFT = 95;
    private static final int MESSAGE_BOX_BOTTOM = 195;
    private static final int MESSAGE_BOX_WIDTH = 610;
    private static final int MESSAGE_BOX_HEIGHT = 166;
    private static final int MESSAGE_TEXT_X = 120;
    private static final int MESSAGE_TITLE_Y = 330;
    private static final int MESSAGE_BODY_Y = 286;
    private static final int MESSAGE_ACTION_Y = 240;
    private static final int PAUSE_BOX_WIDTH = 340;
    private static final int PAUSE_BOX_HEIGHT = 92;
    private static final int PAUSE_BOX_BORDER = 3;
    private static final int PAUSE_TITLE_OFFSET_X = 132;
    private static final int PAUSE_TITLE_OFFSET_Y = 66;
    private static final int PAUSE_HINT_OFFSET_X = 107;
    private static final int PAUSE_HINT_OFFSET_Y = 32;

    private static final Color BACKGROUND = Painter.rgb(17, 24, 34);
    private static final Color ROW = Painter.rgb(40, 54, 68);
    private static final Color RECORD_COLOR = Painter.rgb(121, 231, 207);
    private static final Color PAUSE_BOX = Painter.rgb(24, 34, 48);
    private static final Color PAUSE_BORDER = Painter.rgb(118, 135, 156);
    private static final Color TASK_COLOR = Painter.rgb(245, 206, 102);
    private static final Color WARNING_COLOR = Painter.rgb(240, 128, 112);

    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT);
    private final Entry[] games;
    private final Preferences scores = Gdx.app.getPreferences("topit-scores");
    private final Painter painter;
    private final HeartBar hearts;
    private final TopItGame game;
    private final StudentLife life;
    private final FirstDay day;
    private boolean practice;
    private final Vector2 pointer = new Vector2();
    private ArcadeRound round;
    private Entry selected;

    public ArcadeScreen(TopItGame game, Campus campus, MiniGameKind direct) {
        this.game = game;
        painter = game.painter();
        hearts = new HeartBar(painter.pixel());
        hearts.setPosition(GameConfig.VIEWPORT_WIDTH - hearts.getPrefWidth() - HUD_LEFT, RESULT_Y - 20);
        life = campus.life;
        day = campus.session.firstDay();
        practice = direct == null && (day != null || life.plan().allDone());
        games = entries(game.assets());
        for (Entry entry : games) {
            if (entry.kind() == direct) start(entry);
        }
    }

    private Entry[] entries(GameAssets assets) {
        return new Entry[] {
            new Entry(MiniGameKind.SNAKE, "Стрелки или WASD - поворот   Enter - далее", SnakeGame::new),
            new Entry(
                MiniGameKind.CHAMBER,
                "WASD/стрелки - ходьба   Мышь+ЛКМ - огонь   Пробел - перекат   Enter - далее",
                () -> new ChamberGame(viewport, assets.chamberSprites(), assets.audio())
            ),
            new Entry(MiniGameKind.BLOCKS, "A/D - сдвиг   W - поворот   S - быстрее   или стрелки   Пробел - сброс", BlocksGame::new),
            new Entry(MiniGameKind.PLATFORM, "A/D или стрелки - бег   W/вверх/пробел - прыжок   Enter - далее", PlatformGame::new),
            new Entry(MiniGameKind.RHYTHM, "Стрелки или WASD - в такт у линии   Enter - далее", () -> new RhythmGame(assets.audio()))
        };
    }

    @Override public void show() { Gdx.input.setInputProcessor(null); }
    @Override public void resize(int width, int height) { viewport.update(width, height, true); }

    @Override public void pause() {
        if (round != null && round.state() == State.PLAYING) round.togglePause();
    }

    @Override public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            game.returnFromArcade();
            return;
        }
        float seconds = Math.min(delta, GameConfig.MAX_FRAME_DELTA);
        if (round == null || round.state() != State.PAUSED) life.recover(seconds);
        if (round == null) selectGame();
        else if (handleRound(seconds)) {
            game.returnFromArcade();
            return;
        }
        ScreenUtils.clear(BACKGROUND);
        viewport.apply();
        painter.batch().setProjectionMatrix(viewport.getCamera().combined);
        painter.batch().begin();
        if (round == null) drawMenu();
        else drawRound();
        painter.batch().end();
    }

    private void selectGame() {
        boolean tapped = Gdx.input.justTouched();
        if (tapped) viewport.unproject(pointer.set(Gdx.input.getX(), Gdx.input.getY()));
        boolean modeClicked = tapped
                && pointer.x >= MODE_BUTTON_X && pointer.x <= MODE_BUTTON_X + MODE_BUTTON_WIDTH
                && pointer.y >= MODE_BUTTON_Y && pointer.y <= MODE_BUTTON_Y + MODE_BUTTON_HEIGHT;
        if (Gdx.input.isKeyJustPressed(Keys.T) || modeClicked) {
            practice = !practice;
            return;
        }
        for (int i = 0; i < games.length; i++) {
            float bottom = rowBottom(i);
            boolean clicked = tapped
                    && pointer.x >= MENU_LEFT && pointer.x <= MENU_LEFT + MENU_ROW_WIDTH
                    && pointer.y >= bottom && pointer.y <= bottom + MENU_ROW_HEIGHT;
            if (clicked || Gdx.input.isKeyJustPressed(Keys.NUM_1 + i)) {
                start(games[i]);
                return;
            }
        }
    }

    private static int rowBottom(int index) { return MENU_FIRST_ROW_Y - index * MENU_ROW_STEP; }

    private boolean assigned(MiniGameKind kind) {
        return day == null ? life.isTask(kind) : day.activeGame() == kind;
    }

    private void start(Entry entry) {
        if (day != null && !day.unlocked(entry.kind())) return;
        endRound();
        if (!practice && assigned(entry.kind()) && life.block() != StudentLife.Block.NONE) return;
        selected = entry;
        round = new ArcadeRound(entry.create().get(), entry.kind(), life, day, practice);
    }

    private boolean handleRound(float seconds) {
        boolean confirm = Gdx.input.isKeyJustPressed(Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Keys.E) || Gdx.input.justTouched();
        if (Gdx.input.isKeyJustPressed(Keys.TAB)) {
            endRound();
        } else if (round.state() == State.WON) {
            return confirm;
        } else if (round.state() == State.READY) {
            if (confirm) round.begin();
        } else if (Gdx.input.isKeyJustPressed(Keys.R) || (confirm && round.state() == State.LOST)) {
            if (!life.resting() || practice) {
                start(selected);
                if (round != null) round.begin();
            }
        } else if (Gdx.input.isKeyJustPressed(Keys.P)) {
            round.togglePause();
        } else if (round.state() == State.PLAYING) {
            round.update(seconds);
            if (round.state() == State.WON) game.assets().audio().play(Cue.WIN);
            if (round.state() == State.WON || round.state() == State.LOST) game.save();
        }
        return false;
    }

    private String failureText() {
        int failed = life.failedAttempts(selected.kind());
        if (life.resting()) return life.restText();
        if (failed == 0) return "Три поражения. Потеряно полсердца.";
        return "Поражений " + failed + " из " + GameConfig.FAILURES_PER_PENALTY + ". За три теряешь полсердца.";
    }

    private String blockText() {
        switch (life.block()) {
            case RESTING:
                return life.restText();
            case HUNGRY:
                return "Перед сдачей задания поешь в Cofix у дома № 7.";
            default:
                return null;
        }
    }

    private void endRound() {
        if (round == null) return;
        String key = selected.kind().name();
        if (round.game.score() > scores.getInteger(key)) scores.putInteger(key, round.game.score()).flush();
        round.game.dispose();
        round = null;
    }

    private void drawMenu() {
        painter.text("Аркадный автомат", MENU_LEFT, MENU_HEADER_Y, HEADER_TEXT_SCALE);
        painter.fillRect(MODE_BUTTON_X, MODE_BUTTON_Y, MODE_BUTTON_WIDTH, MODE_BUTTON_HEIGHT, ROW);
        painter.text(
            practice ? "Свободная игра [T]" : "Задания [T]",
            MODE_BUTTON_X + MODE_BUTTON_TEXT_OFFSET_X,
            MODE_BUTTON_Y + MODE_BUTTON_TEXT_OFFSET_Y,
            TITLE_TEXT_SCALE,
            TASK_COLOR
        );
        for (int i = 0; i < games.length; i++) {
            int y = rowBottom(i);
            painter.fillRect(MENU_LEFT, y, MENU_ROW_WIDTH, MENU_ROW_HEIGHT, ROW);
            painter.text(Integer.toString(i + 1), MENU_LEFT + MENU_INDEX_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE);
            painter.text(games[i].title(), MENU_LEFT + MENU_TITLE_OFFSET_X, y + MENU_TITLE_OFFSET_Y, TITLE_TEXT_SCALE);
            if (day != null && !day.unlocked(games[i].kind())) {
                painter.text("закрыто", MENU_LEFT + MENU_TASK_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE, PAUSE_BORDER);
            } else if (!practice && assigned(games[i].kind())) {
                painter.text("задание", MENU_LEFT + MENU_TASK_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE, TASK_COLOR);
            }
            int best = scores.getInteger(games[i].kind().name());
            if (best > 0) {
                painter.text("Рекорд: " + best, MENU_LEFT + MENU_BEST_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE, RECORD_COLOR);
            }
        }
        String block = blockText();
        if (practice) {
            painter.text("Сердца сохраняются. Для сдачи заданий нажми T.", MENU_LEFT, MENU_STATUS_Y, SMALL_TEXT_SCALE, RECORD_COLOR);
        } else if (block != null) {
            painter.text(block, MENU_LEFT, MENU_STATUS_Y, SMALL_TEXT_SCALE, WARNING_COLOR);
        } else if (day != null && !day.finished()) {
            painter.text("Новые игры открываются в разговорах", MENU_LEFT, MENU_STATUS_Y, SMALL_TEXT_SCALE, TASK_COLOR);
        }
        painter.text("1-5 или щелчок - выбрать игру      Esc - назад", MENU_LEFT, MENU_FOOTER_Y, SMALL_TEXT_SCALE);
    }

    private void drawRound() {
        round.game.draw(painter);
        hearts.setHearts(life.stats().energy());
        hearts.draw(painter.batch(), 1f);
        switch (round.state()) {
            case READY -> message(selected.title(), round.goal, "Начать [Enter]", TASK_COLOR);
            case WON -> message("Зачтено!   +" + GameConfig.TASK_REWARD_MONEY + " руб.",
                day == null ? studyResult() : day.nextStop(), "Вернуться [Enter]", RECORD_COLOR);
            case LOST -> message("Попробуй ещё раз", failureText(),
                life.resting() ? "Вернуться [Esc]" : "Повторить [Enter]", TASK_COLOR);
            case PAUSED -> drawPauseOverlay();
            case PLAYING -> {
                if (round.goal != null) painter.text(round.goal, HUD_LEFT, RESULT_Y, SMALL_TEXT_SCALE, TASK_COLOR);
            }
            case FINISHED -> { }
        }
        String controls = day != null && round.goal != null
            ? selected.controls().replace("   Enter - далее", "") : selected.controls();
        painter.text(controls, HUD_LEFT, CONTROLS_Y, SMALL_TEXT_SCALE);
        String action = switch (round.state()) {
            case PLAYING, PAUSED -> "P - пауза     R - заново     ";
            case FINISHED -> "R - сыграть снова     ";
            default -> "";
        };
        painter.text(action + "Tab - выбор игры     Esc - назад", HUD_LEFT, ACTIONS_Y, SMALL_TEXT_SCALE);
    }

    private String studyResult() {
        if (life.plan().allDone()) return "Все работы сданы!";
        if (life.canEndDay()) return "Все работы на сегодня сданы.";
        return "Следующее задание ищи в рюкзаке.";
    }

    private void message(String title, String text, String action, Color color) {
        painter.fillRect(
            MESSAGE_BOX_LEFT - PAUSE_BOX_BORDER,
            MESSAGE_BOX_BOTTOM - PAUSE_BOX_BORDER,
            MESSAGE_BOX_WIDTH + PAUSE_BOX_BORDER * 2,
            MESSAGE_BOX_HEIGHT + PAUSE_BOX_BORDER * 2,
            PAUSE_BORDER
        );
        painter.fillRect(MESSAGE_BOX_LEFT, MESSAGE_BOX_BOTTOM, MESSAGE_BOX_WIDTH, MESSAGE_BOX_HEIGHT, PAUSE_BOX);
        painter.text(title, MESSAGE_TEXT_X, MESSAGE_TITLE_Y, TITLE_TEXT_SCALE, color);
        painter.text(text, MESSAGE_TEXT_X, MESSAGE_BODY_Y, SMALL_TEXT_SCALE);
        painter.text(action, MESSAGE_TEXT_X, MESSAGE_ACTION_Y, TITLE_TEXT_SCALE, RECORD_COLOR);
    }

    private void drawPauseOverlay() {
        int left = (GameConfig.VIEWPORT_WIDTH - PAUSE_BOX_WIDTH) / 2;
        int bottom = (GameConfig.VIEWPORT_HEIGHT - PAUSE_BOX_HEIGHT) / 2;
        painter.fillRect(
            left - PAUSE_BOX_BORDER,
            bottom - PAUSE_BOX_BORDER,
            PAUSE_BOX_WIDTH + PAUSE_BOX_BORDER * 2,
            PAUSE_BOX_HEIGHT + PAUSE_BOX_BORDER * 2,
            PAUSE_BORDER
        );
        painter.fillRect(left, bottom, PAUSE_BOX_WIDTH, PAUSE_BOX_HEIGHT, PAUSE_BOX);
        painter.text("ПАУЗА", left + PAUSE_TITLE_OFFSET_X, bottom + PAUSE_TITLE_OFFSET_Y, HEADER_TEXT_SCALE);
        painter.text("P - продолжить", left + PAUSE_HINT_OFFSET_X, bottom + PAUSE_HINT_OFFSET_Y, SMALL_TEXT_SCALE, RECORD_COLOR);
    }

    @Override public void dispose() {
        endRound();
    }
}
