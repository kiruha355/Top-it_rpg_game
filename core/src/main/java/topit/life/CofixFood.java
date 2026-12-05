package topit.life;

public enum CofixFood {
    CROISSANT("Круассан", 25, 0.5f),
    SANDWICH("Сэндвич", 45, 1f),
    COMBO("Сэндвич и круассан", 60, 1.5f);

    public final String title;
    public final int price;
    public final float food;

    CofixFood(String title, int price, float food) {
        this.title = title;
        this.price = price;
        this.food = food;
    }

    public boolean buy(StudentStats stats) {
        return stats.buyFood(price, food);
    }
}
