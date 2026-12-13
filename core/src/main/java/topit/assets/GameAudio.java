package topit.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import topit.config.GameConfig;

public final class GameAudio {
    public enum Cue { STEP, TALK, ITEM, CASH, WIN }

    private static final String THEME = "audio/campus.ogg";
    private final Preferences settings = Gdx.app.getPreferences("topit-sound");
    private final AssetManager assets;
    private int volume = settings.getInteger("volume", 50);
    private boolean music = settings.getBoolean("music", true);

    GameAudio(AssetManager assets) {
        this.assets = assets;
        assets.load(THEME, Music.class);
        assets.load(GameConfig.ARCADE_CHAMBER_SOUND_PATH, Sound.class);
        assets.load(GameConfig.ARCADE_RHYTHM_SOUND_PATH, Sound.class);
        for (Cue cue : Cue.values()) assets.load(path(cue), Sound.class);
    }

    private String path(Cue cue) {
        return "audio/" + cue.name().toLowerCase(java.util.Locale.ROOT) + ".wav";
    }

    public void campus(boolean active) {
        Music theme = assets.get(THEME, Music.class);
        if (!active || !music || volume == 0) {
            theme.pause();
            return;
        }
        theme.setLooping(true);
        theme.setVolume(volume * 0.003f);
        theme.play();
    }

    public void play(Cue cue) {
        effect(path(cue), cue == Cue.STEP ? 0.32f : 0.68f, 1);
    }

    public void effect(String path, float gain, float pitch) {
        if (volume > 0) assets.get(path, Sound.class).play(gain * volume / 100f, pitch, 0f);
    }

    public int volume() { return volume; }
    public boolean musicEnabled() { return music; }

    public void changeVolume() {
        volume = (volume + 25) % 125;
        settings.putInteger("volume", volume).flush();
        campus(true);
        play(Cue.TALK);
    }

    public void toggleMusic() {
        music = !music;
        settings.putBoolean("music", music).flush();
        campus(true);
    }
}
