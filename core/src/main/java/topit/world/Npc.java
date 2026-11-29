package topit.world;

import java.util.Objects;
import topit.config.GameConfig;

public class Npc {
    private final String id;
    private final String name;
    private final float x;
    private final float y;
    private final String greeting;
    private final String dialogueId;
    private final String spritePath;

    public Npc(String id, String name, float x, float y, String greeting, String dialogueId, String spritePath) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.x = x;
        this.y = y;
        this.greeting = Objects.requireNonNull(greeting, "greeting");
        this.dialogueId = Objects.requireNonNull(dialogueId, "dialogueId");
        this.spritePath = Objects.requireNonNull(spritePath, "spritePath");
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public String greeting() {
        return greeting;
    }

    public String dialogueId() {
        return dialogueId;
    }

    public String spritePath() {
        return spritePath;
    }

    public boolean isNear(Player player) {
        return distanceSquaredTo(player) <= GameConfig.NPC_INTERACTION_RADIUS * GameConfig.NPC_INTERACTION_RADIUS;
    }

    public float distanceSquaredTo(Player player) {
        float dx = player.x() - x;
        float dy = player.y() - y;
        return dx * dx + dy * dy;
    }
}
