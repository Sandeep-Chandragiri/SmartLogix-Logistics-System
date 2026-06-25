package com.smartlogix.algorithms;

import java.util.ArrayList;
import java.util.List;

public class FractionalKnapsack {
    public static class Cargo {
        public String name;
        public double weight;
        public double profit;

        public Cargo(String name, double weight, double profit) {
            this.name = name;
            this.weight = weight;
            this.profit = profit;
        }
    }

    public static class ResultItem {
        public Cargo cargo;
        public double fractionLoaded;

        public ResultItem(Cargo cargo, double fractionLoaded) {
            this.cargo = cargo;
            this.fractionLoaded = fractionLoaded;
        }
    }

    public static class Result {
        public List<ResultItem> loaded = new ArrayList<>();
        public double maxProfit = 0.0;
    }

    public static Result run(List<Cargo> items, double capacity) {
        Result res = new Result();
        if (items == null || items.isEmpty() || capacity <= 0) return res;

        List<Cargo> sorted = new ArrayList<>(items);
        sorted.sort((a, b) -> Double.compare(b.profit / b.weight, a.profit / a.weight));

        double currentWeight = 0.0;

        for (Cargo c : sorted) {
            if (currentWeight + c.weight <= capacity) {
                res.loaded.add(new ResultItem(c, 1.0));
                res.maxProfit += c.profit;
                currentWeight += c.weight;
            } else {
                double remaining = capacity - currentWeight;
                if (remaining > 0) {
                    double fraction = remaining / c.weight;
                    res.loaded.add(new ResultItem(c, fraction));
                    res.maxProfit += c.profit * fraction;
                }
                break;
            }
        }
        return res;
    }
}
