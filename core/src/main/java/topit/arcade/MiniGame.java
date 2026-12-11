package topit.arcade;

import topit.Painter;

public interface MiniGame {
    void update(float seconds);
    void draw(Painter painter);
    boolean finished();
    default void dispose() {}
}
