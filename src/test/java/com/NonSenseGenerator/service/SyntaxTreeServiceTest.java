package com.NonSenseGenerator.service;

import com.NonSenseGenerator.model.TreeNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SyntaxTreeServiceTest {

    private SyntaxTreeService service;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        service = new SyntaxTreeService();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void testNullInputThrows() {
        assertThrows(NullPointerException.class, () -> {
            service.buildTreeFromJsonNode(null);
        });
    }

    @Test
    public void testEmptyArrayReturnsNull() throws Exception {
        JsonNode emptyArray = objectMapper.readTree("[]");
        TreeNode root = service.buildTreeFromJsonNode(emptyArray);
        assertNull(root, "Empty token array should return null root");
    }

    @Test
    public void testSimpleChainTree() throws Exception {
        // costruiamo un array di 3 token: A->B->C (C è la radice)
        String json = """
            [
              { "text": {"content": "A"}, "dependencyEdge": {"label": "DET",  "headTokenIndex": 1} },
              { "text": {"content": "B"}, "dependencyEdge": {"label": "NSUBJ","headTokenIndex": 2} },
              { "text": {"content": "C"}, "dependencyEdge": {"label": "ROOT", "headTokenIndex": 2} }
            ]
            """;
        JsonNode tokens = objectMapper.readTree(json);
        TreeNode root = service.buildTreeFromJsonNode(tokens);

        assertNotNull(root);
        assertEquals("C", root.getContent());
        assertEquals("ROOT", root.getLabel());

        // C ha un solo figlio B
        assertEquals(1, root.getChildren().size());
        TreeNode b = root.getChildren().get(0);
        assertEquals("B", b.getContent());
        assertEquals("NSUBJ", b.getLabel());

        // B ha un solo figlio A
        assertEquals(1, b.getChildren().size());
        TreeNode a = b.getChildren().get(0);
        assertEquals("A", a.getContent());
        assertEquals("DET", a.getLabel());

        // A non ha figli
        assertTrue(a.getChildren().isEmpty());
    }

    @Test
    public void testMultipleBranches() throws Exception {
        // costruiamo: root R con figli X e Y, X ha figlio Z
        String json = """
            [
              { "text": {"content": "Z"}, "dependencyEdge": {"label": "MOD",  "headTokenIndex": 1} },
              { "text": {"content": "X"}, "dependencyEdge": {"label": "AMOD", "headTokenIndex": 2} },
              { "text": {"content": "R"}, "dependencyEdge": {"label": "ROOT", "headTokenIndex": 2} },
              { "text": {"content": "Y"}, "dependencyEdge": {"label": "NSUBJ","headTokenIndex": 2} }
            ]
            """;
        JsonNode tokens = objectMapper.readTree(json);
        TreeNode root = service.buildTreeFromJsonNode(tokens);

        assertNotNull(root);
        assertEquals("R", root.getContent());
        assertEquals("ROOT", root.getLabel());

        // R ha due figli: X e Y (in base all'ordine dei token)
        assertEquals(2, root.getChildren().size());
        TreeNode x = root.getChildren().get(0);
        TreeNode y = root.getChildren().get(1);

        assertEquals("X", x.getContent());
        assertEquals("AMOD", x.getLabel());
        assertEquals("Y", y.getContent());
        assertEquals("NSUBJ", y.getLabel());

        // X ha un figlio Z
        assertEquals(1, x.getChildren().size());
        assertEquals("Z", x.getChildren().get(0).getContent());
        assertEquals("MOD", x.getChildren().get(0).getLabel());

        // Y non ha figli
        assertTrue(y.getChildren().isEmpty());
    }

    @Test
    public void testBuildAndSerializeTreeProducesJson() throws Exception {
        String json = """
            [
              { "text": {"content": "One"},   "dependencyEdge": {"label": "DET",  "headTokenIndex": 1} },
              { "text": {"content": "test"},  "dependencyEdge": {"label": "NSUBJ","headTokenIndex": 2} },
              { "text": {"content": "works"},"dependencyEdge": {"label": "ROOT", "headTokenIndex": 2} }
            ]
            """;
        JsonNode tokens = objectMapper.readTree(json);
        String pretty = service.buildAndSerializeTree(tokens);

        assertNotNull(pretty);
        // deve contenere i campi chiave
        assertTrue(pretty.contains("\"content\" : \"works\""));
        assertTrue(pretty.contains("\"label\" : \"ROOT\""));
        assertTrue(pretty.contains("\"children\""));
        // verifica che non sia una singola riga
        assertTrue(pretty.contains("\n"), "Output dovrebbe essere 'pretty printed'");
    }

    @Test
    public void testInvalidHeadIndexThrows() throws Exception {
        // headTokenIndex punta a un indice fuori range
        String json = """
            [
              { "text": {"content": "bad"}, "dependencyEdge": {"label": "ROOT", "headTokenIndex": 5} }
            ]
            """;
        JsonNode tokens = objectMapper.readTree(json);
        assertThrows(IndexOutOfBoundsException.class, () -> {
            service.buildTreeFromJsonNode(tokens);
        });
    }
}
