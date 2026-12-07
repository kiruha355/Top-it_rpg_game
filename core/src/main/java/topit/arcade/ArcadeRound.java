package topit.arcade;

import topit.game.FirstDay;
import topit.life.StudentLife;

final class ArcadeRound {
    enum State { READY, PLAYING, PAUSED, WON, LOST, FINISHED }

    final MiniGame game;
    final MiniGameKind kind;
    final String goal;
    private final StudentLife life;
    private final FirstDay story;
    private State state;

    ArcadeRound(MiniGame game, MiniGameKind kind, StudentLife life, FirstDay day, boolean practice) {
        this.game = game;
        this.kind = kind;
        this.life = life;
        story = !practice && day != null && day.activeGame() == kind ? day : null;
        boolean study = !practice && life.isTask(kind);
        goal = story != null ? story.goal() : study ? kind.studyGoal() : null;
        state = story == null ? State.PLAYING : State.READY;
    }

    State state() {
        return state;
    }

    void begin() {
        if (state == State.READY) state = State.PLAYING;
    }

    void togglePause() {
        if (state == State.PLAYING) state = State.PAUSED;
        else if (state == State.PAUSED) state = State.PLAYING;
    }

    void update(float seconds) {
        if (state != State.PLAYING) return;
        game.update(seconds);
        if (goal == null) {
            if (game.finished()) state = State.FINISHED;
            return;
        }
        boolean won = story == null ? game.passed() : game.trialPassed();
        if (!won && !game.finished()) return;
        state = won ? State.WON : State.LOST;
        if (story == null) life.reportResult(kind, won);
        else if (won) story.pass(kind);
        else story.fail(kind);
    }
}
