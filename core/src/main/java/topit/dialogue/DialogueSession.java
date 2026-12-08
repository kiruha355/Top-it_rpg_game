package topit.dialogue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class DialogueSession {
    private final Dialogue dialogue;
    private final DialogueContext context;
    private DialogueNode currentNode;
    private int lineIndex;
    private boolean finished;

    public DialogueSession(Dialogue dialogue, DialogueContext context) {
        this.dialogue = Objects.requireNonNull(dialogue, "dialogue");
        this.context = context;
        this.currentNode = dialogue.node(dialogue.startNodeId());
        this.lineIndex = 0;
        this.finished = false;
    }

    public Dialogue dialogue() {
        return dialogue;
    }

    public boolean isFinished() {
        return finished;
    }

    public DialogueLine currentLine() {
        if (finished) {
            return null;
        }
        return currentNode.lines().get(lineIndex);
    }

    public int currentPageNumber() {
        return lineIndex + 1;
    }

    public int totalPagesInNode() {
        return currentNode.lines().size();
    }

    public boolean isOnLastLineOfNode() {
        return !finished && lineIndex == currentNode.lines().size() - 1;
    }

    public List<DialogueChoice> availableChoices() {
        if (finished || !isOnLastLineOfNode()) {
            return Collections.emptyList();
        }
        List<DialogueChoice> visible = new ArrayList<>();
        for (DialogueChoice choice : currentNode.choices()) {
            if (choice.isAvailable(context)) {
                visible.add(choice);
            }
        }
        return Collections.unmodifiableList(visible);
    }

    public boolean hasChoicesToSelect() {
        return !availableChoices().isEmpty();
    }

    public void advance() {
        if (finished || hasChoicesToSelect()) {
            return;
        }
        if (lineIndex + 1 < currentNode.lines().size()) {
            lineIndex++;
            return;
        }
        currentNode.applyOnComplete(context);
        if (currentNode.nextNodeId() != null) {
            moveToNode(currentNode.nextNodeId());
        } else {
            finished = true;
        }
    }

    public void choose(int index) {
        if (finished) {
            return;
        }
        List<DialogueChoice> choices = availableChoices();
        if (index < 0 || index >= choices.size()) {
            throw new IndexOutOfBoundsException("Invalid choice index: " + index);
        }
        DialogueChoice choice = choices.get(index);
        currentNode.applyOnComplete(context);
        choice.applyEffects(context);
        if (choice.nextNodeId() != null) {
            moveToNode(choice.nextNodeId());
        } else {
            finished = true;
        }
    }

    private void moveToNode(String nodeId) {
        currentNode = dialogue.node(nodeId);
        lineIndex = 0;
    }
}
