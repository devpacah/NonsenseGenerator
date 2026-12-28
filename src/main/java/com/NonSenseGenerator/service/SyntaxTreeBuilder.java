package com.NonSenseGenerator.service;

import com.NonSenseGenerator.model.Token;
import com.NonSenseGenerator.model.TreeNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Turns the flat token list into a tree. */
@Component
public class SyntaxTreeBuilder {

    /**
     * A token that is its own head is a root. Text with several sentences has several roots,
     * which are then joined under one "Text" node.
     */
    public TreeNode build(List<Token> tokens) {
        List<TreeNode> nodes = tokens.stream().map(token -> new TreeNode(token.text(), token.label())).toList();
        List<TreeNode> roots = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            int head = tokens.get(i).head();
            boolean isRoot = head == i || head < 0 || head >= nodes.size();
            (isRoot ? roots : nodes.get(head).children()).add(nodes.get(i));
        }
        return roots.size() == 1 ? roots.getFirst() : new TreeNode("Text", "ROOT", roots);
    }
}
