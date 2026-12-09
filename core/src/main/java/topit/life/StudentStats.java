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

    void restore(int money, float food, float energy) {
        this.money = Math.max(0, money);
        this.food = Math.max(0, Math.min(MAX_FOOD, food));
        this.energy = Math.max(0, Math.min(MAX_ENERGY, energy));
    }

    public int money() {
        return money;
    }

    public float food() {
        return food;
    }

    public float energy() {
        return energy;
    }

    public boolean hungry() {
        return food < TASK_FOOD_COST;
    }

    public void rewardSuccess() {
        money += TASK_REWARD_MONEY;
        food = Math.max(0f, food - TASK_FOOD_COST);
    }

    void punishFailure() {
        energy = Math.max(0, energy - TASK_FAILURE_ENERGY_COST);
    }

    void restoreEnergy() {
        energy = MAX_ENERGY;
    }

    public boolean buyFood(int price, float amount) {
        if (price <= 0 || price > money || !Float.isFinite(amount) || amount <= 0 || food >= MAX_FOOD) {
            return false;
        }
        money -= price;
        food = Math.min(MAX_FOOD, food + amount);
        return true;
    }
}
