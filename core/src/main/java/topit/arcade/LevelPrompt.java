package topit.arcade;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import topit.ui.Painter;

public final class LevelPrompt {
    private static final int BOX_WIDTH = 380;
    private static final int BOX_HEIGHT = 112;
    private static final int BUTTON_WIDTH = 280;
    private static final int BUTTON_HEIGHT = 40;
    private static final int BUTTON_OFFSET_Y = 16;
    private static final float TEXT_SCALE = 1.5f;

    private static final Color BORDER = Painter.rgb(94, 103, 124);
    private static final Color PANEL = Painter.rgb(24, 34, 48);
    private static final Color BUTTON = Painter.rgb(62, 92, 114);
    private static final Color ACCENT = Painter.rgb(116, 225, 212);

    private LevelPrompt() {}

    public static boolean confirmed() {
        return Gdx.input.isKeyJustPressed(Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Keys.E)
            || Gdx.input.isKeyJustPressed(Keys.SPACE)
            || Gdx.input.justTouched();
    }

    public static boolean buttonHit(float x, float y, int centerX, int centerY) {
        float buttonLeft = centerX - BUTTON_WIDTH / 2f;
        float buttonBottom = centerY - BOX_HEIGHT / 2f + BUTTON_OFFSET_Y;
        return x >= buttonLeft && x <= buttonLeft + BUTTON_WIDTH
            && y >= buttonBottom && y <= buttonBottom + BUTTON_HEIGHT;
    }

    public static void draw(Painter p, int centerX, int centerY, String headline, String buttonLabel) {
        int boxLeft = centerX - BOX_WIDTH / 2;
        int boxBottom = centerY - BOX_HEIGHT / 2;
        int buttonLeft = centerX - BUTTON_WIDTH / 2;
        int buttonBottom = boxBottom + BUTTON_OFFSET_Y;
        p.fillRect(boxLeft - 3, boxBottom - 3, BOX_WIDTH + 6, BOX_HEIGHT + 6, BORDER);
        p.fillRect(boxLeft, boxBottom, BOX_WIDTH, BOX_HEIGHT, PANEL);
        p.text(headline, boxLeft + 24, boxBottom + 88, TEXT_SCALE, Color.LIME);
        p.fillRect(buttonLeft - 2, buttonBottom - 2, BUTTON_WIDTH + 4, BUTTON_HEIGHT + 4, ACCENT);
        p.fillRect(buttonLeft, buttonBottom, BUTTON_WIDTH, BUTTON_HEIGHT, BUTTON);
        p.text(buttonLabel, buttonLeft + 24, buttonBottom + 27, TEXT_SCALE);
    }
}
