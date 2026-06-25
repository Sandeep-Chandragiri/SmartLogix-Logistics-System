package com.smartlogix.algorithms;

public class FenwickTreeAnalytics {
    private int[] BITree;
    private int n;

    public FenwickTreeAnalytics(int n) {
        this.n = n;
        BITree = new int[n + 1];
    }

    public FenwickTreeAnalytics(int[] arr) {
        this.n = arr.length;
        BITree = new int[n + 1];
        for (int i = 0; i < n; i++) {
            update(i, arr[i]);
        }
    }

    // Add val to index
    public void update(int index, int val) {
        index = index + 1;
        while (index <= n) {
            BITree[index] += val;
            index += index & (-index);
        }
    }

    // Set val at index (overwrites current value by calculating delta)
    public void setValue(int index, int currentVal, int newVal) {
        int delta = newVal - currentVal;
        update(index, delta);
    }

    // Prefix sum from 0 to index
    public int prefixSum(int index) {
        int sum = 0;
        index = index + 1;
        while (index > 0) {
            sum += BITree[index];
            index -= index & (-index);
        }
        return sum;
    }

    // Range sum from l to r
    public int rangeSum(int l, int r) {
        if (l > r || l < 0 || r >= n) return 0;
        return prefixSum(r) - prefixSum(l - 1);
    }
}
