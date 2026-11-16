package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import topit.config.GameConfig;

public class Painter implements Disposable {
    private final SpriteBatch batch = new SpriteBatch();
    private final Texture pixel;
    private BitmapFont textFont;

    public Painter() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public void attachFont(BitmapFont baseFont) {
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(
            Gdx.files.internal(GameConfig.PIXEL_FONT_PATH),
            false
        );
        textFont = new BitmapFont(data, baseFont.getRegions(), baseFont.usesIntegerPositions());
        textFont.setOwnsTexture(false);
    }

    public static Color rgb(int red, int green, int blue) {
        return new Color(
            red / GameConfig.RGB_CHANNEL_MAX,
            green / GameConfig.RGB_CHANNEL_MAX,
            blue / GameConfig.RGB_CHANNEL_MAX,
            GameConfig.OPAQUE_ALPHA
        );
    }

    public static Color fromRgbInt(int rgb) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        return rgb(red, green, blue);
    }

    public SpriteBatch batch() {
        return batch;
    }

    public Texture pixel() {
        return pixel;
    }

    public void text(String text, int x, int y, float scale) {
        text(text, x, y, scale, Color.WHITE);
    }

    public void text(String text, int x, int y, float scale, Color color) {
        textFont.getData().setScale(scale);
        textFont.setColor(color);
        textFont.draw(batch, text, x, y);
        textFont.setColor(Color.WHITE);
    }

    public void fillRect(float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        batch.dispose();
        pixel.dispose();
        if (textFont != null) {
            textFont.dispose();
        }
    }
}
