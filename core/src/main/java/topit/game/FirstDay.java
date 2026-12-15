package topit.game;

import java.util.ArrayList;
import java.util.List;
import topit.arcade.MiniGameKind;
import topit.dialogue.Dialogue;
import topit.dialogue.DialogueChoice;
import topit.dialogue.DialogueEffect;
import topit.dialogue.DialogueNode;
import topit.inventory.Item;
import topit.life.StudentLife;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.quest.QuestStatus;
import topit.world.Npc;
import topit.world.World;
import topit.config.GameConfig;

public final class FirstDay {
    static final String QUEST = "first_flight";
    private static final String LAUNCH = "start_trial";
    private static final String BADGE = "flight_badge";

    private record Trial(String npc, MiniGameKind game, String route, String briefing, String goal) {}

    private static final List<Trial> TRIALS = List.of(
        new Trial("guard", MiniGameKind.SNAKE,
            "Войди в ГУК и покажи билет охраннику у турникетов.",
            "Студенческий вижу. На отбор? Сперва проверим навигацию. Веди змейку по меткам и береги хвост.",
            "Собери 3 метки в «Змейке»."),
        new Trial("professor", MiniGameKind.BLOCKS,
            "Поднимись по красным ступеням. Профессор справа у большой лестницы.",
            "Маршрут проложен. Теперь уложи груз в отсек без зазоров. Пробелом можно сразу опустить фигуру.",
            "Собери одну полную линию в «Блоках»."),
        new Trial("scarf_lecturer", MiniGameKind.RHYTHM,
            "Выйди во двор. За зеброй обойди дом № 7 справа. В Cofix найди преподавательницу в шарфе.",
            "Профессор прислал тебя на связь? Лови сигнал. Нажимай стрелки, когда они доходят до линии.",
            "Закончи «Ритм» с точностью от 50%."),
        new Trial("lecturer", MiniGameKind.PLATFORM,
            "Поговори с преподавателем в синем свитере у витрины Cofix.",
            "Связь есть. До ангара придётся добираться по платформам. Для длинного прыжка удерживай пробел.",
            "Доберись до флага в «Платформере»."),
        new Trial("professor", MiniGameKind.CHAMBER,
            "Вернись в ГУК к профессору у большой лестницы.",
            "Остался тренажёр защиты ангара. Целься мышью, стреляй левой кнопкой. Пробел поможет уйти от выстрела.",
            "Победи всех стражей в первой комнате.")
    );

    private final World courtyard;
    private final World hall;
    private final Quest quest;
    private final StudentLife life;
    private boolean accepted;
    private final GameSession session;

    FirstDay(GameSession session, StudentLife life, World hall) {
        this.courtyard = session.world();
        this.hall = hall;
        this.session = session;
        this.life = life;
        List<QuestStage> stages = new ArrayList<>();
        stages.add(new QuestStage("meet", "Спроси студентку у входа в ГУК, как попасть в лётную группу."));
        for (Trial trial : TRIALS) {
            stages.add(new QuestStage(trial.game().name(), trial.route()));
        }
        stages.add(new QuestStage("finish", "Забери допуск у студентки во дворе."));
        quest = new Quest(QUEST, "Первый полёт", stages);
        session.questLog().register(quest);
        session.startQuest(QUEST);
        session.registerItem(new Item(BADGE, "Допуск к полётам", false));
    }

    private Trial current() {
        int index = quest.currentStageIndex() - 1;
        return index >= 0 && index < TRIALS.size() ? TRIALS.get(index) : null;
    }

    void restore(boolean accepted) {
        this.accepted = accepted && current() != null && !lunchBreak();
        if (finished()) session.giveItem(BADGE);
    }

    public String title() {
        return quest.title();
    }

    public boolean finished() {
        return quest.status() == QuestStatus.COMPLETED;
    }

    private int completedCount() {
        return Math.max(0, quest.currentStageIndex() - 1);
    }

    public boolean unlocked(MiniGameKind kind) {
        for (int i = 0; i < completedCount(); i++) {
            if (TRIALS.get(i).game() == kind) return true;
        }
        return activeGame() == kind;
    }

    public MiniGameKind activeGame() {
        return accepted && current() != null ? current().game() : null;
    }

    public boolean lunchBreak() {
        return current() != null && current().game() == MiniGameKind.RHYTHM
            && life.stats().food() <= GameConfig.MAX_FOOD - 2 * GameConfig.TASK_FOOD_COST;
    }

