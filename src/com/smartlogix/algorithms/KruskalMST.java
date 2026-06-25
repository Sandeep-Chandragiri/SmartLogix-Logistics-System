package com.smartlogix.algorithms;

import java.util.*;

public class KruskalMST {
    public static class MSTResult {
        public List<String> edges = new ArrayList<>();
        public double totalCost = 0.0;
    }

    private static class EdgeInfo implements Comparable<EdgeInfo> {
        String u, v;
        double weight;

        public EdgeInfo(String u, String v, double weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        @Override
        public int compareTo(EdgeInfo other) {
            return Double.compare(this.weight, other.weight);
        }
    }

    public static MSTResult generateMST(GraphNetwork graph) {
        MSTResult result = new MSTResult();
        Map<String, List<GraphNetwork.Edge>> adjList = graph.getAdjList();
        
        if (adjList.isEmpty()) {
            return result;
        }

        List<EdgeInfo> edges = new ArrayList<>();
        Set<String> nodes = adjList.keySet();
        
        Set<String> processedEdges = new HashSet<>();
        for (String u : nodes) {
            for (GraphNetwork.Edge e : adjList.get(u)) {
                String edgeKey1 = u + "-" + e.destination;
                String edgeKey2 = e.destination + "-" + u;
                if (!processedEdges.contains(edgeKey1) && !processedEdges.contains(edgeKey2)) {
                    edges.add(new EdgeInfo(u, e.destination, e.weight));
                    processedEdges.add(edgeKey1);
                }
            }
        }

        Collections.sort(edges);

        Map<String, String> parent = new HashMap<>();
        for (String node : nodes) {
            parent.put(node, node);
        }

        for (EdgeInfo edge : edges) {
            String rootU = find(parent, edge.u);
            String rootV = find(parent, edge.v);

            if (!rootU.equals(rootV)) {
                result.edges.add(edge.u + " -> " + edge.v + " (Cost: " + edge.weight + ")");
                result.totalCost += edge.weight;
                union(parent, rootU, rootV);
            }
        }

        return result;
    }

    private static String find(Map<String, String> parent, String node) {
        if (!parent.get(node).equals(node)) {
            parent.put(node, find(parent, parent.get(node)));
        }
        return parent.get(node);
    }

    private static void union(Map<String, String> parent, String u, String v) {
        String rootU = find(parent, u);
        String rootV = find(parent, v);
        if (!rootU.equals(rootV)) {
            parent.put(rootU, rootV);
        }
    }
}
