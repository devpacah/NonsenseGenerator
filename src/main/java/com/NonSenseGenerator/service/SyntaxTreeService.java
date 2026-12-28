package com.NonSenseGenerator.service;

import com.NonSenseGenerator.model.TreeNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// This service builds a syntax tree from the Google NL API response
// https://cloud.google.com/natural-language/docs/reference/rest/v1/Token#dependencyedge

@Service
public class SyntaxTreeService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Build a tree from the tokens and convert it to JSON for the frontend
    public String buildAndSerializeTree(JsonNode tokensNode) throws Exception {
        TreeNode root = buildTreeFromJsonNode(tokensNode);
        return objectMapper
                .writerWithDefaultPrettyPrinter() // For formatted JSON
                .writeValueAsString(root);  // Convert to JSON string
    }
    
    // Build a tree structure from the tokens
    public TreeNode buildTreeFromJsonNode(JsonNode tokens) {
        // Create nodes for all tokens
        List<TreeNode> nodes = new ArrayList<>();
        List<Integer> headIndices = new ArrayList<>();
        
        // create all nodes
        for (JsonNode token : tokens) {
            String content = token.path("text").path("content").asText();
            JsonNode edgeNode = token.path("dependencyEdge");
            String label = edgeNode.path("label").asText();
            int headIndex = edgeNode.path("headTokenIndex").asInt();

            // Create TreeNode and track head indices
            nodes.add(new TreeNode(content, label));
            headIndices.add(headIndex);
        }

        TreeNode root = null;
        for (int i = 0; i < nodes.size(); i++) {
            int headIndex = headIndices.get(i);

            //link children to parents
            // This creates the tree structure
            if (headIndex != i) { // Skip root (self-reference)
                nodes.get(headIndex).getChildren().add(nodes.get(i));
            }
            // Find root node (headTokenIndex == own index)
            // Usually this is the main verb of the sentence
            if (headIndex == i) {
                root = nodes.get(i);
            }
        }
        return root;  // Return the root of the tree
    }
}
