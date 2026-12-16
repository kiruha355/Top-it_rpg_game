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
    private static final Item STONE = new Item("stone", "Гладкий камень", false);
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
        DialogueNode opening = new DialogueNode("lost_stone")
            .line("Студентка", "Ты случайно не видел камень с маленьким самолётом?")
            .choice(new DialogueChoice("Подарить камень", "thanks")
                .requireItem(STONE.id())
                .effect(new DialogueEffect().takeItem(STONE.id())))
            .choice(new DialogueChoice("Поговорить об учёбе", normal.startNodeId()));
        DialogueNode thanks = new DialogueNode("thanks")
            .line("Студентка", "Большое тебе спасибо! Я его искала.");
        return normal.withOpening(opening, thanks);
    }
}
