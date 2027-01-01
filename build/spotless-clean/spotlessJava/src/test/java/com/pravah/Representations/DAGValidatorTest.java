package com.pravah.Representations;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pravah.Orchestration.DAGValidator;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DAGValidatorTest {
  private final ObjectMapper mapper = new ObjectMapper();

  private Node node(String name) {
    return new Node(name, NodeType.PYTHON_CODE, mapper.createObjectNode());
  }

  @Test
  void acceptsSingleLinearBranchingAndIndependentAcyclicGraphs() {
    Node a = node("a");
    Node b = node("b");
    Node c = node("c");
    Node d = node("d");
    Edge ab = new Edge(a, b);
    Edge ac = new Edge(a, c);
    Edge cd = new Edge(c, d);
    assertThat(valid(Map.of(a, Set.of()), Set.of())).isTrue();
    assertThat(valid(Map.of(a, Set.of(ab), b, Set.of()), Set.of(ab))).isTrue();
    assertThat(valid(Map.of(a, Set.of(ab, ac), b, Set.of(), c, Set.of()), Set.of(ab, ac))).isTrue();
    assertThat(valid(Map.of(a, Set.of(), b, Set.of(), c, Set.of(cd), d, Set.of()), Set.of(cd)))
        .isTrue();
  }

  @Test
  void rejectsCyclesSelfLoopsMissingNodesAndInconsistentMappings() {
    Node a = node("a");
    Node b = node("b");
    Edge ab = new Edge(a, b);
    Edge ba = new Edge(b, a);
    assertThat(valid(Map.of(a, Set.of(ab), b, Set.of(ba)), Set.of(ab, ba))).isFalse();
    Edge loop = new Edge(a, a);
    assertThat(valid(Map.of(a, Set.of(loop)), Set.of(loop))).isFalse();
    assertThat(valid(Map.of(a, Set.of()), Set.of(ab))).isFalse();
    assertThat(valid(Map.of(a, Set.of()), Set.of(ab))).isFalse();
    assertThat(valid(Map.of(a, Set.of(ab), b, Set.of()), Set.of())).isFalse();
  }

  private boolean valid(Map<Node, Set<Edge>> nodes, Set<Edge> edges) {
    return new DAGValidator(nodes, edges).isValidGraph();
  }
}
