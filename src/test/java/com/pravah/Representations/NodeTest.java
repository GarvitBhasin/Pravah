package com.pravah.Representations;

import static org.assertj.core.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NodeTest {
  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void createsUuidAndDefensivelyCopiesObjectConfig() {
    var config = mapper.createObjectNode().put("value", "before");
    var node = new Node("node", NodeType.PYTHON_CODE, config);
    config.put("value", "after");
    ((com.fasterxml.jackson.databind.node.ObjectNode) node.config())
        .put("value", "retrieved mutation");
    assertThat(node.id()).isNotNull();
    assertThat(node.config().get("value").asText()).isEqualTo("before");
    assertThat(new Node(UUID.randomUUID(), "ok", NodeType.LLM, mapper.createObjectNode()))
        .isNotNull();
  }

  @Test
  void rejectsInvalidFields() {
    var config = mapper.createObjectNode();
    assertThatNullPointerException().isThrownBy(() -> new Node(null, "x", NodeType.LLM, config));
    assertThatNullPointerException().isThrownBy(() -> new Node("x", null, config));
    assertThatNullPointerException().isThrownBy(() -> new Node("x", NodeType.LLM, null));
    assertThatIllegalArgumentException().isThrownBy(() -> new Node(" ", NodeType.LLM, config));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Node("x", NodeType.LLM, mapper.getNodeFactory().textNode("bad")));
  }
}
