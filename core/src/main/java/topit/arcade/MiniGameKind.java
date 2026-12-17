package topit.arcade;

public enum MiniGameKind {
    SNAKE("Змейка"),
    CHAMBER("Зал стражей"),
    BLOCKS("Блоки"),
    PLATFORM("Платформер"),
    RHYTHM("Ритм");

    private final String title;

    MiniGameKind(String title) {
        this.title = title;
    }

    public String studyGoal() {
        return switch (this) {
            case SNAKE -> "Собери 12 меток.";
            case BLOCKS -> "Заполни 8 линий.";
            case CHAMBER -> "Пройди все комнаты.";
            case PLATFORM -> "Пройди все уровни.";
            case RHYTHM -> "Пройди 3 уровня с точностью от 70%.";
        };
    }

    public String title() {
        return title;
    }
}
