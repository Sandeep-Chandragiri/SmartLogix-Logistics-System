package com.smartlogix.algorithms;

import com.smartlogix.model.Shipment;

import java.util.ArrayList;
import java.util.List;

public class BSTShipmentTree {

    class Node {
        Shipment shipment;
        Node left, right;

        public Node(Shipment shipment) {
            this.shipment = shipment;
            left = right = null;
        }
    }

    private Node root;

    public BSTShipmentTree() {
        root = null;
    }

    // Insert Shipment
    public void insertShipment(Shipment shipment) {
        root = insertRec(root, shipment);
    }

    private Node insertRec(Node root, Shipment shipment) {
        if (root == null) {
            root = new Node(shipment);
            return root;
        }
        if (shipment.getShipmentId().compareToIgnoreCase(root.shipment.getShipmentId()) < 0)
            root.left = insertRec(root.left, shipment);
        else if (shipment.getShipmentId().compareToIgnoreCase(root.shipment.getShipmentId()) > 0)
            root.right = insertRec(root.right, shipment);
        // Duplicate IDs are ignored or can be handled as needed. For now, ignored.
        return root;
    }

    // Search Shipment
    public Shipment searchShipment(String shipmentId) {
        Node res = searchRec(root, shipmentId);
        return res != null ? res.shipment : null;
    }

    private Node searchRec(Node root, String shipmentId) {
        if (root == null || root.shipment.getShipmentId().equalsIgnoreCase(shipmentId))
            return root;
        if (root.shipment.getShipmentId().compareToIgnoreCase(shipmentId) > 0)
            return searchRec(root.left, shipmentId);
        return searchRec(root.right, shipmentId);
    }

    // Delete Shipment
    public void deleteShipment(String shipmentId) {
        root = deleteRec(root, shipmentId);
    }

    private Node deleteRec(Node root, String shipmentId) {
        if (root == null) return root;

        if (shipmentId.compareToIgnoreCase(root.shipment.getShipmentId()) < 0)
            root.left = deleteRec(root.left, shipmentId);
        else if (shipmentId.compareToIgnoreCase(root.shipment.getShipmentId()) > 0)
            root.right = deleteRec(root.right, shipmentId);
        else {
            // Node with only one child or no child
            if (root.left == null)
                return root.right;
            else if (root.right == null)
                return root.left;

            // Node with two children: Get the inorder successor (smallest in the right subtree)
            root.shipment = minValue(root.right);

            // Delete the inorder successor
            root.right = deleteRec(root.right, root.shipment.getShipmentId());
        }
        return root;
    }

    private Shipment minValue(Node root) {
        Shipment minv = root.shipment;
        while (root.left != null) {
            minv = root.left.shipment;
            root = root.left;
        }
        return minv;
    }

    // Inorder Traversal
    public List<Shipment> inorderTraversal() {
        List<Shipment> list = new ArrayList<>();
        inorderRec(root, list);
        return list;
    }

    private void inorderRec(Node root, List<Shipment> list) {
        if (root != null) {
            inorderRec(root.left, list);
            list.add(root.shipment);
            inorderRec(root.right, list);
        }
    }
}
