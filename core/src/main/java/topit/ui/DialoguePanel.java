package topit.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import java.util.List;
import java.util.function.IntConsumer;
import topit.config.GameConfig;
import topit.dialogue.DialogueChoice;
import topit.dialogue.DialogueLine;
import topit.dialogue.DialogueSession;
import topit.world.Npc;

public class DialoguePanel extends Table {
    private final Skin skin;
    private final Image portraitSwatch;
    private final Label speakerLabel;
    private final Label pageLabel;
    private final Label bodyLabel;
    private final Table actionsTable;
    private final Runnable onAdvance;
    private final IntConsumer onChoice;

    public DialoguePanel(Skin skin, Runnable onAdvance, IntConsumer onChoice) {
        this.skin = skin;
        this.onAdvance = onAdvance;
        this.onChoice = onChoice;

        setBackground(skin.getDrawable("panel"));
        pad(14f);

        Table portraitBox = new Table();
        portraitBox.setBackground(skin.getDrawable("portrait-frame"));
        portraitSwatch = new Image(skin.getDrawable("white-pixel"));
        portraitBox.add(portraitSwatch).size(38f, 38f);

        speakerLabel = new Label("", skin, "speaker");
        pageLabel = new Label("", skin, "muted");
        bodyLabel = new Label("", skin, "default");
        bodyLabel.setWrap(true);
        bodyLabel.setAlignment(Align.topLeft);

        actionsTable = new Table();

        Table header = new Table();
        header.add(speakerLabel).left().expandX();
        header.add(pageLabel).right();

        Table content = new Table();
        content.add(header).growX().padBottom(6f).row();
        content.add(bodyLabel).grow().top().left().padBottom(8f).row();
        content.add(actionsTable).growX().bottom();

        add(portraitBox).size(GameConfig.DIALOGUE_PORTRAIT_SIZE).top().padRight(14f);
        add(content).grow();
    }

    public void refresh(DialogueSession session, Npc npc) {
        if (session == null || session.isFinished()) {
            setVisible(false);
            return;
        }
        setVisible(true);

        DialogueLine line = session.currentLine();
        speakerLabel.setText(line.speaker());
        pageLabel.setText(session.currentPageNumber() + " / " + session.totalPagesInNode());
        bodyLabel.setText(line.text());

        if (npc != null) {
            portraitSwatch.setColor(Painter.fromRgbInt(npc.colorRgb()));
        } else {
            portraitSwatch.setColor(Color.LIGHT_GRAY);
        }

        actionsTable.clearChildren();
        List<DialogueChoice> choices = session.availableChoices();
        if (!choices.isEmpty()) {
            for (int i = 0; i < choices.size(); i++) {
                final int choiceIndex = i;
                TextButton choiceButton = new TextButton(choices.get(i).label(), skin, "choice");
                choiceButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        onChoice.accept(choiceIndex);
                    }
                });
                actionsTable.add(choiceButton).left().padRight(8f).height(34f).padTop(2f);
            }
            actionsTable.add().expandX();
        } else {
            actionsTable.add().expandX();
            String nextText = session.isOnLastLineOfNode() ? "Закрыть" : "Далее";
            TextButton nextButton = new TextButton(nextText, skin);
            nextButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onAdvance.run();
                }
            });
            actionsTable.add(nextButton).size(GameConfig.DIALOGUE_NEXT_BUTTON_WIDTH, GameConfig.DIALOGUE_NEXT_BUTTON_HEIGHT).right();
        }
    }
}
