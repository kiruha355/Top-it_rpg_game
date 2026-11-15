package topit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class PixelButton extends Actor {
    private static final Color FACE = Painter.rgb(76, 94, 115);
    private static final Color HOVER_FACE = Painter.rgb(99, 137, 174);
    private static final Color GRAIN = Painter.rgb(83, 101, 122);
    private static final Color HOVER_GRAIN = Painter.rgb(107, 145, 182);
    private static final Color LIGHT_EDGE = Painter.rgb(130, 151, 175);
    private static final Color HOVER_EDGE = Painter.rgb(177, 209, 236);
    private static final Color DARK_EDGE = Painter.rgb(35, 46, 61);
    private static final Color TEXT = Painter.rgb(233, 237, 242);
    private static final Color HOVER_TEXT = Painter.rgb(220, 245, 255);
    private static final Color TEXT_SHADOW = Painter.rgb(29, 38, 50);
    private static final int SCALE = 3;
    private static final int DEFAULT_WIDTH = 360;
    private static final int DEFAULT_HEIGHT = 52;
    private static final int BORDER = 2;
    private static final int BEVEL = 4;
    private static final int FACE_INSET = BORDER + BEVEL;
    private static final int GRAIN_SIZE = 4;
    private static final int PRESSED_OFFSET = 2;
    private final PixelFont label;
    private final Painter painter;
    private final ClickListener clicks;

    public PixelButton(String text, Painter painter, Runnable onClick) {
        label = new PixelFont(text);
        this.painter = painter;
        clicks = new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { onClick.run(); }
        };
        addListener(clicks);
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        boolean highlighted = clicks.isOver();
        boolean pressed = clicks.isPressed();
        float x = getX();
        float y = getY();
        int width = (int) getWidth();
        int height = (int) getHeight();
        painter.fillRect(x, y, width, height, Color.BLACK);
        painter.fillRect(x + BORDER, y + BORDER, width - BORDER * 2, height - BORDER * 2, pressed ? DARK_EDGE : highlighted ? HOVER_EDGE : LIGHT_EDGE);
        Color shadow = pressed ? LIGHT_EDGE : DARK_EDGE;
        painter.fillRect(x + BEVEL, y + BORDER, width - FACE_INSET, BEVEL, shadow);
        painter.fillRect(x + width - FACE_INSET, y + BORDER, BEVEL, height - FACE_INSET, shadow);
        painter.fillRect(x + FACE_INSET, y + FACE_INSET, width - FACE_INSET * 2, height - FACE_INSET * 2, highlighted ? HOVER_FACE : FACE);
        Color grain = highlighted ? HOVER_GRAIN : GRAIN;
        for (int row = 0; row < (height - FACE_INSET * 2) / GRAIN_SIZE; row++) {
            for (int col = 0; col < (width - FACE_INSET * 2) / GRAIN_SIZE; col++) {
                if (hasGrainDot(row, col)) {
                    painter.fillRect(x + FACE_INSET + col * GRAIN_SIZE, y + height - FACE_INSET - GRAIN_SIZE - row * GRAIN_SIZE, GRAIN_SIZE, GRAIN_SIZE, grain);
                }
            }
        }
        int offset = pressed ? PRESSED_OFFSET : 0;
        float textX = x + (width - label.width(SCALE)) / 2f + offset;
        float textY = y + (height - label.height(SCALE)) / 2f - offset;
        label.draw(painter, textX + SCALE, textY - SCALE, SCALE, TEXT_SHADOW);
        label.draw(painter, textX, textY, SCALE, highlighted ? HOVER_TEXT : TEXT);
    }

    private static boolean hasGrainDot(int row, int col) {
        return (row * 13 + col * 7) % 11 < 2;
    }
}
