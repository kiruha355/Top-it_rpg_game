package topit.life;

public interface RestStore {
    long loadRestUntilMillis();

    void saveRestUntilMillis(long restUntilMillis);
}
