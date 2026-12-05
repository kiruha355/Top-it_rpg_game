package topit.arcade;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.Map;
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
import topit.life.StudyTask;
import topit.ui.Painter;
import topit.ui.HeartBar;

public final class ArcadeScreen extends ScreenAdapter {
    private static final class Entry {
        private final MiniGameKind kind;
        private final String controls;
        private final Supplier<MiniGame> create;

        private Entry(MiniGameKind kind, String controls, Supplier<MiniGame> create) {
            this.kind = kind;
            this.controls = controls;
            this.create = create;
        }

        private MiniGameKind kind() { return kind; }
        private String title() { return kind.title(); }
        private String controls() { return controls; }
        private Supplier<MiniGame> create() { return create; }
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
    private final Map<String, Integer> bestScores;
    private final Painter painter;
    private final HeartBar hearts;
    private final Runnable leave;
    private final StudentLife life;
    private final FirstDay day;
    private boolean practice;
    private boolean trial;
    private boolean ready;
    private boolean cleared;
    private final int openedOnDay;
    private final Vector2 pointer = new Vector2();
    private MiniGame round;
    private Entry selected;
    private boolean paused;
    private boolean resumed;
    private boolean resultReported;
    private String resultText;
    private Color resultColor = Color.WHITE;

    public ArcadeScreen(Painter painter, GameAssets assets, Map<String, Integer> bestScores, StudentLife life, Runnable leave, FirstDay day, MiniGameKind direct) {
        this.painter = painter;
        hearts = new HeartBar(painter.pixel());
        hearts.setPosition(GameConfig.VIEWPORT_WIDTH - hearts.getPrefWidth() - HUD_LEFT, RESULT_Y - 20);
        this.bestScores = bestScores;
        this.life = life;
        this.day = day;
        practice = day != null && direct == null;
        this.openedOnDay = life.clock().day();
        this.leave = leave;
        this.games = new Entry[] {
            new Entry(MiniGameKind.SNAKE, "Стрелки или WASD - поворот", SnakeGame::new),
            new Entry(
                MiniGameKind.CHAMBER,
                "WASD/стрелки - ходьба   Мышь+ЛКМ - огонь   Пробел - перекат   Enter - далее",
                () -> new ChamberGame(viewport, assets.chamberSprites(), assets.chamberPulseSound())
            ),
            new Entry(MiniGameKind.BLOCKS, "A/D - сдвиг   W - поворот   S - быстрее   или стрелки   Пробел - сброс", BlocksGame::new),
            new Entry(MiniGameKind.PLATFORM, "A/D или стрелки - бег    W, вверх или пробел - удерживай для высокого прыжка", PlatformGame::new),
            new Entry(MiniGameKind.RHYTHM, "Стрелки или WASD - нажимать в такт у линии", () -> new RhythmGame(assets.rhythmClickSound()))
        };
        if (direct != null) {
            for (Entry entry : games) {
                if (entry.kind() == direct) start(entry);
            }
        }
    }

    @Override public void show() { Gdx.input.setInputProcessor(null); }
    @Override public void resize(int width, int height) { viewport.update(width, height, true); }

    @Override public void resume() { resumed = true; }

