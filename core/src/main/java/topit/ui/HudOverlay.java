package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import java.util.List;
import java.util.function.IntConsumer;
import topit.config.GameConfig;
import topit.arcade.MiniGameKind;
import topit.game.GameSession;
import topit.inventory.InventorySlot;
import topit.life.StudentLife;
import topit.life.StudyTask;
import topit.world.Npc;

public class HudOverlay extends Table {
    private static final String INTRO_TEXT = "Поговори со студенткой справа [E]. Задания на сегодня лежат в рюкзаке [I].";
    private static final Color TIME_COLOR = Painter.rgb(245, 206, 102);
    private static final Color MONEY_COLOR = Painter.rgb(140, 226, 140);
    private static final Color FOOD_COLOR = Painter.rgb(250, 160, 90);

    private final Skin skin;
    private final Table inventoryPanel;
    private final Table inventoryItemsTable;
    private final TextButton actionButton;
    private final TextButton exitButton;
    private final Table statsColumn = new Table();
    private final TextButton talkButton;
    private final DialoguePanel dialoguePanel;
    private final Table introPanel;
    private final Table objectivePanel = new Table();
    private final Label objective;
    private final Label timeLabel;
    private final Label moneyLabel;
    private final Label foodLabel;
    private final HeartBar hearts;
    private boolean inventoryOpen;
    private boolean inventoryChanged;
    private int shownMinute = -1;
    private int shownDay;
    private int shownMoney = -1;
    private float shownFood = -1;

    public HudOverlay(
        Skin skin,
        Texture pixel,
        Runnable onOpenDialogue,
        Runnable onAdvanceDialogue,
        IntConsumer onSelectChoice,
        Runnable onPrimaryAction,
        Runnable onExit,
        Runnable onPause
    ) {
        this.skin = skin;
        setFillParent(true);
        pad(GameConfig.HUD_PADDING);

        exitButton = createLink("Во двор [Esc]", onExit);
        exitButton.setVisible(false);
        inventoryPanel = new Table();
        inventoryPanel.setBackground(skin.getDrawable("panel-dark"));
        inventoryPanel.pad(10f);
        inventoryPanel.setVisible(false);
        inventoryItemsTable = new Table();
        inventoryPanel.add(inventoryItemsTable).growX();

        inventoryPanel.setWidth(GameConfig.INVENTORY_PANEL_WIDTH);

        timeLabel = new ShadowedLabel("", skin, "hud", TIME_COLOR);
        moneyLabel = new ShadowedLabel("", skin, "hud", MONEY_COLOR);
        foodLabel = new ShadowedLabel("", skin, "hud", FOOD_COLOR);
        hearts = new HeartBar(pixel);
        setCompactStats(false);

        actionButton = Buttons.create(skin, "", "default", onPrimaryAction);
        talkButton = Buttons.create(skin, "Поговорить [E]", "default", onOpenDialogue);
        dialoguePanel = new DialoguePanel(skin, onAdvanceDialogue, onSelectChoice);

        introPanel = new Table();
        introPanel.setBackground(skin.getDrawable("panel"));
        introPanel.pad(14f);
        Label introLabel = new Label(INTRO_TEXT, skin);
        introLabel.setWrap(true);
        introLabel.setAlignment(Align.left);
        introPanel.add(introLabel).growX();

        objective = new Label("", skin, "small");
        buildLayout(onPause);
    }

    private Table topRow(Runnable onPause) {
        Table leftColumn = new Table();
        leftColumn.add(createLink("Рюкзак [I]", this::toggleInventory)).left().row();
        leftColumn.add(createLink("Пауза [P]", onPause)).left().row();
        leftColumn.add(exitButton).left().row();
        Table topRow = new Table();
        topRow.add(leftColumn).top().left();
        topRow.add().expandX();
        topRow.add(statsColumn).top().right();
        return topRow;
    }

    private void buildLayout(Runnable onPause) {
        Table actionRow = new Table();
        actionRow.add(actionButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH + 30f, GameConfig.HUD_ACTION_BUTTON_HEIGHT).left();
        actionRow.add().expandX();
        actionRow.add(talkButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH, GameConfig.HUD_ACTION_BUTTON_HEIGHT).right();

        Table bottomRow = new Table();
        bottomRow.add(actionRow).growX().bottom().row();
        bottomRow.add(new Stack(dialoguePanel, introPanel)).growX().padTop(8f);

        add(topRow(onPause)).growX().top().row();
        add().expand().row();
        add(bottomRow).growX().bottom();

        objective.setWrap(true);
        objectivePanel.setBackground(skin.getDrawable("panel-dark"));
        objectivePanel.pad(10);
        objectivePanel.add(objective).growX();
        objectivePanel.setVisible(false);
        addActor(objectivePanel);
        addActor(inventoryPanel);
    }

    public void setCompactStats(boolean compact) {
        objectivePanel.setWidth(compact ? 330 : 425);
        statsColumn.clearChildren();
        if (compact) {
            statsColumn.add(timeLabel).right().padRight(24);
            statsColumn.add(foodLabel).right().row();
            statsColumn.add(moneyLabel).right().padRight(24);
        } else {
            statsColumn.add(timeLabel).right().row();
            statsColumn.add(moneyLabel).right().row();
            statsColumn.add(foodLabel).right().row();
        }
        statsColumn.add(hearts).right();
    }

