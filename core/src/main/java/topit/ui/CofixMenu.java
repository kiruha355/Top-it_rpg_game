package topit.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import topit.config.GameConfig;
import topit.life.CofixFood;
import topit.life.StudentStats;

public final class CofixMenu extends Table {
    private final StudentStats stats;
    private final Runnable purchased;
    private final Label message;
    private final CofixFood[] foods = CofixFood.values();

    public CofixMenu(Skin skin, StudentStats stats, Runnable purchased) {
        this.purchased = purchased;
        this.stats = stats;
        setFillParent(true);
        setTouchable(Touchable.enabled);
        setVisible(false);
        Table panel = new Table();
        panel.setBackground(skin.getDrawable("panel"));
        panel.pad(18);
        panel.add(new Label("Cofix", skin, "speaker")).left();
        TextButton close = new TextButton("Закрыть [Esc]", skin, "choice");
        close.addListener(click(() -> setVisible(false)));
        panel.add(close).right().height(32).width(148).row();
        for (int i = 0; i < foods.length; i++) {
            CofixFood food = foods[i];
            TextButton row = new TextButton("", skin, "choice");
            row.clearChildren();
            row.pad(10);
            row.add(new Label((i + 1) + ". " + food.title, skin, "small")).expandX().left();
            row.add(new Label("+" + HudOverlay.amount(food.food) + " еды", skin, "accent")).width(110);
            row.add(new Label(food.price + " руб.", skin, "small")).right();
            row.addListener(click(() -> purchase(food)));
            panel.add(row).colspan(2).width(440).height(44).padTop(8).row();
        }
        message = new Label("", skin, "small");
        panel.add(message).colspan(2).left().padTop(14);
        add(panel);
    }

    public void open() {
        message.setText(stats.food() >= GameConfig.MAX_FOOD ? "Ты уже сыт." : "Выбери еду мышью или клавишами 1, 2, 3.");
        setVisible(true);
    }

    public void handleKeys() {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            setVisible(false);
            return;
        }
        for (int i = 0; i < foods.length; i++) {
            if (Gdx.input.isKeyJustPressed(Keys.NUM_1 + i)) {
                purchase(foods[i]);
                return;
            }
        }
    }

    private void purchase(CofixFood item) {
        float before = stats.food();
        if (item.buy(stats)) {
            purchased.run();
            message.setText(item.title + "   -" + item.price + " руб.   +" + HudOverlay.amount(stats.food() - before) + " еды");
        } else {
            message.setText(before >= GameConfig.MAX_FOOD ? "Ты уже сыт. Деньги остались у тебя." : "Не хватает денег.");
        }
    }

    private static ClickListener click(Runnable action) {
        return new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }
}
