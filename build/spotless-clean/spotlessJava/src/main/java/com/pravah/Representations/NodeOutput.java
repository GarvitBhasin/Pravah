package com.pravah.Representations;

import com.fasterxml.jackson.databind.JsonNode;
import com.pravah.Orchestration.NodeStatus;

public record NodeOutput(Node node, NodeStatus status, JsonNode output) {}
