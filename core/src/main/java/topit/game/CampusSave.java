package topit.game;

import com.badlogic.gdx.utils.Json;
import topit.config.GameConfig;
import topit.life.StudentLife;
import topit.quest.Quest;
import topit.quest.QuestStatus;
import topit.world.World;

public final class CampusSave {
    private StudentLife.Progress life;
    private String questId;
    private String stageId;
    private boolean finished, accepted, collected, hasStone;
    private enum Room { YARD, HALL, CAFE }
    private Room room;
    private float x, y;
    float yardX, yardY, hallX, hallY;

    public static CampusSave capture(GameSession session, StudentLife life, World yard, World hall) {
        CampusSave save = new CampusSave();
        save.life = life.progress();
        save.questId = session.firstDay() == null ? StorySetup.QUEST_INTRO_ID : FirstDay.QUEST;
        Quest quest = session.questLog().get(save.questId);
        save.finished = quest.status() == QuestStatus.COMPLETED;
        if (!save.finished) save.stageId = quest.currentStage().id();
        save.accepted = session.firstDay() != null && session.firstDay().activeGame() != null;
        save.collected = !session.stone().visible(yard);
        save.hasStone = session.hasItem("stone");
        save.room = session.world() == yard ? Room.YARD : session.world() == hall ? Room.HALL : Room.CAFE;
        save.x = session.player().x();
        save.y = session.player().y();
        return save;
    }

    public void restore(GameSession session, StudentLife student, World yard, World hall, World cafe) {
        student.restore(life);
        Quest quest = session.questLog().get(questId);
        if (finished) quest.complete();
        else if (!quest.advanceToStage(stageId)) throw new IllegalArgumentException(stageId);
        if (session.firstDay() != null) session.firstDay().restore(accepted);
        else if (finished || quest.currentStageIndex() > 0) session.setFlag(StorySetup.FLAG_INTRO_TALKED);
        session.stone().restore(session, collected, hasStone);
        World target = switch (room) {
            case YARD -> yard;
            case HALL -> hall;
            case CAFE -> cafe;
        };
        if (target.canStand(x, y, GameConfig.PLAYER_HALF_SIZE)) session.changeWorld(target, x, y);
    }

    public String encode() {
        Json json = new Json();
        json.setUsePrototypes(false);
        return json.toJson(this);
    }

    public static CampusSave decode(String data) {
        return new Json().fromJson(CampusSave.class, data);
    }
}
