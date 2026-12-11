package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import topit.config.GameConfig;

public final class UiSkinFactory {
    public static final String FONT_KEY = "default-font";

    private UiSkinFactory() {
    }

    public static Skin create(BitmapFont font) {
        Skin skin = new Skin();
        skin.add(FONT_KEY, font, BitmapFont.class);

        addPanels(skin);
        addLabels(skin, font);
        addButtons(skin, font);
        return skin;
    }

    private static void addPanels(Skin skin) {
        panel(skin, "panel", Painter.rgb(14, 19, 28), Color.WHITE, 3);
        panel(skin, "panel-dark", Painter.rgb(18, 25, 36), Painter.rgb(130, 151, 175), 2);
        panel(skin, "portrait-frame", Color.BLACK, Color.WHITE, 3);
        panel(skin, "slot", Painter.rgb(26, 35, 49), Painter.rgb(86, 108, 134), 2);
    }

    private static void panel(Skin skin, String name, Color fill, Color border, int width) {
        skin.add(name, createBorderedPanel(skin, name + "-tex", fill, border, width), Drawable.class);
    }

    private static void addLabels(Skin skin, BitmapFont font) {
        BitmapFont titleFont = scaled(skin, "title", GameConfig.MENU_TITLE_SCALE);
        BitmapFont speakerFont = scaled(skin, "speaker", GameConfig.UI_FONT_SCALE_SPEAKER);
        BitmapFont smallFont = scaled(skin, "small", GameConfig.UI_FONT_SCALE_SMALL);
        BitmapFont hudFont = scaled(skin, "hud", GameConfig.UI_FONT_SCALE_HUD);
        font.getData().setScale(GameConfig.UI_FONT_SCALE_DEFAULT);
        skin.add("default", new LabelStyle(font, Painter.rgb(233, 237, 242)));
        skin.add("title", new LabelStyle(titleFont, Painter.rgb(230, 240, 250)));
        skin.add("speaker", new LabelStyle(speakerFont, Painter.rgb(119, 187, 220)));
        skin.add("small", new LabelStyle(smallFont, Painter.rgb(214, 224, 236)));
        skin.add("muted", new LabelStyle(smallFont, Painter.rgb(154, 172, 194)));
        skin.add("accent", new LabelStyle(smallFont, Painter.rgb(245, 206, 102)));
        skin.add("hud", new LabelStyle(hudFont, Color.WHITE));
        skin.add("title-shadow", new LabelStyle(titleFont, Painter.rgb(56, 76, 99)));
    }

    private static void addButtons(Skin skin, BitmapFont font) {
        Drawable btnUp = createBevelButton(
            skin,
            "btn-up-tex",
            Painter.rgb(76, 94, 115),
            Painter.rgb(130, 151, 175),
            Painter.rgb(35, 46, 61)
        );
        Drawable btnOver = createBevelButton(
            skin,
            "btn-over-tex",
            Painter.rgb(99, 137, 174),
            Painter.rgb(177, 209, 236),
            Painter.rgb(35, 46, 61)
        );
        Drawable btnDown = createBevelButton(
            skin,
            "btn-down-tex",
            Painter.rgb(64, 82, 104),
            Painter.rgb(35, 46, 61),
            Painter.rgb(130, 151, 175)
        );

        configureButtons(skin, font, btnUp, btnOver, btnDown);
    }

    private static void configureButtons(Skin skin, BitmapFont font, Drawable btnUp, Drawable btnOver, Drawable btnDown) {
        Drawable slot = skin.getDrawable("slot");
        TextButtonStyle buttonStyle = new TextButtonStyle(btnUp, btnDown, btnUp, font);
        buttonStyle.over = btnOver;
        buttonStyle.fontColor = Painter.rgb(233, 237, 242);
        buttonStyle.overFontColor = Painter.rgb(220, 245, 255);
        buttonStyle.downFontColor = Painter.rgb(200, 220, 240);
        buttonStyle.pressedOffsetX = 2f;
        buttonStyle.pressedOffsetY = -2f;
        skin.add("default", buttonStyle);

        TextButtonStyle choiceStyle = new TextButtonStyle(slot, btnDown, slot, skin.getFont("small-font"));
        choiceStyle.over = btnOver;
        choiceStyle.fontColor = Painter.rgb(233, 237, 242);
        choiceStyle.overFontColor = Painter.rgb(220, 245, 255);
        skin.add("choice", choiceStyle);

        TextButtonStyle menuStyle = new TextButtonStyle(buttonStyle);
        menuStyle.font = scaled(skin, "menu-button", GameConfig.MENU_BUTTON_FONT_SCALE);
        skin.add("menu", menuStyle);

        TextButtonStyle linkStyle = new TextButtonStyle();
        linkStyle.font = skin.getFont("hud-font");
        linkStyle.fontColor = Painter.rgb(214, 224, 236);
        linkStyle.overFontColor = Color.WHITE;
        linkStyle.downFontColor = Painter.rgb(245, 206, 102);
        skin.add("link", linkStyle);
    }

    private static BitmapFont scaled(Skin skin, String name, float scale) {
        BitmapFont source = skin.getFont(FONT_KEY);
        BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData(
            Gdx.files.internal(GameConfig.PIXEL_FONT_PATH),
            false
        );
        BitmapFont copy = new BitmapFont(data, source.getRegions(), source.usesIntegerPositions());
        copy.getData().setScale(scale);
        copy.setOwnsTexture(false);
        skin.add(name + "-font", copy);
        return copy;
    }

    private static Drawable createBorderedPanel(Skin skin, String textureKey, Color fill, Color border, int thickness) {
        int size = thickness * 2 + 4;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(border);
        pixmap.fill();
        pixmap.setColor(fill);
        pixmap.fillRectangle(thickness, thickness, size - thickness * 2, size - thickness * 2);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        skin.add(textureKey, texture, Texture.class);
        NinePatch patch = new NinePatch(texture, thickness, thickness, thickness, thickness);
        return new NinePatchDrawable(patch);
    }

    private static Drawable createBevelButton(Skin skin, String textureKey, Color face, Color lightEdge, Color darkEdge) {
        int size = 18;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        pixmap.setColor(lightEdge);
        pixmap.fillRectangle(2, 2, size - 4, size - 4);
        pixmap.setColor(darkEdge);
        pixmap.fillRectangle(4, size - 6, size - 6, 4);
        pixmap.fillRectangle(size - 6, 2, 4, size - 6);
        pixmap.setColor(face);
        pixmap.fillRectangle(6, 6, size - 12, size - 12);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        skin.add(textureKey, texture, Texture.class);
        NinePatch patch = new NinePatch(texture, 6, 6, 6, 6);
        return new NinePatchDrawable(patch);
    }
}