    @Override public void render(float delta) {
        if (resumed) {
            delta = 0;
            resumed = false;
        }
        life.update(Math.min(delta, GameConfig.MAX_FRAME_DELTA));
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE) || (round == null && life.clock().day() != openedOnDay)) {
            recordBestScore();
            leave.run();
            return;
        }
        boolean confirm = Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.E);
        if (round == null) {
            selectGame();
        } else if (trial && cleared && (confirm || Gdx.input.justTouched())) {
            leave.run();
            return;
        } else if (trial && ready) {
            if (confirm || Gdx.input.justTouched()) ready = false;
        } else if (trial && resultReported && !life.resting() && (confirm || Gdx.input.justTouched())) {
            start(selected);
            ready = false;
        } else if (Gdx.input.isKeyJustPressed(Keys.R)) {
            start(selected);
        } else if (Gdx.input.isKeyJustPressed(Keys.TAB)) {
            endRound();
        } else if (!cleared && !round.finished() && Gdx.input.isKeyJustPressed(Keys.P)) {
            paused = !paused;
        } else if (!cleared && !round.finished() && !paused) {
            round.update(Math.min(delta, GameConfig.MAX_FRAME_DELTA));
            recordBestScore();
            reportResultOnce();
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
        if (Gdx.input.isKeyJustPressed(Keys.T) || (tapped && pointer.x >= 410 && pointer.x <= 710
                && pointer.y >= 448 && pointer.y <= 502)) {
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

    private void start(Entry entry) {
        if (day != null && !day.unlocked(entry.kind())) return;
        if (!practice && life.block() != StudentLife.Block.NONE) {
            endRound();
            return;
        }
        endRound();
        trial = !practice && day != null && day.activeGame() == entry.kind();
        ready = trial;
        cleared = false;
        selected = entry;
        round = entry.create().get();
        paused = false;
        resultReported = false;
        resultText = null;
    }

    private void reportResultOnce() {
        if (trial && !resultReported && round.trialPassed()) {
            cleared = day.pass(selected.kind());
            resultReported = true;
            return;
        }
        if (resultReported || !round.finished()) {
            return;
        }
        resultReported = true;
        if (practice) return;
        if (trial) {
            day.fail(selected.kind());
            return;
        }
        StudyTask active = life.plan().activeTaskFor(selected.kind());
        String task = active == null ? selected.title() : active.title();
        switch (life.reportResult(selected.kind(), round.passed())) {
            case PASSED:
                resultText = "Зачтено: " + task + "   +" + GameConfig.TASK_REWARD_MONEY + " руб.   еда -" + GameConfig.TASK_FOOD_COST;
                resultColor = Color.LIME;
                break;
            case FAILED:
                resultText = failureText();
                resultColor = WARNING_COLOR;
                break;
            case EXHAUSTED:
                resultText = "Силы кончились. Отдых до " + life.restUntilText();
                resultColor = WARNING_COLOR;
                break;
            default:
                resultText = null;
        }
    }

    private String failureText() {
        int failed = life.failedAttempts(selected.kind());
        if (life.resting()) return "Сердца закончились. Отдохни немного.";
        if (failed == 0) return "Три поражения. Потеряно полсердца.";
        return "Неудачных попыток " + failed + " из " + GameConfig.FAILURES_PER_PENALTY + ". За три теряешь полсердца.";
    }

    private String blockText() {
        switch (life.block()) {
            case RESTING:
                return "Нет сил. Играть можно после " + life.restUntilText();
            case HUNGRY:
                return "Слишком голоден. Сначала поешь";
            default:
                return null;
        }
    }

    private void recordBestScore() {
        if (round != null && round.tracksScore() && selected != null) {
            bestScores.merge(selected.title(), round.score(), Math::max);
        }
    }

    private void endRound() {
        recordBestScore();
        if (round != null) round.dispose();
        round = null;
        paused = false;
    }

    private void drawMenu() {
        painter.text("Аркадный автомат", MENU_LEFT, MENU_HEADER_Y, HEADER_TEXT_SCALE);
        painter.fillRect(410, 450, 300, 48, ROW);
        painter.text(practice ? "Свободная игра [T]" : "Задания [T]", 430, 483, TITLE_TEXT_SCALE, TASK_COLOR);
        for (int i = 0; i < games.length; i++) {
            int y = rowBottom(i);
            painter.fillRect(MENU_LEFT, y, MENU_ROW_WIDTH, MENU_ROW_HEIGHT, ROW);
            painter.text(Integer.toString(i + 1), MENU_LEFT + MENU_INDEX_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE);
            painter.text(games[i].title(), MENU_LEFT + MENU_TITLE_OFFSET_X, y + MENU_TITLE_OFFSET_Y, TITLE_TEXT_SCALE);
            if (day != null && !day.unlocked(games[i].kind())) {
                painter.text("закрыто", MENU_LEFT + MENU_TASK_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE, PAUSE_BORDER);
            } else if (!practice && (life.isTask(games[i].kind()) || (day != null && day.activeGame() == games[i].kind()))) {
                painter.text("задание", MENU_LEFT + MENU_TASK_OFFSET_X, y + MENU_INDEX_OFFSET_Y, SMALL_TEXT_SCALE, TASK_COLOR);
            }
            int best = bestScores.getOrDefault(games[i].title(), 0);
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
        round.draw(painter);
        hearts.setHearts(life.stats().energy());
        hearts.draw(painter.batch(), 1f);
        if (trial) {
            if (ready || resultReported) {
                drawTrialMessage();
            } else {
                painter.text(day.goal(), HUD_LEFT, RESULT_Y, SMALL_TEXT_SCALE, TASK_COLOR);
            }
        }
        if (paused) drawPauseOverlay();
        if (resultText != null) painter.text(resultText, HUD_LEFT, RESULT_Y, SMALL_TEXT_SCALE, resultColor);
        String controls = trial && selected.kind() == MiniGameKind.CHAMBER
            ? "WASD - ходьба    Мышь + ЛКМ - огонь    Пробел - перекат" : selected.controls();
        painter.text(controls, HUD_LEFT, CONTROLS_Y, SMALL_TEXT_SCALE);
        if (trial) {
            String hint = resultReported || ready ? "Esc - вернуться" : "P - пауза     R - заново     Esc - вернуться";
            painter.text(hint, HUD_LEFT, ACTIONS_Y, SMALL_TEXT_SCALE);
            return;
        }
        String action = round.finished() ? "R - сыграть снова" : "P - пауза      R - заново";
        painter.text(action + "      Tab - выбор игры      Esc - назад", HUD_LEFT, ACTIONS_Y, SMALL_TEXT_SCALE);
    }

    private void drawTrialMessage() {
        painter.fillRect(92, 192, 616, 172, PAUSE_BORDER);
        painter.fillRect(95, 195, 610, 166, PAUSE_BOX);
        String heading = cleared ? "Зачтено!   +" + GameConfig.TASK_REWARD_MONEY + " руб." : ready ? selected.title() : "Попробуй ещё раз";
        painter.text(heading, 120, 330, TITLE_TEXT_SCALE, cleared ? RECORD_COLOR : TASK_COLOR);
        String message = cleared ? day.nextStop() : ready ? day.goal() : failureText();
        painter.text(message, 120, 286, SMALL_TEXT_SCALE);
        String action = cleared ? "Вернуться" : ready ? "Начать" : "Повторить";
        painter.text(life.resting() ? "Вернуться [Esc]" : action + " [Enter]", 120, 240, TITLE_TEXT_SCALE, RECORD_COLOR);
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
