package com.NonSenseGenerator.model;

import java.util.ArrayList;
import java.util.List;

/** A node of the syntax tree. */
public record TreeNode(String content, String label, List<TreeNode> children) {

    public TreeNode(String content, String label) {
        this(content, label, new ArrayList<>());
    }
}
