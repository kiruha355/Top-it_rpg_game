package topit.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import topit.dialogue.Dialogue;
import topit.dialogue.DialogueContext;
import topit.dialogue.DialogueSession;
import topit.inventory.Inventory;
import topit.inventory.Item;
import topit.quest.QuestLog;
import topit.world.Npc;
import topit.life.StudentLife;
import topit.world.Player;
import topit.world.World;

public class GameSession implements DialogueContext {
    private World world;
    private final Player player;
    private final LostStone stone;
    private final Map<World, List<Npc>> npcsByWorld = new HashMap<>();
    private final Inventory inventory = new Inventory();
    private final QuestLog questLog = new QuestLog();
    private final Map<String, Item> itemCatalog = new HashMap<>();
    private final Map<String, Dialogue> dialogues = new HashMap<>();
    private final Set<String> flags = new HashSet<>();
    private DialogueSession activeDialogue;
    private Npc activeNpc;
    private FirstDay firstDay;

    void startFirstDay(StudentLife life, World hall) {
        firstDay = new FirstDay(this, life, hall);
    }

    public FirstDay firstDay() {
        return firstDay;
    }

    boolean consumeFlag(String flag) {
        return flags.remove(flag);
    }

    public GameSession(World world) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = new Player(world);
        this.stone = new LostStone(world);
    }

    public LostStone stone() {
        return stone;
    }

    public World world() {
        return world;
    }

    public void changeWorld(World nextWorld, float playerX, float playerY) {
        closeDialogue();
        this.world = Objects.requireNonNull(nextWorld, "nextWorld");
        this.player.setPosition(playerX, playerY);
    }

    public Player player() {
        return player;
    }

    public List<Npc> npcs() {
        List<Npc> list = npcsByWorld.get(world);
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(list);
    }

    public Inventory inventory() {
        return inventory;
    }

    public QuestLog questLog() {
        return questLog;
    }

    public void addNpc(World location, Npc npc) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(npc, "npc");
        npcsByWorld.computeIfAbsent(location, key -> new ArrayList<>()).add(npc);
    }

    public void registerItem(Item item) {
        Objects.requireNonNull(item, "item");
        itemCatalog.put(item.id(), item);
    }

    public void registerDialogue(Dialogue dialogue) {
        Objects.requireNonNull(dialogue, "dialogue");
        dialogues.put(dialogue.id(), dialogue);
    }

    public Npc findNearestInteractableNpc() {
        Npc best = null;
        float bestDistSq = Float.MAX_VALUE;
        for (Npc npc : npcs()) {
            if (!npc.isNear(player)) {
                continue;
            }
            float distSq = npc.distanceSquaredTo(player);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = npc;
            }
        }
        return best;
    }

    public boolean isDialogueActive() {
        return activeDialogue != null && !activeDialogue.isFinished();
    }

    public DialogueSession activeDialogue() {
        return activeDialogue;
    }

    public Npc activeNpc() {
        return activeNpc;
    }

    public boolean startDialogue(Npc npc) {
        if (npc == null || isDialogueActive() || !npcs().contains(npc) || !npc.isNear(player)) {
            return false;
        }
        Dialogue dialogue = firstDay == null ? dialogues.get(npc.dialogueId()) : firstDay.dialogueFor(npc);
        if (dialogue == null) {
            return false;
        }
        if (npc.id().equals("guide")) dialogue = stone.offerGift(this, dialogue);
        activeNpc = npc;
        activeDialogue = new DialogueSession(dialogue, this);
        return true;
    }

    public void advanceDialogue() {
        if (!isDialogueActive()) {
            return;
        }
        activeDialogue.advance();
        if (activeDialogue.isFinished()) {
            closeDialogue();
        }
    }

    public void chooseDialogueOption(int index) {
        if (!isDialogueActive()) {
            return;
        }
        activeDialogue.choose(index);
        if (activeDialogue.isFinished()) {
            closeDialogue();
        }
    }

    public void closeDialogue() {
        activeDialogue = null;
        activeNpc = null;
    }

    @Override
    public boolean hasFlag(String flag) {
        return flags.contains(flag);
    }

    @Override
    public void setFlag(String flag) {
        if (flag != null) {
            flags.add(flag);
        }
    }

    @Override
    public boolean hasItem(String itemId) {
        return inventory.hasItem(itemId);
    }

    @Override
    public void giveItem(String itemId) {
        Item item = itemCatalog.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Unknown item id: " + itemId);
        }
        inventory.addItem(item, 1);
    }

    @Override
    public void takeItem(String itemId) {
        inventory.removeItem(itemId, 1);
    }

    @Override
    public void startQuest(String questId) {
        questLog.startQuest(questId);
    }

    @Override
    public void advanceQuest(String questId) {
        questLog.advanceQuest(questId);
    }

    @Override
    public void completeQuest(String questId) {
        questLog.completeQuest(questId);
    }
}
