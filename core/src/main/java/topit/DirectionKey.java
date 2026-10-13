package topit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;

public enum DirectionKey {
    LEFT(Keys.LEFT, Keys.A), RIGHT(Keys.RIGHT, Keys.D),
    UP(Keys.UP, Keys.W), DOWN(Keys.DOWN, Keys.S);

    private final int arrow, letter;
    DirectionKey(int arrow, int letter) { this.arrow = arrow; this.letter = letter; }
    public boolean held() { return Gdx.input.isKeyPressed(arrow) || Gdx.input.isKeyPressed(letter); }
    public boolean pressed() { return Gdx.input.isKeyJustPressed(arrow) || Gdx.input.isKeyJustPressed(letter); }
}
