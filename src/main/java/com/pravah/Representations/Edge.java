package com.pravah.workflows.edge;

import java.util.Objects;
import java.util.UUID;

public class Edge {

    private final UUID id;
    private final UUID sourceNodeId;
    private final UUID sourcePortId;
    private final UUID targetNodeId;
    private final UUID targetPortId;

    public Edge (UUID id, UUID sourceNodeId, UUID sourcePortId, UUID targetNodeId, UUID targetPortId) {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(sourceNodeId, "sourceNodeId cannot be null");
        Objects.requireNonNull(sourcePortId, "sourcePortId cannot be null");
        Objects.requireNonNull(targetNodeId, "targetNodeId cannot be null");
        Objects.requireNonNull(targetPortId, "targetPortId cannot be null");

        this.id = id;
        this.sourceNodeId = sourceNodeId;
        this.sourcePortId = sourcePortId;
        this.targetNodeId = targetNodeId;
        this.targetPortId = targetPortId;
    }
}
