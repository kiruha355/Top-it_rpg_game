package topit.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import java.util.List;
import java.util.function.IntConsumer;
import topit.config.GameConfig;
import topit.game.GameSession;
import topit.inventory.InventorySlot;
import topit.quest.Quest;
import topit.quest.QuestStage;
import topit.world.Npc;

public class HudOverlay extends Table {
    private final Skin skin;
    private final Label questTitleLabel;
    private final Label questStageLabel;
    private final Table inventoryPanel;
    private final Table inventoryItemsTable;
    private final TextButton actionButton;
    private final TextButton exitHallButton;
    private final TextButton talkButton;
    private final DialoguePanel dialoguePanel;
    private boolean inventoryOpen;

    public HudOverlay(
        Skin skin,
        Runnable onOpenDialogue,
        Runnable onAdvanceDialogue,
        IntConsumer onSelectChoice,
        Runnable onPrimaryAction,
        Runnable onExitHall
    ) {
        this.skin = skin;
        setFillParent(true);
        pad(GameConfig.HUD_PADDING);

        Table questPanel = new Table();
        questPanel.setBackground(skin.getDrawable("panel-dark"));
        questPanel.pad(10f);
        questTitleLabel = new Label("Задание", skin, "accent");
        questStageLabel = new Label("", skin, "small");
        questStageLabel.setWrap(true);
        questStageLabel.setAlignment(Align.topLeft);
        questPanel.add(questTitleLabel).left().growX().padBottom(4f).row();
        questPanel.add(questStageLabel).width(GameConfig.QUEST_PANEL_MAX_WIDTH - 24f).left();

        TextButton inventoryToggle = new TextButton("Рюкзак [I]", skin, "choice");
        inventoryToggle.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleInventory();
            }
        });

        exitHallButton = new TextButton("Во двор [Esc]", skin, "choice");
        exitHallButton.setVisible(false);
        exitHallButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onExitHall.run();
            }
        });

        inventoryPanel = new Table();
        inventoryPanel.setBackground(skin.getDrawable("panel-dark"));
        inventoryPanel.pad(10f);
        inventoryPanel.setVisible(false);
        Label invTitle = new Label("Инвентарь", skin, "accent");
        inventoryItemsTable = new Table();
        inventoryPanel.add(invTitle).left().padBottom(6f).row();
        inventoryPanel.add(inventoryItemsTable).growX();

        Table rightColumn = new Table();
        rightColumn.add(inventoryToggle).size(GameConfig.HUD_INVENTORY_BUTTON_WIDTH, GameConfig.HUD_INVENTORY_BUTTON_HEIGHT).right().row();
        rightColumn.add(exitHallButton).size(GameConfig.HUD_INVENTORY_BUTTON_WIDTH, GameConfig.HUD_INVENTORY_BUTTON_HEIGHT).padTop(6f).right().row();
        rightColumn.add(inventoryPanel).width(GameConfig.INVENTORY_PANEL_WIDTH).padTop(8f).right();

        Table topRow = new Table();
        topRow.add(questPanel).top().left();
        topRow.add().expandX();
        topRow.add(rightColumn).top().right();

        actionButton = new TextButton("", skin);
        actionButton.setVisible(false);
        actionButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onPrimaryAction.run();
            }
        });

        talkButton = new TextButton("Диалог [E]", skin);
        talkButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onOpenDialogue.run();
            }
        });

        dialoguePanel = new DialoguePanel(skin, onAdvanceDialogue, onSelectChoice);

        Table actionRow = new Table();
        actionRow.add(actionButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH + 30f, GameConfig.HUD_ACTION_BUTTON_HEIGHT).left();
        actionRow.add().expandX();
        actionRow.add(talkButton).size(GameConfig.HUD_ACTION_BUTTON_WIDTH, GameConfig.HUD_ACTION_BUTTON_HEIGHT).right();

        Table bottomRow = new Table();
        bottomRow.add(actionRow).growX().bottom().row();
        bottomRow.add(dialoguePanel).growX().minHeight(GameConfig.DIALOGUE_PANEL_HEIGHT).padTop(8f);

        add(topRow).growX().top().row();
        add().expand().row();
        add(bottomRow).growX().bottom();
    }

    public void toggleInventory() {
        inventoryOpen = !inventoryOpen;
        inventoryPanel.setVisible(inventoryOpen);
    }

    public void refresh(GameSession session, String actionLabel, boolean showExitHall) {
        refreshQuest(session);
        refreshInventory(session);

        boolean inDialogue = session.isDialogueActive();
        Npc nearest = inDialogue ? null : session.findNearestInteractableNpc();
        talkButton.setVisible(!inDialogue && nearest != null);
        boolean showAction = !inDialogue && actionLabel != null;
        actionButton.setVisible(showAction);
        if (showAction) {
            actionButton.setText(actionLabel);
        }
        exitHallButton.setVisible(!inDialogue && showExitHall);
        dialoguePanel.refresh(session.activeDialogue(), session.activeNpc());
    }

    private void refreshQuest(GameSession session) {
        List<Quest> active = session.questLog().activeQuests();
        if (!active.isEmpty()) {
            Quest primary = active.get(0);
            QuestStage stage = primary.currentStage();
            questTitleLabel.setText(primary.title());
            questStageLabel.setText(stage != null ? stage.description() : "");
            return;
        }
        List<Quest> completed = session.questLog().completedQuests();
        if (!completed.isEmpty()) {
            questTitleLabel.setText("Задание выполнено");
            questStageLabel.setText(completed.get(completed.size() - 1).title());
            return;
        }
        questTitleLabel.setText("Задания");
        questStageLabel.setText("Поговорите с персонажами во дворе МАИ");
    }

    private void refreshInventory(GameSession session) {
        if (!inventoryOpen) {
            return;
        }
        inventoryItemsTable.clearChildren();
        List<InventorySlot> slots = session.inventory().slots();
        if (slots.isEmpty()) {
            inventoryItemsTable.add(new Label("Пусто", skin, "muted")).left();
            return;
        }
        for (InventorySlot slot : slots) {
            String line = slot.item().name() + (slot.quantity() > 1 ? " x" + slot.quantity() : "");
            Label itemLabel = new Label(line, skin, "small");
            inventoryItemsTable.add(itemLabel).left().growX().padBottom(4f).row();
        }
    }
}
