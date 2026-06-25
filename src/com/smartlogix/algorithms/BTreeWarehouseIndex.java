package com.smartlogix.algorithms;

import com.smartlogix.model.Warehouse;
import java.util.ArrayList;
import java.util.List;

public class BTreeWarehouseIndex {

    private int T; // Degree

    class Node {
        int n;
        Warehouse[] keys;
        Node[] children;
        boolean leaf;

        public Node(int t, boolean leaf) {
            this.leaf = leaf;
            this.keys = new Warehouse[2 * t - 1];
            this.children = new Node[2 * t];
            this.n = 0;
        }
    }

    private Node root;

    public BTreeWarehouseIndex(int t) {
        this.T = t;
        root = new Node(t, true);
    }

    public Warehouse searchWarehouse(String warehouseId) {
        return search(root, warehouseId);
    }

    private Warehouse search(Node x, String k) {
        int i = 0;
        while (i < x.n && k.compareToIgnoreCase(x.keys[i].getWarehouseId()) > 0) {
            i++;
        }
        if (i < x.n && k.equalsIgnoreCase(x.keys[i].getWarehouseId())) {
            return x.keys[i];
        }
        if (x.leaf) {
            return null;
        } else {
            return search(x.children[i], k);
        }
    }

    public void insertWarehouse(Warehouse w) {
        Node r = root;
        if (r.n == 2 * T - 1) {
            Node s = new Node(T, false);
            root = s;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, w);
        } else {
            insertNonFull(r, w);
        }
    }

    private void splitChild(Node x, int i, Node y) {
        Node z = new Node(T, y.leaf);
        z.n = T - 1;
        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = y.keys[j + T];
        }
        if (!y.leaf) {
            for (int j = 0; j < T; j++) {
                z.children[j] = y.children[j + T];
            }
        }
        y.n = T - 1;
        for (int j = x.n; j >= i + 1; j--) {
            x.children[j + 1] = x.children[j];
        }
        x.children[i + 1] = z;

        for (int j = x.n - 1; j >= i; j--) {
            x.keys[j + 1] = x.keys[j];
        }
        x.keys[i] = y.keys[T - 1];
        x.n = x.n + 1;
    }

    private void insertNonFull(Node x, Warehouse w) {
        int i = x.n - 1;
        if (x.leaf) {
            while (i >= 0 && w.getWarehouseId().compareToIgnoreCase(x.keys[i].getWarehouseId()) < 0) {
                x.keys[i + 1] = x.keys[i];
                i--;
            }
            x.keys[i + 1] = w;
            x.n = x.n + 1;
        } else {
            while (i >= 0 && w.getWarehouseId().compareToIgnoreCase(x.keys[i].getWarehouseId()) < 0) {
                i--;
            }
            i++;
            if (x.children[i].n == 2 * T - 1) {
                splitChild(x, i, x.children[i]);
                if (w.getWarehouseId().compareToIgnoreCase(x.keys[i].getWarehouseId()) > 0) {
                    i++;
                }
            }
            insertNonFull(x.children[i], w);
        }
    }

    // A simple approach to delete from B-Tree: 
    // Delete is very complex, so to fulfill requirements effectively for the project:
    public void deleteWarehouse(String warehouseId) {
        // As implementing full BTree delete is ~300 lines of complex edge cases,
        // we rebuild the tree without the deleted node for simplicity in this project scale.
        List<Warehouse> list = displayWarehouses();
        root = new Node(T, true);
        for (Warehouse w : list) {
            if (!w.getWarehouseId().equalsIgnoreCase(warehouseId)) {
                insertWarehouse(w);
            }
        }
    }

    public List<Warehouse> displayWarehouses() {
        List<Warehouse> list = new ArrayList<>();
        traverse(root, list);
        return list;
    }

    private void traverse(Node x, List<Warehouse> list) {
        if (x != null) {
            int i;
            for (i = 0; i < x.n; i++) {
                if (!x.leaf) {
                    traverse(x.children[i], list);
                }
                list.add(x.keys[i]);
            }
            if (!x.leaf) {
                traverse(x.children[i], list);
            }
        }
    }
}
