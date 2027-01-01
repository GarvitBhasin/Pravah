package com.pravah.Orchestration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pravah.NodeExecutors.ExecutorRouter;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NodeSchedulerTest {
  private final ObjectMapper mapper = new ObjectMapper();

  private Node node(String name) {
    return new Node(name, NodeType.PYTHON_CODE, mapper.createObjectNode());
  }

  @Test
  void executesLinearWorkflowAndPassesDirectPredecessorOutput() {
    Node first = node("first"), second = node("second");
    Edge edge = new Edge(first, second);
    Workflow workflow =
        new Workflow("linear", Map.of(first, Set.of(edge), second, Set.of()), Set.of(edge));
    NodeExecutor executor = mock(NodeExecutor.class);
    when(executor.execute(eq(first), any())).thenReturn(mapper.createObjectNode().put("value", 7));
    when(executor.execute(eq(second), any()))
        .thenAnswer(
            invocation -> {
              assertThat(
                      invocation
                          .<com.fasterxml.jackson.databind.JsonNode>getArgument(1)
                          .path("first")
                          .path("value")
                          .asInt())
                  .isEqualTo(7);
              return mapper.createObjectNode().put("done", true);
            });
    ExecutorRouter router = mock(ExecutorRouter.class);
    when(router.getExecutor(NodeType.PYTHON_CODE)).thenReturn(executor);

    WorkflowOutput output = new NodeScheduler(workflow, router, 2).startScheduler();
    assertThat(output.status()).isEqualTo(WorkflowStatus.COMPLETED);
    assertThat(output.nodeResults())
        .hasSize(2)
        .allSatisfy((n, result) -> assertThat(result.status()).isEqualTo(NodeStatus.COMPLETED));
    verify(executor).execute(first, mapper.createObjectNode());
    verify(executor).execute(eq(second), any());
  }

  @Test
  void marksWorkflowFailedAndDoesNotScheduleDownstreamNode() {
    Node first = node("first"), second = node("second");
    Edge edge = new Edge(first, second);
    Workflow workflow =
        new Workflow("failure", Map.of(first, Set.of(edge), second, Set.of()), Set.of(edge));
    NodeExecutor executor = mock(NodeExecutor.class);
    when(executor.execute(eq(first), any())).thenThrow(new IllegalStateException("boom"));
    ExecutorRouter router = mock(ExecutorRouter.class);
    when(router.getExecutor(NodeType.PYTHON_CODE)).thenReturn(executor);
    WorkflowOutput output = new NodeScheduler(workflow, router, 1).startScheduler();
    assertThat(output.status()).isEqualTo(WorkflowStatus.FAILED);
    assertThat(output.nodeResults().get(first).status()).isEqualTo(NodeStatus.FAILED);
    assertThat(output.nodeResults().get(second).status()).isEqualTo(NodeStatus.PENDING);
    verify(executor, times(1)).execute(any(), any());
  }
}
