package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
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
    private static final String INTRO_TEXT = "Нажми E, чтобы поговорить со студенткой справа.";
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
    private final Label centerMessage;
    private final Table centerPanel;
    private boolean inventoryOpen;

    public HudOverlay(
        Skin skin,
        Texture pixel,
        Runnable onOpenDialogue,
        Runnable onAdvanceDialogue,
        IntConsumer onSelectChoice,
        Runnable onPrimaryAction,
        Runnable onExit
    ) {
        this.skin = skin;
        setFillParent(true);
        pad(GameConfig.HUD_PADDING);

        TextButton inventoryToggle = createLink("Рюкзак [I]");
        inventoryToggle.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleInventory();
            }
        });

        exitButton = createLink("Во двор [Esc]");
        exitButton.setVisible(false);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onExit.run();
            }
        });

        inventoryPanel = new Table();
        inventoryPanel.setBackground(skin.getDrawable("panel-dark"));
        inventoryPanel.pad(10f);
        inventoryPanel.setVisible(false);
        inventoryItemsTable = new Table();
        inventoryPanel.add(inventoryItemsTable).growX();

        Table leftColumn = new Table();
        leftColumn.add(inventoryToggle).left().row();
        leftColumn.add(exitButton).left().row();
        inventoryPanel.setWidth(GameConfig.INVENTORY_PANEL_WIDTH);

        timeLabel = new ShadowedLabel("", skin, "hud", TIME_COLOR);
        moneyLabel = new ShadowedLabel("", skin, "hud", MONEY_COLOR);
        foodLabel = new ShadowedLabel("", skin, "hud", FOOD_COLOR);
        hearts = new HeartBar(pixel);
        setCompactStats(false);

        Table topRow = new Table();
        topRow.add(leftColumn).top().left();
        topRow.add().expandX();
        topRow.add(statsColumn).top().right();

        centerMessage = new Label("", skin);
        centerMessage.setWrap(true);
        centerMessage.setAlignment(Align.center);
        centerPanel = new Table();
        centerPanel.setBackground(skin.getDrawable("panel-dark"));
        centerPanel.pad(16f);
        centerPanel.add(centerMessage).width(GameConfig.QUEST_PANEL_MAX_WIDTH + 80f);
        centerPanel.setVisible(false);

        actionButton = new TextButton("", skin);
        actionButton.setVisible(false);
        actionButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onPrimaryAction.run();
            }
        });

        talkButton = new TextButton("Поговорить [E]", skin);
        talkButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onOpenDialogue.run();
            }
        });

        dialoguePanel = new DialoguePanel(skin, onAdvanceDialogue, onSelectChoice);

        introPanel = new Table();
        introPanel.setBackground(skin.getDrawable("panel"));
        introPanel.pad(14f);
        Label introLabel = new Label(INTRO_TEXT, skin);
        introLabel.setWrap(true);
        introLabel.setAlignment(Align.left);
        introPanel.add(introLabel).growX();

        Table actionRow = new Table();
        actionRow.add(actionButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH + 30f, GameConfig.HUD_ACTION_BUTTON_HEIGHT).left();
        actionRow.add().expandX();
        actionRow.add(talkButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH, GameConfig.HUD_ACTION_BUTTON_HEIGHT).right();

        Table bottomRow = new Table();
        bottomRow.add(actionRow).growX().bottom().row();
        bottomRow.add(new Stack(dialoguePanel, introPanel)).growX().padTop(8f);

        add(topRow).growX().top().row();
        add(centerPanel).expand().row();
        add(bottomRow).growX().bottom();

        objective = new Label("", skin, "small");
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

    private TextButton createLink(String title) {
        TextButton link = new TextButton(title, skin, "link");
        link.setLabel(new ShadowedLabel(title, link.getLabel().getStyle()));
        return link;
    }

    public void toggleInventory() {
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
        refreshLife(life, session.firstDay() != null);
        boolean showObjective = session.firstDay() != null && !session.isDialogueActive() && !inventoryOpen;
        objectivePanel.setVisible(showObjective);
        if (showObjective) {
            objective.setText(session.firstDay().objective());
            objectivePanel.validate();
            objectivePanel.setHeight(objectivePanel.getPrefHeight());
            objectivePanel.setPosition(180, GameConfig.VIEWPORT_HEIGHT - 12 - objectivePanel.getHeight());
        }
        if (session.isDialogueActive() && inventoryOpen) toggleInventory();
        refreshInventory(session, life);
        if (inventoryOpen) {
            inventoryPanel.validate();
            inventoryPanel.setHeight(inventoryPanel.getPrefHeight());
            inventoryPanel.setPosition(12, GameConfig.VIEWPORT_HEIGHT - 78 - inventoryPanel.getHeight());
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

    private void refreshLife(StudentLife life, boolean firstDay) {
        timeLabel.setText("День " + life.clock().day() + "   " + life.clock().timeText());
        moneyLabel.setText(life.stats().money() + " руб.");
        foodLabel.setText("Еда " + amount(life.stats().food()) + " / " + amount(GameConfig.MAX_FOOD));
        hearts.setHearts(life.stats().energy());
        String message = firstDay && life.resting() ? "Передохни 10 секунд." : firstDay ? null : centerMessageFor(life);
        centerPanel.setVisible(message != null);
        centerMessage.setText(message == null ? "" : message);
    }

    static String amount(float value) {
        return value == Math.floor(value) ? Integer.toString((int) value) : Float.toString(value).replace('.', ',');
    }

    private static String centerMessageFor(StudentLife life) {
        if (life.resting()) {
            return "Нет сил. Играть можно после " + life.restUntilText();
        }
        if (life.plan().allDone()) {
            return "Все зачёты, лабораторные и контрольные сданы!";
        }
        return null;
    }

    private void refreshInventory(GameSession session, StudentLife life) {
        if (!inventoryOpen) {
            return;
        }
        inventoryItemsTable.clearChildren();
        if (session.firstDay() != null) {
            inventoryItemsTable.add(new Label("Первый полёт", skin, "accent")).left().padBottom(4f).row();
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
            inventoryItemsTable.add(new Label(task.title() + " (" + task.game().title() + ")", skin, "small")).left().padBottom(2f).row();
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
