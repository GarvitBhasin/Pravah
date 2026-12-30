package com.pravah.Representations;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.Orchestration.WorkflowStatus;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record WorkflowOutput(
    UUID executionId,
    UUID workflowId,
    WorkflowStatus status,
    Instant startedAt,
    Instant completedAt,
    JsonNode input,
    JsonNode output,
    Map<Node, NodeOutput> nodeResults) {
  public WorkflowOutput {
    nodeResults = Map.copyOf(nodeResults);
  }

  public WorkflowOutput(
      UUID workflowId,
      WorkflowStatus status,
      Instant startedAt,
      Instant completedAt,
      JsonNode input,
      JsonNode output,
      Map<Node, NodeOutput> nodeResults) {
    this(
        UUID.randomUUID(),
        workflowId,
        status,
        startedAt,
        completedAt,
        input,
        output,
        nodeResults);
  }
}