    private TextButton createLink(String title, Runnable action) {
        TextButton link = Buttons.create(skin, title, "link", action);
        link.setLabel(new ShadowedLabel(title, link.getLabel().getStyle()));
        return link;
    }

    public void toggleInventory() {
        invalidateInventory();
        inventoryOpen = !inventoryOpen;
        inventoryPanel.setVisible(inventoryOpen);
    }

    public boolean inventoryOpen() {
        return inventoryOpen;
    }

    public boolean introVisible() {
        return introPanel.isVisible();
    }

    public void hideIntro() {
        introPanel.setVisible(false);
    }

    public void refresh(GameSession session, StudentLife life, String actionLabel, String exitLabel, Npc target) {
        refreshLife(life);
        String hint = objectiveText(session, life);
        boolean showObjective = hint != null && !session.isDialogueActive() && !inventoryOpen;
        objectivePanel.setVisible(showObjective);
        if (showObjective) {
            objective.setText(hint);
            objectivePanel.validate();
            objectivePanel.setHeight(objectivePanel.getPrefHeight());
            objectivePanel.setPosition(180, GameConfig.VIEWPORT_HEIGHT - 12 - objectivePanel.getHeight());
        }
        if (session.isDialogueActive() && inventoryOpen) toggleInventory();
        refreshInventory(session, life);
        if (inventoryOpen) {
            inventoryPanel.validate();
            inventoryPanel.setHeight(inventoryPanel.getPrefHeight());
            inventoryPanel.setPosition(12, GameConfig.VIEWPORT_HEIGHT - 108 - inventoryPanel.getHeight());
        }

        boolean inDialogue = session.isDialogueActive();
        if (inDialogue) {
            hideIntro();
        }
        talkButton.setVisible(target != null);
        boolean showAction = !inDialogue && actionLabel != null;
        actionButton.setVisible(showAction);
        if (showAction) {
            actionButton.setText(actionLabel);
        }
        exitButton.setVisible(!inDialogue && exitLabel != null);
        if (exitLabel != null) exitButton.setText(exitLabel);
        dialoguePanel.refresh(session.activeDialogue(), session.activeNpc());
    }

    private void refreshLife(StudentLife life) {
        if (shownDay != life.clock().day() || shownMinute != life.clock().minuteOfDay()) {
            shownDay = life.clock().day();
            shownMinute = life.clock().minuteOfDay();
            timeLabel.setText("День " + shownDay + "   " + life.clock().timeText());
        }
        if (shownMoney != life.stats().money() || shownFood != life.stats().food()) {
            shownMoney = life.stats().money();
            shownFood = life.stats().food();
            moneyLabel.setText(shownMoney + " руб.");
            foodLabel.setText("Еда " + amount(shownFood) + " / " + amount(GameConfig.MAX_FOOD));
        }
        hearts.setHearts(life.stats().energy());
    }

    static String amount(float value) {
        return value == Math.floor(value) ? Integer.toString((int) value) : Float.toString(value).replace('.', ',');
    }

    private static String objectiveText(GameSession session, StudentLife life) {
        if (life.resting()) {
            return life.restText();
        }
        if (session.firstDay() != null) return session.firstDay().objective();
        if (life.canEndDay()) return "На сегодня всё! Завершить день [N]";
        if (life.stats().hungry() && !life.plan().allDone()) return "Пора поесть. Зайди в Cofix у дома № 7.";
        return null;
    }

    public void invalidateInventory() {
        inventoryChanged = true;
    }

    private void refreshInventory(GameSession session, StudentLife life) {
        if (!inventoryOpen || !inventoryChanged) return;
        inventoryChanged = false;
        inventoryItemsTable.clearChildren();
        if (session.firstDay() != null) {
            inventoryItemsTable.add(new Label(session.firstDay().title(), skin, "accent")).left().padBottom(4f).row();
            Label next = new Label(session.firstDay().objective(), skin, "small");
            next.setWrap(true);
            inventoryItemsTable.add(next).width(GameConfig.INVENTORY_PANEL_WIDTH - 24).left().row();
            for (MiniGameKind game : MiniGameKind.values()) {
                if (session.firstDay().unlocked(game)) {
                    String status = game == session.firstDay().activeGame() ? "В работе" : "Сдано";
                    inventoryItemsTable.add(new Label(status + "   " + game.title(), skin, "small")).left().row();
                }
            }
        } else {
            inventoryItemsTable.add(new Label("Задания", skin, "accent")).left().padBottom(4f).row();
        }
        for (StudyTask task : life.plan().activeTasks()) {
            Label taskLabel = new Label(task.title() + " (" + task.game().title() + ")", skin, "small");
            taskLabel.setWrap(true);
            inventoryItemsTable.add(taskLabel).width(GameConfig.INVENTORY_PANEL_WIDTH - 24).left().row();
        }
        inventoryItemsTable.add(new Label("Вещи", skin, "accent")).left().padTop(8f).padBottom(4f).row();
        List<InventorySlot> slots = session.inventory().slots();
        if (slots.isEmpty()) {
            inventoryItemsTable.add(new Label("Пусто", skin, "muted")).left();
            return;
        }
        for (InventorySlot slot : slots) {
            String line = slot.item().name() + (slot.quantity() > 1 ? " x" + slot.quantity() : "");
            inventoryItemsTable.add(new Label(line, skin, "small")).left().growX().padBottom(4f).row();
        }
    }
}
