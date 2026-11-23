package topit.life;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import topit.config.GameConfig;

public final class PreferencesRestStore implements RestStore {
    private static final String REST_UNTIL_KEY = "restUntilMillis";

    private final Preferences preferences = Gdx.app.getPreferences(GameConfig.LIFE_PREFERENCES_NAME);

    @Override
    public long loadRestUntilMillis() {
        return preferences.getLong(REST_UNTIL_KEY, 0L);
    }

    @Override
    public void saveRestUntilMillis(long restUntilMillis) {
        preferences.putLong(REST_UNTIL_KEY, restUntilMillis);
        preferences.flush();
    }
}
