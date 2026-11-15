package topit.arcade;

import topit.Painter;

public interface MiniGame {
    void update(float seconds);
    void draw(Painter painter);
    boolean finished();
    default int score() { return 0; }
    default boolean tracksScore() { return false; }
    default void dispose() {}
}
