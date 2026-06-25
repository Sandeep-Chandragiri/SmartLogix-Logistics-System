package com.smartlogix.algorithms;

import java.util.ArrayList;
import java.util.List;

public class ZeroOneKnapsack {
    public static class Cargo {
        public String name;
        public int weight;
        public int profit;

        public Cargo(String name, int weight, int profit) {
            this.name = name;
            this.weight = weight;
            this.profit = profit;
        }
    }

    public static class Result {
        public List<Cargo> selected = new ArrayList<>();
        public int maxProfit = 0;
    }

    public static Result run(List<Cargo> items, int capacity) {
        Result res = new Result();
        if (items == null || items.isEmpty() || capacity <= 0) return res;

        int n = items.size();
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 1; w <= capacity; w++) {
                if (items.get(i - 1).weight <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - items.get(i - 1).weight] + items.get(i - 1).profit);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        res.maxProfit = dp[n][capacity];
        int w = capacity;
        for (int i = n; i > 0 && res.maxProfit > 0; i--) {
            if (res.maxProfit == dp[i - 1][w]) {
                continue;
            } else {
                res.selected.add(items.get(i - 1));
                res.maxProfit -= items.get(i - 1).profit;
                w -= items.get(i - 1).weight;
            }
        }
        res.maxProfit = dp[n][capacity];
        java.util.Collections.reverse(res.selected);

        return res;
    }
}
