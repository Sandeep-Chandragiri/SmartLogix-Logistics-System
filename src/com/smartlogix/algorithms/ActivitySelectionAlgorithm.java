package com.smartlogix.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ActivitySelectionAlgorithm {
    public static class Dispatch {
        public String id;
        public String vehicle;
        public int start;
        public int end;

        public Dispatch(String id, String vehicle, int start, int end) {
            this.id = id;
            this.vehicle = vehicle;
            this.start = start;
            this.end = end;
        }
    }

    public static class Result {
        public List<Dispatch> selected = new ArrayList<>();
        public int count = 0;
    }

    public static Result run(List<Dispatch> dispatches) {
        Result res = new Result();
        if (dispatches == null || dispatches.isEmpty())
            return res;

        // Sort by end time
        List<Dispatch> sorted = new ArrayList<>(dispatches);
        sorted.sort(Comparator.comparingInt(a -> a.end));

        // Greedily select
        Dispatch lastSelected = sorted.get(0);
        res.selected.add(lastSelected);
        res.count = 1;

        for (int i = 1; i < sorted.size(); i++) {
            Dispatch current = sorted.get(i);
            if (current.start >= lastSelected.end) {
                res.selected.add(current);
                res.count++;
                lastSelected = current;
            }
        }
        return res;
    }
}
