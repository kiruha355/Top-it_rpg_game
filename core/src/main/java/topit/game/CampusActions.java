package topit.game;

import topit.config.GameConfig;
import topit.world.Npc;
import topit.world.World;

public record CampusActions(GameSession session, World courtyardWorld, World hallWorld, World cofixWorld) {
    public enum Action {
        FOOD("Купить еду [E]"), STONE("Взять камень [E]"), ARCADE("Аркада [E]"),
        HALL("Войти в холл [E]"), CAFE("Войти в Cofix [E]"), EXIT(null), NONE(null);

        public final String label;

        Action(String label) {
            this.label = label;
        }
    }

    public Action nearby() {
        if (atRegister()) return Action.FOOD;
        if (session.stone().nearby(session)) return Action.STONE;
        if (isNearArcade()) return Action.ARCADE;
        if (isNearHallEntrance()) return Action.HALL;
        if (isNearCofix()) return Action.CAFE;
        if (isOnCofixMat() || isAtHallDoors()) return Action.EXIT;
        return Action.NONE;
    }

    public Npc target(Action action) {
        if (action == Action.FOOD || session.isDialogueActive()) return null;
        Npc npc = session.findNearestInteractableNpc();
        if (npc != null && action == Action.ARCADE && arcadeDistanceSquared() < npc.distanceSquaredTo(session.player())) {
            return null;
        }
        return npc;
    }

    private boolean isNearHallEntrance() {
        if (session.world() != courtyardWorld) return false;
        float px = session.player().x();
        float py = session.player().y();
        return px >= GameConfig.COURTYARD_PORCH_LEFT
            && px <= GameConfig.COURTYARD_PORCH_RIGHT
            && py >= GameConfig.COURTYARD_PORCH_BOTTOM
            && py <= GameConfig.COURTYARD_PORCH_TOP;
    }

    private boolean isNearCofix() {
        float offset = session.player().x() - GameConfig.COFIX_DOOR_X;
        float doorLine = GameConfig.COFIX_DOOR_Y + offset * GameConfig.COFIX_PORCH_SLOPE;
        return session.world() == courtyardWorld && Math.abs(offset) <= GameConfig.COFIX_PORCH_HALF_WIDTH
            && Math.abs(session.player().y() - doorLine) <= GameConfig.COFIX_PORCH_DEPTH;
    }

    private boolean atRegister() {
        if (session.world() != cofixWorld) return false;
        float x = session.player().x();
        float y = session.player().y();
        return (x >= 405 && x <= 480 && y >= 230) || (x >= 595 && y >= 245);
    }

    private boolean isOnCofixMat() {
        return session.world() == cofixWorld && session.player().y() <= GameConfig.COFIX_MAT_TOP
            && Math.abs(session.player().x() - cofixWorld.spawnX()) <= GameConfig.COFIX_MAT_HALF_WIDTH;
    }

    private boolean isAtHallDoors() {
        if (session.world() != hallWorld || session.player().y() > GameConfig.HALL_EXIT_TOP) return false;
        float offset = Math.abs(session.player().x() - hallWorld.width() / 2f);
        return offset <= GameConfig.HALL_EXIT_HALF_WIDTH
            || Math.abs(offset - GameConfig.HALL_EXIT_SPACING) <= GameConfig.HALL_EXIT_HALF_WIDTH;
    }

    private float arcadeDistanceSquared() {
        float dx = session.player().x() - GameConfig.HALL_ARCADE_X;
        float dy = session.player().y() - GameConfig.HALL_ARCADE_Y;
        return dx * dx + dy * dy;
    }

    private boolean isNearArcade() {
        return session.world() == hallWorld && arcadeDistanceSquared() <= GameConfig.INTERACTION_ZONE_RADIUS * GameConfig.INTERACTION_ZONE_RADIUS;
    }
}
