package com.NonSenseGenerator.model;
import java.util.ArrayList;
import java.util.List;

// This class represents a node of syntax tree
// if I use Lombok , I get error after I run mvn install, so it's better to not use it
public class TreeNode {
    private String content;  // the actual word or phrase
    private String label;    // the grammatical label (like NOUN, VERB, etc.)
    private final List<TreeNode> children = new ArrayList<>();  // child nodes

    // Default constructor - not sure if we need this but added it just in case
    public TreeNode() {}
    
    // Constructor with content and label
    public TreeNode(String content, String label) {
        this.content = content;
        this.label = label;
    }
    public String getContent(){
        return content;
    }
    public String getLabel(){
        return label;
    }
    public List<TreeNode> getChildren(){
        return children;
    }
}