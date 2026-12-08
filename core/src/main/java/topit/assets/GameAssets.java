package topit.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.BitmapFontLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Disposable;
import topit.config.GameConfig;
import topit.ui.UiSkinFactory;
import topit.world.WalkMask;
import topit.world.World;

public class GameAssets implements Disposable {
    private final AssetManager manager = new AssetManager();
    private Skin skin;

    public void loadAll() {
        manager.load(GameConfig.COURTYARD_MAP_PATH, Texture.class);
        BitmapFontLoader.BitmapFontParameter fontParams = new BitmapFontLoader.BitmapFontParameter();
        fontParams.minFilter = Texture.TextureFilter.Nearest;
        fontParams.magFilter = Texture.TextureFilter.Nearest;
        manager.load(GameConfig.PIXEL_FONT_PATH, BitmapFont.class, fontParams);
        manager.finishLoading();
        skin = UiSkinFactory.create(pixelFont());
    }

    public Texture courtyardTexture() {
        return manager.get(GameConfig.COURTYARD_MAP_PATH, Texture.class);
    }

    public BitmapFont pixelFont() {
        return manager.get(GameConfig.PIXEL_FONT_PATH, BitmapFont.class);
    }

    public Skin skin() {
        return skin;
    }

    public World createCourtyardWorld() {
        Texture map = courtyardTexture();
        WalkMask mask = WalkMask.load(
            Gdx.files.internal(GameConfig.COURTYARD_WALK_MASK_PATH),
            GameConfig.WALK_MASK_CELL_SIZE
        );
        return new World(
            map.getWidth(),
            map.getHeight(),
            GameConfig.COURTYARD_SPAWN_X,
            GameConfig.COURTYARD_SPAWN_Y,
            mask
        );
    }

    @Override
    public void dispose() {
        if (skin != null) {
            skin.remove(UiSkinFactory.FONT_KEY, BitmapFont.class);
            skin.dispose();
        }
        manager.dispose();
    }
}
