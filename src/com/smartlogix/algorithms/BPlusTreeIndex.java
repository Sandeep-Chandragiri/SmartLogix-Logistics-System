package com.smartlogix.algorithms;

import java.util.ArrayList;
import java.util.List;

public class BPlusTreeIndex<K extends Comparable<K>, V> {
    private int m;
    private InternalNode root;
    private LeafNode firstLeaf;

    // Abstract Node
    private abstract class Node {
        List<K> keys;
        int numKeys() { return keys.size(); }
    }

    // Internal Node
    private class InternalNode extends Node {
        List<Node> children;
        InternalNode() {
            this.keys = new ArrayList<>();
            this.children = new ArrayList<>();
        }
    }

    // Leaf Node
    private class LeafNode extends Node {
        List<V> values;
        LeafNode next;
        LeafNode() {
            this.keys = new ArrayList<>();
            this.values = new ArrayList<>();
        }
    }

    public BPlusTreeIndex(int m) {
        this.m = m;
        this.firstLeaf = new LeafNode();
    }

    public void insert(K key, V value) {
        if (root == null) {
            firstLeaf.keys.add(key);
            firstLeaf.values.add(value);
            // sort
            sortLeaf(firstLeaf);
            if (firstLeaf.numKeys() >= m) {
                splitLeaf(firstLeaf, null);
            }
            return;
        }

        LeafNode leaf = findLeaf(root, key);
        leaf.keys.add(key);
        leaf.values.add(value);
        sortLeaf(leaf);

        if (leaf.numKeys() >= m) {
            splitLeaf(leaf, findParent(root, leaf));
        }
    }

    private LeafNode findLeaf(Node node, K key) {
        if (node instanceof LeafNode) {
            return (LeafNode) node;
        }
        InternalNode in = (InternalNode) node;
        for (int i = 0; i < in.numKeys(); i++) {
            if (key.compareTo(in.keys.get(i)) < 0) {
                return findLeaf(in.children.get(i), key);
            }
        }
        return findLeaf(in.children.get(in.numKeys()), key);
    }

    private InternalNode findParent(InternalNode current, Node child) {
        if (current == null) return null;
        for (Node c : current.children) {
            if (c == child) return current;
            if (c instanceof InternalNode) {
                InternalNode p = findParent((InternalNode) c, child);
                if (p != null) return p;
            }
        }
        return null;
    }

    private void sortLeaf(LeafNode leaf) {
        for (int i = 0; i < leaf.keys.size() - 1; i++) {
            for (int j = i + 1; j < leaf.keys.size(); j++) {
                if (leaf.keys.get(i).compareTo(leaf.keys.get(j)) > 0) {
                    K tempK = leaf.keys.get(i);
                    leaf.keys.set(i, leaf.keys.get(j));
                    leaf.keys.set(j, tempK);
                    V tempV = leaf.values.get(i);
                    leaf.values.set(i, leaf.values.get(j));
                    leaf.values.set(j, tempV);
                }
            }
        }
    }

    private void splitLeaf(LeafNode leaf, InternalNode parent) {
        int mid = leaf.numKeys() / 2;
        LeafNode newLeaf = new LeafNode();
        for (int i = mid; i < leaf.numKeys(); i++) {
            newLeaf.keys.add(leaf.keys.get(i));
            newLeaf.values.add(leaf.values.get(i));
        }
        leaf.keys.subList(mid, leaf.numKeys()).clear();
        leaf.values.subList(mid, leaf.values.size()).clear();

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        K splitKey = newLeaf.keys.get(0);

        if (parent == null) {
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add(splitKey);
            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);
            root = newRoot;
        } else {
            insertIntoInternal(parent, splitKey, newLeaf);
        }
    }

    private void insertIntoInternal(InternalNode node, K key, Node child) {
        int i = 0;
        while (i < node.numKeys() && key.compareTo(node.keys.get(i)) > 0) {
            i++;
        }
        node.keys.add(i, key);
        node.children.add(i + 1, child);

        if (node.numKeys() >= m) {
            splitInternal(node, findParent(root, node));
        }
    }

    private void splitInternal(InternalNode node, InternalNode parent) {
        int mid = node.numKeys() / 2;
        K splitKey = node.keys.get(mid);
        InternalNode newInternal = new InternalNode();
        
        for (int i = mid + 1; i < node.numKeys(); i++) {
            newInternal.keys.add(node.keys.get(i));
        }
        for (int i = mid + 1; i <= node.numKeys(); i++) {
            newInternal.children.add(node.children.get(i));
        }
        
        node.keys.subList(mid, node.numKeys()).clear();
        node.children.subList(mid + 1, node.children.size()).clear();

        if (parent == null) {
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add(splitKey);
            newRoot.children.add(node);
            newRoot.children.add(newInternal);
            root = newRoot;
        } else {
            insertIntoInternal(parent, splitKey, newInternal);
        }
    }

    public List<V> rangeQuery(K start, K end) {
        List<V> result = new ArrayList<>();
        LeafNode current = firstLeaf;
        
        // Find start leaf
        if (root != null) {
            current = findLeaf(root, start);
        }

        while (current != null) {
            for (int i = 0; i < current.keys.size(); i++) {
                K k = current.keys.get(i);
                if (k.compareTo(start) >= 0 && k.compareTo(end) <= 0) {
                    result.add(current.values.get(i));
                } else if (k.compareTo(end) > 0) {
                    return result; // Since it's sorted, we can stop
                }
            }
            current = current.next;
        }
        return result;
    }
}
