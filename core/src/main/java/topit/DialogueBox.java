package topit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Group;

public class DialogueBox extends Group {
    private static final Color BACKGROUND = Painter.rgb(14, 19, 28);
    private static final int BORDER = 3;
    private static final int NEXT_BUTTON_WIDTH = 168;
    private static final int NEXT_BUTTON_HEIGHT = 40;
    private static final int NEXT_BUTTON_MARGIN = 16;
    private static final int PORTRAIT_SIZE = 60;
    private static final int TEXT_SCALE = 3;

    private final PixelFont line = new PixelFont("Привет!");
    private final Painter painter;
    private final PixelButton next;

    public DialogueBox(Painter painter, Runnable onNext) {
        this.painter = painter;
        next = new PixelButton("Далее", painter, onNext);
        addActor(next);
        setTransform(false);
    }

    @Override protected void sizeChanged() {
        next.setBounds(
            getWidth() - NEXT_BUTTON_WIDTH - NEXT_BUTTON_MARGIN,
            NEXT_BUTTON_MARGIN,
            NEXT_BUTTON_WIDTH,
            NEXT_BUTTON_HEIGHT
        );
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();
        painter.fillRect(x, y, width, height, BACKGROUND);
        painter.fillRect(x, y, width, BORDER, Color.WHITE);
        painter.fillRect(x, y + height - BORDER, width, BORDER, Color.WHITE);
        painter.fillRect(x, y, BORDER, height, Color.WHITE);
        painter.fillRect(x + width - BORDER, y, BORDER, height, Color.WHITE);
        painter.fillRect(x + 20, y + height - 85, PORTRAIT_SIZE, PORTRAIT_SIZE, Color.WHITE);
        painter.fillRect(x + 23, y + height - 82, PORTRAIT_SIZE - BORDER * 2, PORTRAIT_SIZE - BORDER * 2, Color.BLACK);
        painter.fillRect(x + 32, y + height - 73, 36, 36, WorldRenderer.NPC_COLOR);
        line.draw(painter, x + 104, y + height - 58, TEXT_SCALE, Color.WHITE);
        super.draw(batch, parentAlpha);
    }
}
