package com.pravah.Representations;

import static org.assertj.core.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WorkflowTest {
  @Test
  void acceptsValidGraphAndDefensivelyCopiesNestedCollections() {
    Node a = new Node("a", NodeType.LLM, new ObjectMapper().createObjectNode());
    Map<Node, Set<Edge>> nodes = new HashMap<>();
    nodes.put(a, new HashSet<>());
    Set<Edge> edges = new HashSet<>();
    Workflow workflow = new Workflow("flow", nodes, edges);
    nodes.clear();
    edges.add(new Edge(a, a));
    assertThat(workflow.id()).isNotNull();
    assertThat(workflow.nodes()).hasSize(1);
    assertThat(workflow.edges()).isEmpty();
    assertThatThrownBy(() -> workflow.nodes().clear())
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void rejectsEmptyOrInvalidInputs() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Workflow("x", Map.of(), Set.of()));
    assertThatIllegalArgumentException().isThrownBy(() -> new Workflow(" ", Map.of(), Set.of()));
    assertThatNullPointerException().isThrownBy(() -> new Workflow(null, Map.of(), Set.of()));
  }
}
