package topit.game;

import topit.dialogue.Dialogue;
import topit.dialogue.DialogueChoice;
import topit.dialogue.DialogueEffect;
import topit.dialogue.DialogueNode;
import topit.inventory.Item;
import topit.world.World;

public final class LostStone {
    public static final int X = 428;
    public static final int Y = 1818;
    private static final Item STONE = new Item("stone", "Гладкий камень", "На камне вырезан маленький самолёт.", false);
    private final World courtyard;
    private boolean pickedUp;

    LostStone(World courtyard) {
        this.courtyard = courtyard;
    }

    void restore(GameSession session, boolean collected, boolean held) {
        pickedUp = collected || held;
        if (held) session.inventory().addItem(STONE, 1);
    }

    public boolean visible(World world) {
        return !pickedUp && world == courtyard;
    }

    public boolean nearby(GameSession session) {
        return visible(session.world()) && Math.hypot(session.player().x() - X, session.player().y() - Y) <= 38;
    }

    public boolean collect(GameSession session) {
        if (!nearby(session) || !session.inventory().addItem(STONE, 1)) return false;
        pickedUp = true;
        return true;
    }

    Dialogue offerGift(GameSession session, Dialogue normal) {
        if (!session.hasItem(STONE.id())) return normal;
        DialogueNode opening = DialogueNode.builder("lost_stone")
            .addLine("Студентка", "Ты случайно не видел камень с маленьким самолётом?")
            .addChoice(DialogueChoice.builder("Подарить камень")
                .requireItem(STONE.id())
                .addEffect(DialogueEffect.builder().takeItem(STONE.id()).build())
                .nextNode("thanks").build())
            .addChoice(DialogueChoice.builder("Поговорить об учёбе").nextNode(normal.startNodeId()).build())
            .build();
        DialogueNode thanks = DialogueNode.builder("thanks")
            .addLine("Студентка", "Большое тебе спасибо! Я его искала.")
            .build();
        return normal.withOpening(opening, thanks);
    }
}
