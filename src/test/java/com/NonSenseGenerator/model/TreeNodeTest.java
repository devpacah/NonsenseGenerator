package com.NonSenseGenerator.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreeNodeTest {

    private static final String CONTENT = "CONTENT";
    private static final String LABEL = "LABEL";

    private TreeNode node;
    private TreeNode emptyNode;

    @BeforeEach
    void setup() {
        emptyNode = new TreeNode();
        node = new TreeNode(CONTENT, LABEL);
    }

    @Nested
    class WhenGettingContent {

        @Test
        void getContentTest_WhenEmpty() {
            assertNull(emptyNode.getContent(), "Content should be null for default constructor");
        }

        @Test
        void getContentTest() {
            assertEquals("CONTENT", node.getContent());
        }
    }

    @Nested
    class WhenGettingLabel {
        @Test
        void getLabelTest_WhenEmpty() {
            assertNull(emptyNode.getLabel(), "Label should be null for default constructor");
        }

        @Test
        void getLabelTest() {
            assertEquals("LABEL", node.getLabel());
        }
    }

    @Nested
    class WhenGettingChildren {

        @Test
        void getChildrenTest_WhenEmpty() {
            assertNotNull(node.getChildren(), "Children list should be initialized");
            assertTrue(node.getChildren().isEmpty(), "Children list should be empty");
        }

        @Test
        void getChildrenTest() {
            assertNotNull(node.getChildren());
            assertTrue(node.getChildren().isEmpty());
        }
    }
}