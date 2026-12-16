package topit.dialogue;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Dialogue {
    private final String id;
    private final String startNodeId;
    private final Map<String, DialogueNode> nodes;

    public Dialogue(String id, DialogueNode... nodes) {
        this.id = Objects.requireNonNull(id, "id");
        if (nodes == null || nodes.length == 0) {
            throw new IllegalArgumentException("Dialogue has no nodes: " + id);
        }
        Map<String, DialogueNode> map = new LinkedHashMap<>();
        for (DialogueNode node : nodes) {
            Objects.requireNonNull(node, "node");
            if (node.lines().isEmpty()) {
                throw new IllegalArgumentException("DialogueNode must have at least one line: " + node.id());
            }
            map.put(node.id(), node);
        }
        this.startNodeId = nodes[0].id();
        this.nodes = Collections.unmodifiableMap(map);
    }

    private Dialogue(String id, String startNodeId, Map<String, DialogueNode> nodes) {
        this.id = Objects.requireNonNull(id, "id");
        this.startNodeId = Objects.requireNonNull(startNodeId, "startNodeId");
        if (!nodes.containsKey(startNodeId)) {
            throw new IllegalArgumentException("Missing start node: " + startNodeId);
        }
        this.nodes = Collections.unmodifiableMap(new LinkedHashMap<>(nodes));
    }

    public Dialogue withOpening(DialogueNode opening, DialogueNode response) {
        Map<String, DialogueNode> extended = new LinkedHashMap<>(nodes);
        extended.put(opening.id(), opening);
        extended.put(response.id(), response);
        return new Dialogue(id, opening.id(), extended);
    }

    public String id() {
        return id;
    }

    public String startNodeId() {
        return startNodeId;
    }

    public DialogueNode node(String nodeId) {
        DialogueNode node = nodes.get(nodeId);
        if (node == null) {
            throw new IllegalArgumentException("Unknown dialogue node: " + nodeId);
        }
        return node;
    }

    public static Dialogue singlePage(String id, String speaker, String text) {
        return new Dialogue(id, new DialogueNode("start").line(speaker, text));
    }
}
