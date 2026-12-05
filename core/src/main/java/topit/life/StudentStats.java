package topit.life;

import static topit.config.GameConfig.MAX_ENERGY;
import static topit.config.GameConfig.MAX_FOOD;
import static topit.config.GameConfig.START_MONEY;
import static topit.config.GameConfig.TASK_FAILURE_ENERGY_COST;
import static topit.config.GameConfig.TASK_FOOD_COST;
import static topit.config.GameConfig.TASK_REWARD_MONEY;

public final class StudentStats {
    private int money = START_MONEY;
    private float food = MAX_FOOD;
    private float energy = MAX_ENERGY;
    private long restUntilMillis;

    public int money() {
        return money;
    }

    public float food() {
        return food;
    }

    public float energy() {
        return energy;
    }

    public long restUntilMillis() {
        return restUntilMillis;
    }

    public boolean resting(long nowMillis) {
        return energy == 0 && nowMillis < restUntilMillis;
    }

    public boolean hungry() {
        return food < TASK_FOOD_COST;
    }

    public void rewardSuccess() {
        money += TASK_REWARD_MONEY;
        food = Math.max(0f, food - TASK_FOOD_COST);
    }

    void punishFailure(long nowMillis, long restDuration) {
        energy = Math.max(0, energy - TASK_FAILURE_ENERGY_COST);
        if (energy == 0) {
            restUntilMillis = nowMillis + restDuration;
        }
    }

    public boolean wakeUpIfRested(long nowMillis) {
        if (energy == 0 && nowMillis >= restUntilMillis) {
            energy = MAX_ENERGY;
            restUntilMillis = 0L;
            return true;
        }
        return false;
    }

    public void sleepAtHome() {
        if (energy > 0) {
            energy = MAX_ENERGY;
        }
    }

    public boolean buyFood(int price, float amount) {
        if (price <= 0 || price > money || !Float.isFinite(amount) || amount <= 0 || food >= MAX_FOOD) {
            return false;
        }
        money -= price;
        food = Math.min(MAX_FOOD, food + amount);
        return true;
    }

    public void continueRest(long savedRestUntilMillis) {
        if (savedRestUntilMillis > 0L) {
            energy = 0;
            restUntilMillis = savedRestUntilMillis;
        }
    }
}
