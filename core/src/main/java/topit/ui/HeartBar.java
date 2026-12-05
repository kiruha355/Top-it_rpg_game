package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import topit.config.GameConfig;

public final class HeartBar extends Widget {
    private static final Color RED = Painter.rgb(232, 62, 74);
    private static final Color HIGHLIGHT = Painter.rgb(255, 191, 165);
    private static final Color EMPTY = Painter.rgb(95, 102, 121);
    private static final Color EDGE = Painter.rgb(22, 17, 32);
    private static final String[] HEART = {
        "  ##  ##  ",
        " #++##rr# ",
        "#r+rrrrrr#",
        "#rrrrrrrr#",
        "#rrrrrrrr#",
        " #rrrrrr# ",
        "  #rrrr#  ",
        "   #rr#   ",
        "    ##    "
    };

    private final Texture pixel;
    private float hearts;

    public HeartBar(Texture pixel) {
        this.pixel = pixel;
    }

    public void setHearts(float hearts) {
        this.hearts = hearts;
    }

    @Override public float getPrefWidth() { return 24 * GameConfig.MAX_ENERGY - 4; }
    @Override public float getPrefHeight() { return 26; }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float previous = batch.getPackedColor();
        for (int i = 0; i < GameConfig.MAX_ENERGY; i++) {
            for (int row = 0; row < HEART.length; row++) {
                for (int col = 0; col < HEART[row].length(); col++) {
                    char cell = HEART[row].charAt(col);
                    if (cell == ' ') continue;
                    boolean filled = hearts >= i + (col < 5 ? 0.5f : 1f);
                    Color color = cell == '#' ? EDGE : !filled ? EMPTY : cell == '+' ? HIGHLIGHT : RED;
                    batch.setColor(color.r, color.g, color.b, parentAlpha);
                    batch.draw(pixel, getX() + 24 * i + col * 2, getY() + 20 - 2 * row, 2, 2);
                }
            }
        }
        batch.setPackedColor(previous);
    }
}
