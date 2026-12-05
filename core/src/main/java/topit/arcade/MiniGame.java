package topit.arcade;

import topit.ui.Painter;

public interface MiniGame {
    void update(float seconds);
    void draw(Painter painter);
    boolean finished();
    default boolean trialPassed() { return finished() && passed(); }
    default boolean passed() { return false; }
    default int score() { return 0; }
    default boolean tracksScore() { return false; }
    default void dispose() {}
}
