package com.smartlogix.algorithms;

import com.smartlogix.model.Product;

import java.util.ArrayList;
import java.util.List;

public class AVLInventoryTree {

    class Node {
        Product product;
        Node left, right;
        int height;

        public Node(Product product) {
            this.product = product;
            this.height = 1;
        }
    }

    private Node root;

    public AVLInventoryTree() {
        root = null;
    }

    private int height(Node N) {
        if (N == null) return 0;
        return N.height;
    }

    private int max(int a, int b) {
        return Math.max(a, b);
    }

    // Right Rotation
    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = max(height(y.left), height(y.right)) + 1;
        x.height = max(height(x.left), height(x.right)) + 1;

        return x;
    }

    // Left Rotation
    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = max(height(x.left), height(x.right)) + 1;
        y.height = max(height(y.left), height(y.right)) + 1;

        return y;
    }

    // Get Balance factor
    private int getBalance(Node N) {
        if (N == null) return 0;
        return height(N.left) - height(N.right);
    }

    // Insert Product
    public void insertProduct(Product product) {
        root = insertRec(root, product);
    }

    private Node insertRec(Node node, Product product) {
        if (node == null) return new Node(product);

        if (product.getProductId().compareToIgnoreCase(node.product.getProductId()) < 0)
            node.left = insertRec(node.left, product);
        else if (product.getProductId().compareToIgnoreCase(node.product.getProductId()) > 0)
            node.right = insertRec(node.right, product);
        else
            return node; // Duplicate IDs not allowed

        node.height = 1 + max(height(node.left), height(node.right));

        int balance = getBalance(node);

        // Left Left Case (Right Rotation)
        if (balance > 1 && product.getProductId().compareToIgnoreCase(node.left.product.getProductId()) < 0)
            return rightRotate(node);

        // Right Right Case (Left Rotation)
        if (balance < -1 && product.getProductId().compareToIgnoreCase(node.right.product.getProductId()) > 0)
            return leftRotate(node);

        // Left Right Case
        if (balance > 1 && product.getProductId().compareToIgnoreCase(node.left.product.getProductId()) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Right Left Case
        if (balance < -1 && product.getProductId().compareToIgnoreCase(node.right.product.getProductId()) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    // Search Product
    public Product searchProduct(String productId) {
        Node res = searchRec(root, productId);
        return res != null ? res.product : null;
    }

    private Node searchRec(Node root, String productId) {
        if (root == null || root.product.getProductId().equalsIgnoreCase(productId))
            return root;
        if (root.product.getProductId().compareToIgnoreCase(productId) > 0)
            return searchRec(root.left, productId);
        return searchRec(root.right, productId);
    }

    // Update Quantity
    public boolean updateQuantity(String productId, int newQuantity) {
        Product p = searchProduct(productId);
        if (p != null) {
            p.setQuantity(newQuantity);
            return true;
        }
        return false;
    }

    // Delete Product
    public void deleteProduct(String productId) {
        root = deleteRec(root, productId);
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null)
            current = current.left;
        return current;
    }

    private Node deleteRec(Node root, String productId) {
        if (root == null) return root;

        if (productId.compareToIgnoreCase(root.product.getProductId()) < 0)
            root.left = deleteRec(root.left, productId);
        else if (productId.compareToIgnoreCase(root.product.getProductId()) > 0)
            root.right = deleteRec(root.right, productId);
        else {
            if ((root.left == null) || (root.right == null)) {
                Node temp = null;
                if (temp == root.left) temp = root.right;
                else temp = root.left;

                if (temp == null) {
                    temp = root;
                    root = null;
                } else
                    root = temp; // Copy the contents of the non-empty child
            } else {
                Node temp = minValueNode(root.right);
                root.product = temp.product;
                root.right = deleteRec(root.right, temp.product.getProductId());
            }
        }

        if (root == null) return root;

        root.height = max(height(root.left), height(root.right)) + 1;

        int balance = getBalance(root);

        // Left Left Case
        if (balance > 1 && getBalance(root.left) >= 0)
            return rightRotate(root);

        // Left Right Case
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }

        // Right Right Case
        if (balance < -1 && getBalance(root.right) <= 0)
            return leftRotate(root);

        // Right Left Case
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }

    // Inorder Traversal
    public List<Product> inorderTraversal() {
        List<Product> list = new ArrayList<>();
        inorderRec(root, list);
        return list;
    }

    private void inorderRec(Node root, List<Product> list) {
        if (root != null) {
            inorderRec(root.left, list);
            list.add(root.product);
            inorderRec(root.right, list);
        }
    }
}
