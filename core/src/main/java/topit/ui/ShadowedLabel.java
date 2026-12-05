package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class ShadowedLabel extends Label {
    private static final Color SHADOW = new Color(0.04f, 0.06f, 0.10f, 0.95f);
    private final Color text = new Color();

    public ShadowedLabel(CharSequence text, Skin skin, String styleName, Color color) {
        super(text, skin, styleName);
        setColor(color);
    }

    public ShadowedLabel(String text, LabelStyle style) {
        super(text, style);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        float x = getX();
        float y = getY();
        text.set(getColor());
        setColor(SHADOW);
        setPosition(x - 1, y);
        super.draw(batch, parentAlpha);
        setPosition(x + 1, y);
        super.draw(batch, parentAlpha);
        setPosition(x, y + 1);
        super.draw(batch, parentAlpha);
        setPosition(x, y - 1);
        super.draw(batch, parentAlpha);
        setPosition(x + 1, y - 2);
        super.draw(batch, parentAlpha);
        setPosition(x, y);
        setColor(text);
        super.draw(batch, parentAlpha);
    }
}