    public String objective() {
        if (finished()) return "Первый день окончен. Допуск к полётам в рюкзаке. Все игры открыты в ГУКе.";
        if (session.world() == courtyard) {
            if (current() == null) return quest.currentStage().description();
            if (towardsCafe()) return "Иди по стрелке к Cofix. За зеброй обойди дом № 7 справа.";
            return "Войди в ГУК через синие двери [E].";
        }
        if (current() == null) return "Выйди во двор [Esc] и поговори со студенткой.";
        if (session.world() == hall && towardsCafe()) return "Выйди во двор [Esc] и найди Cofix в доме № 7.";
        if (session.world() != hall && !towardsCafe()) return "Выйди во двор [Esc] и вернись в ГУК.";
        if (lunchBreak()) return "Обед в Cofix. Подойди к кассе справа и купи еду [E].";
        if (activeGame() != null) return goal() + " Поговори с тем же персонажем для повтора.";
        return switch (current().game()) {
            case SNAKE -> "Покажи студенческий охраннику у турникетов [E].";
            case RHYTHM -> "Подойди к преподавательнице в шарфе у стола.";
            default -> current().route();
        };
    }

    public boolean towardsCafe() {
        return current() != null && (current().game() == MiniGameKind.RHYTHM || current().game() == MiniGameKind.PLATFORM);
    }

    public String nextStop() {
        if (current() == null) return "Забери допуск у студентки во дворе.";
        return switch (current().game()) {
            case BLOCKS -> "Найди профессора у большой лестницы.";
            case RHYTHM -> lunchBreak() ? "Зайди на обед в Cofix." : "Преподавательница ждёт тебя в Cofix.";
            case PLATFORM -> "Подойди к преподавателю у витрины.";
            case CHAMBER -> "Вернись к профессору в ГУК.";
            case SNAKE -> "Покажи студенческий охраннику.";
        };
    }

    public String goal() {
        return current().goal();
    }

    public String targetId() {
        if (finished() || lunchBreak()) return "";
        return current() == null ? "guide" : current().npc();
    }

    public Dialogue dialogueFor(Npc npc) {
        String speaker = npc.name();
        if (finished()) {
            return Dialogue.singlePage("done", speaker, "Поздравляю с допуском! На автомате у синего сердца теперь доступны все пять игр.");
        }
        if (!targetId().equals(npc.id())) {
            return Dialogue.singlePage("hint", speaker, objective());
        }
        if (quest.currentStageIndex() == 0) return introduction(speaker);
        if (current() == null) return award(speaker);
        return briefing(speaker, current());
    }

    private Dialogue introduction(String speaker) {
        return Dialogue.builder("meet")
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, "Привет! Сегодня набирают первокурсников в лётную группу. Хочешь попробовать?")
                .addChoice(DialogueChoice.builder("Как пройти отбор?").nextNode("directions").build())
                .addChoice(DialogueChoice.builder("Позже").build()).build())
            .addNode(DialogueNode.builder("directions")
                .addLine(speaker, "Нужно пройти пять испытаний. Начни с охранника в ГУКе. Подойди к синим дверям за нами и нажми E.")
                .addLine(speaker, "Студенческий уже в рюкзаке. Когда сдашь последнее испытание, приходи ко мне за допуском.")
                .addEffect(DialogueEffect.builder().advanceQuest(QUEST).build()).build())
            .build();
    }

    private Dialogue award(String speaker) {
        return Dialogue.builder("finish")
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, "Все пять испытаний сданы! Держи допуск к полётам. Завтра встречаемся у самолёта.")
                .addEffect(DialogueEffect.builder().giveItem(BADGE).completeQuest(QUEST).build()).build())
            .build();
    }

    private Dialogue briefing(String speaker, Trial trial) {
        return Dialogue.builder("trial")
            .addNode(DialogueNode.builder("start")
                .addLine(speaker, trial.briefing())
                .addLine(speaker, trial.goal())
                .addChoice(DialogueChoice.builder("Начать").addEffect(DialogueEffect.builder().setFlag(LAUNCH).build()).build())
                .addChoice(DialogueChoice.builder("Позже").build()).build())
            .build();
    }

    public MiniGameKind takeLaunch() {
        if (!session.consumeFlag(LAUNCH) || current() == null) return null;
        accepted = true;
        return current().game();
    }

    public StudentLife.TaskResult fail(MiniGameKind game) {
        if (game == null || game != activeGame()) return StudentLife.TaskResult.FREE_PLAY;
        return life.failTask(game);
    }

    public boolean pass(MiniGameKind game) {
        if (game == null || game != activeGame() || life.block() != StudentLife.Block.NONE) return false;
        life.rewardTask(game);
        life.clock().advance(90 * GameConfig.REAL_SECONDS_PER_GAME_MINUTE);
        accepted = false;
        quest.advance();
        return true;
    }
}
