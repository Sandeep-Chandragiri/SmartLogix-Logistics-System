package com.smartlogix.algorithms;

public class SegmentTreeAnalytics {
    private int[] tree;
    private int n;

    public SegmentTreeAnalytics(int[] arr) {
        n = arr.length;
        if (n > 0) {
            tree = new int[4 * n];
            buildTree(arr, 0, 0, n - 1);
        }
    }

    private void buildTree(int[] arr, int node, int start, int end) {
        if (start == end) {
            tree[node] = arr[start];
        } else {
            int mid = (start + end) / 2;
            buildTree(arr, 2 * node + 1, start, mid);
            buildTree(arr, 2 * node + 2, mid + 1, end);
            tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
        }
    }

    public void updateValue(int idx, int val) {
        if (n > 0) {
            updateRec(0, 0, n - 1, idx, val);
        }
    }

    private void updateRec(int node, int start, int end, int idx, int val) {
        if (start == end) {
            tree[node] = val;
        } else {
            int mid = (start + end) / 2;
            if (start <= idx && idx <= mid) {
                updateRec(2 * node + 1, start, mid, idx, val);
            } else {
                updateRec(2 * node + 2, mid + 1, end, idx, val);
            }
            tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
        }
    }

    public int rangeSumQuery(int l, int r) {
        if (n == 0 || l > r || l < 0 || r >= n) return 0;
        return rangeSumRec(0, 0, n - 1, l, r);
    }

    private int rangeSumRec(int node, int start, int end, int l, int r) {
        if (r < start || end < l) {
            return 0;
        }
        if (l <= start && end <= r) {
            return tree[node];
        }
        int mid = (start + end) / 2;
        int p1 = rangeSumRec(2 * node + 1, start, mid, l, r);
        int p2 = rangeSumRec(2 * node + 2, mid + 1, end, l, r);
        return p1 + p2;
    }
}
