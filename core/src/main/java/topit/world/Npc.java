package topit.world;

import java.util.Objects;
import topit.config.GameConfig;

public record Npc(String id, String name, float x, float y, String greeting, String dialogueId, String spritePath) {
    public Npc {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(greeting, "greeting");
        Objects.requireNonNull(dialogueId, "dialogueId");
        Objects.requireNonNull(spritePath, "spritePath");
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
