package topit;

public class Npc {
    public static final int SIZE = 20;
    private static final int INTERACTION_RADIUS = 100;
    private final float x;
    private final float y;
    private final String line;

    public Npc(float x, float y, String line) {
        this.x = x;
        this.y = y;
        this.line = java.util.Objects.requireNonNull(line, "line");
    }
    public float x() { return x; }
    public float y() { return y; }
    public String line() { return line; }
    public boolean isNear(Player player) {
        float dx = player.x() - x;
        float dy = player.y() - y;
        return dx * dx + dy * dy <= INTERACTION_RADIUS * INTERACTION_RADIUS;
    }
}
