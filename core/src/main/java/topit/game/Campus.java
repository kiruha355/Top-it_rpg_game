package topit.game;

import topit.config.GameConfig;
import topit.life.StudentLife;
import topit.world.Npc;
import topit.world.World;

public final class Campus {
    public final GameSession session;
    public final StudentLife life;
    public final World yard;
    public final World hall;
    public final World cafe;
    private float yardX, yardY, hallX, hallY;

    public Campus(World yard, World hall, World cafe, boolean story, CampusSave saved) {
        this.yard = yard;
        this.hall = hall;
        this.cafe = cafe;
        yardX = yard.spawnX();
        yardY = yard.spawnY();
        hallX = hall.spawnX();
        hallY = hall.spawnY();
        life = story ? StudentLife.firstDay() : new StudentLife(StorySetup.createCurriculum());
        session = StorySetup.createSession(yard, hall, cafe, story ? life : null);
        if (saved != null) restore(saved);
    }

    public void travel(Action action) {
        if (action == Action.EXIT) {
            if (session.world() == hall) {
                hallX = session.player().x();
                hallY = session.player().y();
            }
            session.changeWorld(yard, yardX, yardY);
        } else if (action == Action.HALL || action == Action.CAFE) {
            yardX = session.player().x();
            yardY = session.player().y();
            if (action == Action.HALL) session.changeWorld(hall, hallX, hallY);
            else session.changeWorld(cafe, cafe.spawnX(), cafe.spawnY());
        }
    }

    public CampusSave snapshot() {
        CampusSave save = CampusSave.capture(session, life, yard, hall);
        save.yardX = yardX;
        save.yardY = yardY;
        save.hallX = hallX;
        save.hallY = hallY;
        return save;
    }

    private void restore(CampusSave saved) {
        saved.restore(session, life, yard, hall, cafe);
        if (yard.canStand(saved.yardX, saved.yardY, GameConfig.PLAYER_HALF_SIZE)) {
            yardX = saved.yardX;
            yardY = saved.yardY;
        }
        if (hall.canStand(saved.hallX, saved.hallY, GameConfig.PLAYER_HALF_SIZE)) {
            hallX = saved.hallX;
            hallY = saved.hallY;
        }
    }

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
        if (session.world() != yard) return false;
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
        return session.world() == yard && Math.abs(offset) <= GameConfig.COFIX_PORCH_HALF_WIDTH
            && Math.abs(session.player().y() - doorLine) <= GameConfig.COFIX_PORCH_DEPTH;
    }

    private boolean atRegister() {
        if (session.world() != cafe) return false;
        float x = session.player().x();
        float y = session.player().y();
        boolean frontCounter = x >= GameConfig.COFIX_REGISTER_LEFT
            && x <= GameConfig.COFIX_REGISTER_RIGHT
            && y >= GameConfig.COFIX_REGISTER_BOTTOM;
        boolean sideCounter = x >= GameConfig.COFIX_SIDE_COUNTER_LEFT
            && y >= GameConfig.COFIX_SIDE_COUNTER_BOTTOM;
        return frontCounter || sideCounter;
    }

    private boolean isOnCofixMat() {
        return session.world() == cafe && session.player().y() <= GameConfig.COFIX_MAT_TOP
            && Math.abs(session.player().x() - cafe.spawnX()) <= GameConfig.COFIX_MAT_HALF_WIDTH;
    }

    private boolean isAtHallDoors() {
        if (session.world() != hall || session.player().y() > GameConfig.HALL_EXIT_TOP) return false;
        float offset = Math.abs(session.player().x() - hall.width() / 2f);
        return offset <= GameConfig.HALL_EXIT_HALF_WIDTH
            || Math.abs(offset - GameConfig.HALL_EXIT_SPACING) <= GameConfig.HALL_EXIT_HALF_WIDTH;
    }

    private float arcadeDistanceSquared() {
        float dx = session.player().x() - GameConfig.HALL_ARCADE_X;
        float dy = session.player().y() - GameConfig.HALL_ARCADE_Y;
        return dx * dx + dy * dy;
    }

    private boolean isNearArcade() {
        return session.world() == hall && arcadeDistanceSquared() <= GameConfig.INTERACTION_ZONE_RADIUS * GameConfig.INTERACTION_ZONE_RADIUS;
    }
}
