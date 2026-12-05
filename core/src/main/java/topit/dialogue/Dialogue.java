package topit.dialogue;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Dialogue {
    private final String id;
    private final String startNodeId;
    private final Map<String, DialogueNode> nodes;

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
        return builder(id)
            .addNode(DialogueNode.builder("start").addLine(speaker, text).build())
            .build();
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private String startNodeId;
        private final Map<String, DialogueNode> nodes = new LinkedHashMap<>();

        private Builder(String id) {
            this.id = id;
        }

        public Builder startNode(String startNodeId) {
            this.startNodeId = startNodeId;
            return this;
        }

        public Builder addNode(DialogueNode node) {
            Objects.requireNonNull(node, "node");
            if (startNodeId == null) {
                startNodeId = node.id();
            }
            nodes.put(node.id(), node);
            return this;
        }

        public Dialogue build() {
            if (startNodeId == null) {
                throw new IllegalStateException("Dialogue has no nodes: " + id);
            }
            return new Dialogue(id, startNodeId, nodes);
        }
    }
}
