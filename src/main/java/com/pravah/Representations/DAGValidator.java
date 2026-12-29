package com.pravah.workflows;

import com.pravah.workflows.edge.Edge;
import com.pravah.workflows.node.Node;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class DAGValidator {

    private final Map<Node, Edge> nodes;
    private final Set<Edge> edges;

    public DAGValidator (Map<Node, Edge> nodes, Set<Edge> edges) {
        Objects.requireNonNull(nodes, "nodes cannot be null");
        Objects.requireNonNull(edges, "edges cannot be null");

        this.nodes = nodes;
        this.edges = edges;
    }

    public boolean validateGraph () {

    }
}
