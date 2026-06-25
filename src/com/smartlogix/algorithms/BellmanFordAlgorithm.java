package com.smartlogix.algorithms;

import java.util.*;

public class BellmanFordAlgorithm {
    public static class BellmanFordResult {
        public List<String> path = new ArrayList<>();
        public double totalDistance = 0.0;
        public boolean pathFound = false;
        public boolean hasNegativeCycle = false;
    }

    public static BellmanFordResult runBellmanFord(GraphNetwork graph, String startNode, String destNode) {
        BellmanFordResult result = new BellmanFordResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();

        if (!adjList.containsKey(startNode) || !adjList.containsKey(destNode)) {
            return result;
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        for (String node : adjList.keySet()) {
            dist.put(node, Double.MAX_VALUE);
        }
        dist.put(startNode, 0.0);

        List<String> nodes = new ArrayList<>(adjList.keySet());
        int V = nodes.size();

        // Relax edges V-1 times
        for (int i = 0; i < V - 1; i++) {
            boolean updated = false;
            for (String u : nodes) {
                if (dist.get(u) == Double.MAX_VALUE) continue;
                for (GraphNetwork.Edge edge : adjList.get(u)) {
                    String v = edge.destination;
                    double weight = edge.weight;
                    if (dist.get(u) + weight < dist.get(v)) {
                        dist.put(v, dist.get(u) + weight);
                        parent.put(v, u);
                        updated = true;
                    }
                }
            }
            if (!updated) break;
        }

        // Check for negative-weight cycles
        for (String u : nodes) {
            if (dist.get(u) == Double.MAX_VALUE) continue;
            for (GraphNetwork.Edge edge : adjList.get(u)) {
                String v = edge.destination;
                double weight = edge.weight;
                if (dist.get(u) + weight < dist.get(v)) {
                    result.hasNegativeCycle = true;
                    return result;
                }
            }
        }

        if (dist.get(destNode) != Double.MAX_VALUE) {
            result.pathFound = true;
            result.totalDistance = dist.get(destNode);
            String step = destNode;
            while (step != null) {
                result.path.add(step);
                step = parent.get(step);
            }
            Collections.reverse(result.path);
        }

        return result;
    }
}
