package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class ShadowedLabel extends Label {
    private static final Color SHADOW = new Color(0f, 0f, 0f, 0.85f);
    private static final float SHADOW_OFFSET = 1f;

    public ShadowedLabel(CharSequence text, Skin skin, String styleName, Color color) {
        super(text, skin, styleName);
        setColor(color);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        Color text = new Color(getColor());
        moveBy(SHADOW_OFFSET, -SHADOW_OFFSET);
        setColor(SHADOW);
        super.draw(batch, parentAlpha);
        moveBy(-SHADOW_OFFSET, SHADOW_OFFSET);
        setColor(text);
        super.draw(batch, parentAlpha);
    }
}
