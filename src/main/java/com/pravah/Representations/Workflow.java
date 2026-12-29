package com.pravah.workflows;

import com.pravah.workflows.edge.Edge;
import com.pravah.workflows.node.Node;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class Workflow {

    private final UUID id;
    private final String name;
    private final Map<Node, Edge> nodes;
    private final Set<Edge> edges;

    public Workflow (UUID id, String name, Map<Node, Edge> nodes, Set<Edge> edges) {

        DAGValidator validator = new DAGValidator(nodes, edges);
        if (!validator.validateGraph()) {
            throw new IllegalArgumentException("Invalid graph");
        }

        this.id = id;
        this.name = name;
        this.nodes = nodes;
        this.edges = edges;
    }
}
