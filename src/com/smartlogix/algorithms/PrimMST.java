package com.smartlogix.algorithms;

import java.util.*;

public class PrimMST {
    public static class MSTResult {
        public List<String> edges = new ArrayList<>();
        public double totalCost = 0.0;
    }

    public static MSTResult generateMST(GraphNetwork graph, String startNode) {
        MSTResult result = new MSTResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();
        
        if (adjList.isEmpty() || !adjList.containsKey(startNode)) {
            return result;
        }

        Set<String> visited = new HashSet<>();
        PriorityQueue<Object[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> (Double) a[0]));

        visited.add(startNode);
        for (GraphNetwork.Edge edge : adjList.get(startNode)) {
            pq.add(new Object[]{edge.weight, startNode, edge.destination});
        }

        while (!pq.isEmpty() && visited.size() < adjList.size()) {
            Object[] current = pq.poll();
            double weight = (Double) current[0];
            String u = (String) current[1];
            String v = (String) current[2];

            if (visited.contains(v)) {
                continue;
            }

            visited.add(v);
            result.edges.add(u + " -> " + v + " (Cost: " + weight + ")");
            result.totalCost += weight;

            for (GraphNetwork.Edge edge : adjList.get(v)) {
                if (!visited.contains(edge.destination)) {
                    pq.add(new Object[]{edge.weight, v, edge.destination});
                }
            }
        }

        return result;
    }
}
