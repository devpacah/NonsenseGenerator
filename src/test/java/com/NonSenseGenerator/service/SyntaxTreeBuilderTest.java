package com.NonSenseGenerator.service;

import com.NonSenseGenerator.model.TreeNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.NonSenseGenerator.Tokens.token;
import static org.assertj.core.api.Assertions.assertThat;

class SyntaxTreeBuilderTest {

    private final SyntaxTreeBuilder builder = new SyntaxTreeBuilder();

    @Test
    void attachesWordsToTheirHead() {
        TreeNode root = builder.build(List.of(
                token("The", 1, "DET"), token("cat", 2, "NSUBJ"), token("sits", 2, "ROOT")));

        assertThat(root.content()).isEqualTo("sits");
        assertThat(root.children()).extracting(TreeNode::content).containsExactly("cat");
        assertThat(root.children().getFirst().children()).extracting(TreeNode::content).containsExactly("The");
    }

    @Test
    void keepsEverySentenceOfTheText() {
        TreeNode root = builder.build(List.of(
                token("Dogs", 1, "NSUBJ"), token("run", 1, "ROOT"),
                token("Cats", 3, "NSUBJ"), token("sleep", 3, "ROOT")));

        assertThat(root.content()).isEqualTo("Text");
        assertThat(root.children()).extracting(TreeNode::content).containsExactly("run", "sleep");
    }
}
