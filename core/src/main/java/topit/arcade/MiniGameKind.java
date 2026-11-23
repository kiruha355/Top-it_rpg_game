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

    public String title() {
        return title;
    }
}
